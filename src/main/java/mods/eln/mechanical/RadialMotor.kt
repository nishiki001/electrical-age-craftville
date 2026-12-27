package mods.eln.mechanical

import mods.eln.init.Cable
import mods.eln.init.Config
import mods.eln.Eln
import mods.eln.fluid.FuelRegistry
import mods.eln.fluid.PreciseElementFluidHandler
import mods.eln.ghost.GhostGroup
import mods.eln.i18n.I18N.tr
import mods.eln.misc.Direction
import mods.eln.misc.INBTTReady
import mods.eln.misc.LRDU
import mods.eln.misc.Obj3D
import mods.eln.misc.RcInterpolator
import mods.eln.misc.Utils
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
import net.minecraft.util.math.BlockPos
import net.minecraftforge.fluids.capability.IFluidHandler
import org.lwjgl.opengl.GL11
import java.io.DataInputStream
import java.io.DataOutputStream
import kotlin.math.cos
import kotlin.math.pow

class RadialMotorDescriptor(baseName: String, obj: Obj3D) :
    SimpleShaftDescriptor(baseName, RadialMotorElement::class, RadialMotorRender::class, EntityMetaTag.Basic), ShaftEngine {
    companion object {
        const val GAS_GUZZLER_CONSTANT = 0.5
    }

    /** The two lower blocks with the red box, where the pipe goes. */
    val inlet = GhostGroup().apply { addRectangle(-1, -1, -1, 0, -2, -2) }

    override val sound = "eln:RadialEngine"
    override val static = arrayOf(
        obj.getPart("Body_Cylinder.001")
    )
    override val rotating = arrayOf(
        obj.getPart("Shaft")
    )
    override fun preDraw() {
        GL11.glTranslated(-0.5, -1.5, 0.5)
    }
    // Overall time for steam input changes to take effect, in seconds.
    val inertia: Float = 3f
    // Maximum fluid consumed per second, mB.
    val fluidConsumption: Float = 64f
    // How we describe the fluid in the tooltip.
    val fluidDescription: String = "gasoline or gas"
    // The fluids actually accepted.
    val fluidTypes: Array<String> = FuelRegistry.gasolineList + FuelRegistry.gasList
    // Width of the efficiency curve.
    // <1 means "Can't be started without power".
    val efficiencyCurve: Float = 1.5f
    val optimalRads = absoluteMaximumShaftSpeed * 0.8f
    override val fluids get() = fluidTypes
    override val delay get() = inertia
    override fun fluidConsumption(heat: Double) = fluidConsumption
    override val ignitionRads = 0.0
    override fun efficiency(rads: Double) = if (rads > 0.7 * absoluteMaximumShaftSpeed) {
        cos(((rads - optimalRads) / (optimalRads * efficiencyCurve)) * (Math.PI / 2)).pow(3.0).coerceAtLeast(0.0) * GAS_GUZZLER_CONSTANT
    } else {
        0.25
    }
    // Power stats
    val power: List<Double> by lazy {
        fluidTypes.map { FuelRegistry.heatEnergyPerMilliBucket(it) * fluidConsumption }
    }
    val maxFluidPower: Double by lazy {
        power.max()
    }
    val minFluidPower: Double by lazy {
        power.min()
    }

    @Suppress("CanBePrimaryConstructorProperty") // If you do that, it changes the constructor and BLAMO, Crash!
    override val obj: Obj3D = obj

    override fun addInformation(stack: ItemStack, player: EntityPlayer, list: MutableList<String>, par4: Boolean) {
        list.add(tr("Converts %s into mechanical energy.",fluidDescription))
        list.add(tr("The pipe goes to the red box, at one of its two lower blocks."))
        list.add(tr("Starts by itself. Without a load or a throttle signal"))
        list.add(tr("it speeds up until it bursts."))
        list.add(tr("Nominal usage ->"))
        list.add("  "+ tr("%s input: %s mB/s",fluidDescription.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },fluidConsumption))
        if (power.isEmpty()) {
            list.add("  "+ tr("No valid fluids for this turbine!"))
        } else if (power.size == 1) {
            list.add(Utils.plotPower(tr("  Power out: "),power[0]))

        } else {
            list.add("  "+ tr("Power out: %s - %s",Utils.plotPower(minFluidPower  * GAS_GUZZLER_CONSTANT),Utils.plotPower(maxFluidPower * GAS_GUZZLER_CONSTANT)))
        }
        list.add(Utils.plotRads(tr("  Optimal rads: "), optimalRads))
        list.add(Utils.plotRads(tr("Max rads:  "),absoluteMaximumShaftSpeed))
    }
}

