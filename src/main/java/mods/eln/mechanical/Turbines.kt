package mods.eln.mechanical

import mods.eln.init.Config
import mods.eln.fluid.FuelRegistry
import mods.eln.fluid.PreciseElementFluidHandler
import mods.eln.init.Cable
import mods.eln.i18n.I18N.tr
import mods.eln.misc.*
import mods.eln.node.NodeBase
import mods.eln.node.published
import mods.eln.node.transparent.EntityMetaTag
import mods.eln.node.transparent.TransparentNode
import mods.eln.node.transparent.TransparentNodeDescriptor
import mods.eln.node.transparent.TransparentNodeEntity
import mods.eln.sim.IProcess
import mods.eln.sim.nbt.NbtElectricalGateInput
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraftforge.fluids.FluidStack
import java.io.DataInputStream
import java.io.DataOutputStream

abstract class TurbineDescriptor(baseName: String, obj: Obj3D, val size: Float) :
    SimpleShaftDescriptor(baseName, TurbineElement::class, TurbineRender::class, EntityMetaTag.Fluid), ShaftEngine {
    // Overall time for steam input changes to take effect, in seconds.
    abstract val inertia: Float
    override val delay get() = inertia
    override val fluids get() = fluidTypes
    // Room for fluid, mB.
    abstract val tankCapacity: Int
    // How we describe the fluid in the tooltip.
    abstract val fluidDescription: String
    // The fluids actually accepted.
    abstract val fluidTypes: Array<String>
    // Width of the efficiency curve.
    // <1 means "Can't be started without power".
    abstract val efficiencyCurve: Float
    // If efficiency is below this fraction, do nothing.
    open val efficiencyCutoff = 0f
    val optimalRads = absoluteMaximumShaftSpeed * 0.8f
    override fun efficiency(rads: Double): Double =
        Math.pow(Math.cos((rads - optimalRads) / (optimalRads * efficiencyCurve) * Math.PI / 2), 3.0).let { if (it >= efficiencyCutoff) it else 0.0 }
    override val ignitionRads: Double by lazy {
        if (efficiencyCutoff <= 0) 0.0 else optimalRads * (1 - efficiencyCurve * Math.acos(Math.cbrt(efficiencyCutoff.toDouble())) / (Math.PI / 2))
    }
    // Power stats
    val power: List<Double> by lazy {
        fluidTypes.map { FuelRegistry.heatEnergyPerMilliBucket(it).let { heat -> heat * fluidConsumption(heat) } }
    }
    val maxFluidPower: Double by lazy {
        power.max() ?: 0.0
    }

    override val obj = obj
    override val static = arrayOf(
        obj.getPart("Cowl"),
        obj.getPart("Stand")
    )
    override val rotating = arrayOf(
        obj.getPart("Shaft"),
        obj.getPart("Fan")
    )

    override fun addInformation(stack: ItemStack, player: EntityPlayer, list: MutableList<String>, par4: Boolean) {
        list.add("Converts ${fluidDescription} into mechanical energy.")
        if (ignitionRads > 0) {
            list.add(tr("Burns its fuel only above %s: turn it first,", Utils.plotRads("", ignitionRads).trim()))
            list.add(tr("with a generator on the same shaft that gets power."))
        } else {
            list.add(tr("Starts by itself, but slowly with little of it."))
        }
        if (efficiency(absoluteMaximumShaftSpeed) > 0) {
            list.add(tr("Without a load or a throttle signal it speeds up until it bursts."))
        }
        list.add("Nominal usage ->")
        list.add(Utils.plotPower("  Power out: ", maxFluidPower))
        FuelRegistry.fluidListToFluids(fluidTypes).forEach {
            val rate = fluidConsumption(FuelRegistry.heatEnergyPerMilliBucket(it))
            list.add("  ${it.getLocalizedName(FluidStack(it, 1))}: ${"%.1f".format(rate)} mB/s")
        }
        list.add(Utils.plotRads("  Optimal rads: ", optimalRads))
        list.add(Utils.plotRads("Max rads:  ", absoluteMaximumShaftSpeed))
    }
}

class SteamTurbineDescriptor(baseName: String, obj: Obj3D, size: Float = 1f) :
    TurbineDescriptor(baseName, obj, size) {
    // Steam turbines are for baseload.
    override val inertia = 20f
    // Computed to equal a single 36LP Railcraft boiler, or half of a 36HP.
    override fun fluidConsumption(heat: Double) = 7200f * size
    override val tankCapacity = (7200 * size).toInt()
    // Computed to equal what you'd get from Railcraft steam engines, plus a small
    // bonus because you're using Electrical Age you crazy person you.
    // This pretty much fills up a VHV line. The generator drag gives us a bit of leeway.
    override val fluidDescription = "steam"
    override val fluidTypes = FuelRegistry.steamList
    // Steam turbines can, just barely, be started without power.
    override val efficiencyCurve = 1.1f
    override val sound = "eln:steam_turbine"
}

