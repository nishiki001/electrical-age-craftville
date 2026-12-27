package mods.eln.transparentnode

import mods.eln.i18n.I18N.tr
import mods.eln.misc.Direction
import mods.eln.misc.LRDU
import mods.eln.misc.Obj3D
import mods.eln.misc.Utils
import mods.eln.misc.VoltageLevelColor
import mods.eln.node.NodeBase
import mods.eln.node.transparent.EntityMetaTag
import mods.eln.node.transparent.TransparentNode
import mods.eln.node.transparent.TransparentNodeDescriptor
import mods.eln.node.transparent.TransparentNodeElement
import mods.eln.node.transparent.TransparentNodeElementRender
import mods.eln.node.transparent.TransparentNodeEntity
import mods.eln.fluid.FuelRegistry
import mods.eln.sim.IProcess
import mods.eln.sim.ThermalLoadInitializerByPowerDrop
import mods.eln.sim.nbt.NbtElectricalGateInput
import mods.eln.sim.nbt.NbtThermalLoad
import mods.eln.sim.process.destruct.ThermalLoadWatchDog
import mods.eln.sim.process.destruct.WorldExplosion
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraftforge.fluids.Fluid
import net.minecraftforge.fluids.FluidRegistry
import net.minecraftforge.fluids.FluidStack
import net.minecraftforge.fluids.FluidTank
import net.minecraftforge.fluids.capability.IFluidHandler
import net.minecraftforge.fluids.capability.IFluidTankProperties
import org.lwjgl.opengl.GL11
import kotlin.math.abs
import kotlin.math.min

/** One fluid that turns into another, taking up (or, below zero, giving off) heat. */
class HeatExchange(val from: String, val to: String, val ratio: Int, val joulesPerMb: Double) {
    val input: Fluid? get() = FluidRegistry.getFluid(from)
    val output: Fluid? get() = FluidRegistry.getFluid(to)

    companion object {
        /** Steam of one bucket of water. */
        private const val STEAM = 160

        /** Boiling costs more than a steam turbine gets out of the steam again; condensing gives back less. */
        val all: List<HeatExchange> by lazy {
            val steam = FuelRegistry.heatEnergyPerMilliBucket("steam") * STEAM
            listOf(HeatExchange("water", "steam", STEAM, steam * 1.25), HeatExchange("lava", "", 0, -100.0))
        }
    }
}

class ThermalHeatExchangerDescriptor(name: String, obj: Obj3D, val thermal: ThermalLoadInitializerByPowerDrop) :
    TransparentNodeDescriptor(name, ThermalHeatExchangerElement::class.java, ThermalHeatExchangerRender::class.java, EntityMetaTag.Fluid) {
    private val main = obj.getPart("Plane_Plane.001")

    init {
        thermal.setMaximalPower(POWER)
        voltageLevelColor = VoltageLevelColor.Thermal
    }

    fun draw() {
        GL11.glTranslated(-0.5, -0.5, 0.5)
        main.draw()
    }

    override fun addInformation(stack: ItemStack?, player: EntityPlayer?, list: MutableList<String>, advanced: Boolean) {
        super.addInformation(stack, player, list, advanced)
        list.add(tr("Boils water into steam with the heat of a thermal cable,"))
        list.add(tr("or takes the heat out of lava."))
        list.add(Utils.plotPower(tr("Up to: "), POWER))
        list.add(Utils.plotCelsius(tr("Boils from: "), BOILING))
        list.add(Utils.plotCelsius(tr("Max. temperature: "), thermal.warmLimit))
        list.add(tr("A signal at the front slows it down."))
    }

    override fun mustHaveFloor() = false

    companion object {
        const val POWER = 16_000.0
        const val BOILING = 100.0
        /** Lava makes nothing hotter than this. */
        const val LAVA = 600.0
    }
}

class ThermalHeatExchangerElement(node: TransparentNode, descriptor: TransparentNodeDescriptor) : TransparentNodeElement(node, descriptor) {
    private val desc = descriptor as ThermalHeatExchangerDescriptor
    private val control = NbtElectricalGateInput("control")
    private val thermal = NbtThermalLoad("thermal")
    private val input = FluidTank(INPUT)
    private val output = FluidTank(OUTPUT)
    private var power = 0.0

    /** Heat already paid for (or still to be given off) by what has not made a whole mB yet. */
    private var credit = 0.0