class RadialMotorElement(node: TransparentNode, transparentNodeDescriptor: TransparentNodeDescriptor) :
    SimpleShaftElement(node, transparentNodeDescriptor) {
    val desc = transparentNodeDescriptor as RadialMotorDescriptor

    val tank = PreciseElementFluidHandler(4000)
    var fluidRate = 0f
    var efficiency = 0f
    val radialMotorSlowProcess = RadialMotorSlowProcess()

    internal val throttle = NbtElectricalGateInput("throttle")

    internal var volume: Float by published(0f)

    inner class RadialMotorSlowProcess : IProcess, INBTTReady {
        val rc = RcInterpolator(desc.inertia)

        override fun process(time: Double) {
            // Do anything at all?
            val target: Float
            efficiency = desc.efficiency(shaft.rads).toFloat()
            val th = if (throttle.connectedComponents.isNotEmpty()) throttle.normalized else 1.0
            target = (desc.fluidConsumption * th).toFloat()

            val drained = tank.drain(target * time).toFloat()

            rc.target = (drained / time).toFloat()
            rc.step(time.toFloat())
            fluidRate = rc.get()

            val power = fluidRate * tank.heatEnergyPerMilliBucket * efficiency
            shaft.energy += power * time.toFloat()

            volume = if (fluidRate > 0.25) {
                0.75f.coerceAtLeast((power / desc.maxFluidPower).toFloat())
            } else {
                0.0f
            }
        }

        override fun readFromNBT(nbt: NBTTagCompound, str: String) {
            rc.readFromNBT(nbt, str)
        }

        override fun writeToNBT(nbt: NBTTagCompound, str: String): NBTTagCompound? {
            return rc.writeToNBT(nbt, str)
        }
    }

    init {
        tank.setFilter(FuelRegistry.fluidListToFluids(desc.fluidTypes))
        slowProcessList.add(radialMotorSlowProcess)
        electricalLoadList.add(throttle)
    }

    override fun status(): String =
        if (tank.fluidAmount == 0) tr("has no fuel") else tr("burns %s of %s mB/s", fluidRate.toInt(), desc.fluidConsumption.toInt())

    /** By hand it can be filled anywhere. */
    override fun getFluidHandler() = tank

    override fun getFluidHandler(at: BlockPos): IFluidHandler? {
        val middle = node!!.coordinate.pos
        return if (desc.inlet.holds(front, at.x - middle.x, at.y - middle.y, at.z - middle.z)) tank else null
    }

    override fun getElectricalLoad(side: Direction, lrdu: LRDU) = throttle
    override fun getThermalLoad(side: Direction, lrdu: LRDU) = null
    override fun getConnectionMask(side: Direction, lrdu: LRDU): Int {
        return NodeBase.maskElectricalInputGate
    }

    override fun thermoMeterString(side: Direction): String = Utils.plotPercent(" Eff:", efficiency.toDouble()) + fluidRate.toString() + "mB/s"

    override fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound? {
        super.writeToNBT(nbt)
        tank.writeToNBT(nbt, "tank")
        radialMotorSlowProcess.writeToNBT(nbt, "proc")
        return nbt
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        tank.readFromNBT(nbt, "tank")
        radialMotorSlowProcess.readFromNBT(nbt, "proc")
    }

    override fun getWaila(): Map<String, String> {
        val info = mutableMapOf<String, String>()
        info[tr("Speed")] = Utils.plotRads("", shaft.rads)
        info[tr("Energy")] = Utils.plotEnergy("", shaft.energy)
        if (Config.wailaEasyMode) {
            info[tr("Efficiency")] = Utils.plotPercent("", efficiency.toDouble())
            info[tr("Fuel usage")] = Utils.plotBuckets("", fluidRate / 1000.0) + "/s"
        }
        return info
    }

    override fun networkSerialize(stream: DataOutputStream) {
        super.networkSerialize(stream)
        stream.writeFloat(volume)
    }
}

// TODO: Particles flying out the exhaust pipe
class RadialMotorRender(entity: TransparentNodeEntity, desc: TransparentNodeDescriptor) : ShaftRender(entity, desc) {
    override val cableRender = Cable.signal.descriptor.render

    override fun networkUnserialize(stream: DataInputStream) {
        super.networkUnserialize(stream)
        volumeSetting.target = stream.readFloat()
    }

    // Prevents it from not rendering when the main block is just out of frame.
    override fun cameraDrawOptimisation() = false
}