class GasTurbineDescriptor(basename: String, obj: Obj3D, size: Float = 1f) :
    TurbineDescriptor(basename, obj, size) {
    // The main benefit of gas turbines.
    override val inertia = 5f
    // Thin fuels run through it faster.
    override fun fluidConsumption(heat: Double) = if (heat > 0) (POWER / heat).toFloat() * size else 0f
    override val tankCapacity = (4000 * size).toInt()
    override val fluidDescription = "gasoline or gas"
    // It runs on puns.
    override val fluidTypes = FuelRegistry.gasolineList + FuelRegistry.gasList
    // Gas turbines are finicky about turbine speed.
    override val efficiencyCurve = 0.5f
    // And need to be spun up before working.
    override val efficiencyCutoff = 0.5f
    override val sound = "eln:gas_turbine"

    private companion object {
        const val POWER = 8500.0
    }
}

class TurbineElement(node: TransparentNode, desc_: TransparentNodeDescriptor) :
    SimpleShaftElement(node, desc_) {
    val desc = desc_ as TurbineDescriptor

    val tank = PreciseElementFluidHandler(desc.tankCapacity)
    var fluidRate = 0f
    var efficiency = 0f
    val turbineSlowProcess = TurbineSlowProcess()

    internal val throttle = NbtElectricalGateInput("throttle")

    internal var volume: Float by published(0f)

    inner class TurbineSlowProcess() : IProcess, INBTTReady {
        val rc = RcInterpolator(desc.inertia)

        override fun process(time: Double) {
            // Do anything at all?
            val target: Float
            val computedEfficiency = desc.efficiency(shaft.rads)
            if (computedEfficiency > 0) {
                efficiency = computedEfficiency.toFloat()
                val th = if (throttle.connectedComponents.count() > 0) throttle.normalized else 1.0
                target = (desc.fluidConsumption(tank.heatEnergyPerMilliBucket.toDouble()) * th).toFloat()
            } else {
                efficiency = 0f
                target = 0f
            }

            val drained = tank.drain(target * time).toFloat()

            rc.target = (drained / time).toFloat()
            rc.step(time.toFloat())
            fluidRate = rc.get()

            val power = fluidRate * tank.heatEnergyPerMilliBucket * efficiency
            shaft.energy += power * time.toFloat()

            volume = power / desc.maxFluidPower.toFloat()
        }

        override fun readFromNBT(nbt: NBTTagCompound?, str: String?) {
            rc.readFromNBT(nbt, str)
        }

        override fun writeToNBT(nbt: NBTTagCompound?, str: String?): NBTTagCompound? {
            return rc.writeToNBT(nbt, str)
        }
    }

    init {
        tank.setFilter(FuelRegistry.fluidListToFluids(desc.fluidTypes))
        slowProcessList.add(turbineSlowProcess)
        electricalLoadList.add(throttle)
    }

    override fun getFluidHandler() = tank

    override fun getElectricalLoad(side: Direction, lrdu: LRDU) = throttle
    override fun getThermalLoad(side: Direction?, lrdu: LRDU?) = null
    override fun getConnectionMask(side: Direction, lrdu: LRDU): Int {
        if (lrdu == LRDU.Down && (side == front || side == front.back())) return NodeBase.maskElectricalGate
        return 0
    }

    override fun status(): String {
        val wanted = desc.fluidConsumption(tank.heatEnergyPerMilliBucket.toDouble())
        return when {
            tank.heatEnergyPerMilliBucket <= 0 || tank.fluidAmount == 0 && fluidRate < 1 -> tr("has no fuel")
            shaft.rads < desc.ignitionRads -> tr("burns only above %s, turn it with a generator", Utils.plotRads("", desc.ignitionRads).trim())
            else -> tr("burns %s of %s mB/s, %s of it becomes motion", fluidRate.toInt(), wanted.toInt(), Utils.plotPercent("", efficiency.toDouble()).trim())
        }
    }

    override fun thermoMeterString(side: Direction?) = Utils.plotPercent(" Eff:", efficiency.toDouble()) + fluidRate.toString() + "mB/s"

    override fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound? {
        super.writeToNBT(nbt)
        tank.writeToNBT(nbt, "tank")
        return turbineSlowProcess.writeToNBT(nbt, "proc")
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        tank.readFromNBT(nbt, "tank")
        turbineSlowProcess.readFromNBT(nbt, "proc")
    }

    override fun getWaila(): Map<String, String> {
        var info = mutableMapOf<String, String>()
        info.put("Speed", Utils.plotRads("", shaft.rads))
        info.put("Energy", Utils.plotEnergy("", shaft.energy))
        if (Config.wailaEasyMode) {
            info.put("Efficency", Utils.plotPercent("", efficiency.toDouble()))
            info.put("Fuel usage", Utils.plotBuckets("", fluidRate / 1000.0) + "/s")
        }
        return info
    }

    override fun networkSerialize(stream: DataOutputStream) {
        super.networkSerialize(stream)
        stream.writeFloat(volume)
    }
}

class TurbineRender(entity: TransparentNodeEntity, desc: TransparentNodeDescriptor) : ShaftRender(entity, desc) {
    override val cableRender = Cable.signal.descriptor.render

    override fun networkUnserialize(stream: DataInputStream) {
        super.networkUnserialize(stream)
        volumeSetting.target = stream.readFloat()
    }
}