    private val tanks = object : IFluidHandler {
        override fun getTankProperties(): Array<IFluidTankProperties> = input.tankProperties + output.tankProperties

        override fun fill(resource: FluidStack, doFill: Boolean) =
            if (HeatExchange.all.any { it.input === resource.fluid }) input.fill(resource, doFill) else 0

        override fun drain(resource: FluidStack, doDrain: Boolean): FluidStack? = output.drain(resource, doDrain)

        override fun drain(maxDrain: Int, doDrain: Boolean): FluidStack? = output.drain(maxDrain, doDrain)
    }

    init {
        electricalLoadList.add(control)
        thermalLoadList.add(thermal)
        desc.thermal.applyTo(thermal)
        thermal.setAsSlow()
        slowProcessList.add(IProcess { exchange(it) })
        val watchdog = ThermalLoadWatchDog()
        watchdog.setLimit(desc.thermal.warmLimit, desc.thermal.coolLimit)
        slowProcessList.add(watchdog.set(thermal).set(WorldExplosion(this).machineExplosion()))
    }

    override fun initialize() = connect()

    private fun exchange(time: Double) {
        power = 0.0
        val pair = HeatExchange.all.firstOrNull { it.input === input.fluid?.fluid } ?: return
        val temperature = thermal.t
        val hot = pair.joulesPerMb > 0
        if (if (hot) temperature < ThermalHeatExchangerDescriptor.BOILING else temperature > ThermalHeatExchangerDescriptor.LAVA) return
        val share = if (control.connectedComponents.isEmpty()) 1.0 else control.normalized
        credit += ThermalHeatExchangerDescriptor.POWER * share * time
        val price = abs(pair.joulesPerMb)
        var amount = min((credit / price).toInt(), input.fluidAmount)
        if (pair.ratio > 0) amount = min(amount, (output.capacity - output.fluidAmount) / pair.ratio)
        if (amount > 0) {
            input.drainInternal(amount, true)
            pair.output?.let { output.fillInternal(FluidStack(it, amount * pair.ratio), true) }
            power = pair.joulesPerMb * amount / time
            thermal.movePowerTo(-power)
        }
        credit = min(credit - amount * price, price)
    }

    override fun getFluidHandler(): IFluidHandler = tanks

    override fun getElectricalLoad(side: Direction, lrdu: LRDU) = if (side == front && lrdu == LRDU.Down) control else null

    override fun getThermalLoad(side: Direction, lrdu: LRDU) = if (side == front.inverse && lrdu == LRDU.Down) thermal else null

    override fun getConnectionMask(side: Direction, lrdu: LRDU) = when {
        lrdu != LRDU.Down -> 0
        side == front -> NodeBase.maskElectricalInputGate
        side == front.inverse -> NodeBase.maskThermal
        else -> 0
    }

    override fun multiMeterString(side: Direction): String = Utils.plotPercent("Ctl:", control.normalized)

    override fun thermoMeterString(side: Direction): String = Utils.plotCelsius("T:", thermal.t) + Utils.plotPower("P:", power)

    override fun getWaila(): Map<String, String> = linkedMapOf(
        tr("Temperature") to Utils.plotCelsius("", thermal.t),
        tr("Heat taken up") to Utils.plotPower("", power),
        tr("In") to "${input.fluid?.localizedName ?: "-"} ${input.fluidAmount} mB",
        tr("Out") to "${output.fluid?.localizedName ?: "-"} ${output.fluidAmount} mB"
    )

    override fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound {
        super.writeToNBT(nbt)
        nbt.setTag("input", input.writeToNBT(NBTTagCompound()))
        nbt.setTag("output", output.writeToNBT(NBTTagCompound()))
        nbt.setDouble("credit", credit)
        return nbt
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        input.readFromNBT(nbt.getCompoundTag("input"))
        output.readFromNBT(nbt.getCompoundTag("output"))
        credit = nbt.getDouble("credit")
    }

    private companion object {
        const val INPUT = 1000
        const val OUTPUT = 32_000
    }
}

class ThermalHeatExchangerRender(entity: TransparentNodeEntity, descriptor: TransparentNodeDescriptor) :
    TransparentNodeElementRender(entity, descriptor) {
    private val descriptor = descriptor as ThermalHeatExchangerDescriptor

    override fun draw() {
        front.glRotateXnRef()
        descriptor.draw()
    }
}
