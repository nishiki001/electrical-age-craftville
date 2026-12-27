package mods.eln.gridnode

import mods.eln.i18n.I18N.tr
import mods.eln.init.Cable
import mods.eln.misc.Coordinate
import mods.eln.misc.Direction
import mods.eln.misc.GhostPowerNode
import mods.eln.misc.LRDU
import mods.eln.misc.Obj3D
import mods.eln.misc.PhysicalInterpolator
import mods.eln.misc.Utils
import mods.eln.misc.preserveMatrix
import mods.eln.node.NodeBase
import mods.eln.node.transparent.TransparentNode
import mods.eln.node.transparent.TransparentNodeDescriptor
import mods.eln.node.transparent.TransparentNodeEntity
import mods.eln.sim.ElectricalLoad
import mods.eln.sim.IProcess
import mods.eln.sim.ThermalLoad
import mods.eln.sim.mna.component.Resistor
import mods.eln.sim.nbt.NbtElectricalGateInput
import mods.eln.sim.nbt.NbtElectricalLoad
import mods.eln.sim.process.destruct.VoltageStateWatchDog
import mods.eln.sim.process.destruct.WorldExplosion
import mods.eln.sixnode.electricalcable.ElectricalCableDescriptor
import mods.eln.sound.LoopedSound
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.math.Vec3d
import org.lwjgl.opengl.GL11
import java.io.DataInputStream
import java.io.DataOutputStream
import kotlin.math.abs
import kotlin.math.min

/** Four arms that a small motor swings apart: a switch for overhead lines, thrown by a signal. */
class GridSwitchDescriptor(name: String, obj: Obj3D, texture: String, cable: ElectricalCableDescriptor) :
    GridDescriptor(name, obj, GridSwitchElement::class.java, GridSwitchRender::class.java, texture, cable) {
    val resistance = cable.electricalRs

    /** What turns, around which axis, and which way. */
    private class Arm(val part: Obj3D.Obj3DPart, val x: Double, val z: Double, val way: Int)

    private val arms = listOf(
        Arm(obj.getPart("Contact_M1_ContactMMesh_1"), 4.5, 0.5, -1),
        Arm(obj.getPart("Contact_M2_ContactMMesh_2.001"), 4.5, 2.5, 1),
        Arm(obj.getPart("Contact_F1_ContactFMesh_1"), 0.5, 0.5, 1),
        Arm(obj.getPart("Contact_F2_ContactFMesh_2"), 0.5, 2.5, -1),
        Arm(obj.getPart("Belt_pulley_1_BeltPulleyMesh_1"), 4.0, 0.5, 1),
        Arm(obj.getPart("Belt_pulley_2_BeltPulleyMesh_2"), 4.0, 2.5, -1)
    )

    init {
        for (end in 0..1) {
            plus.add(obj.getPart("p${end}_Cube"))
            gnd.add(obj.getPart("g${end}_Cube"))
        }
        rotating_parts.clear()
        for (part in arrayOf("Lid_1_LidMesh_1", "Lid_2_LidMesh_2", "SwitchBase_SwitchBaseMesh", "Belt_1_BeltMesh_1", "Belt_2_BeltMesh_2"))
            static_parts.add(obj.getPart(part))
    }

    fun drawSwitch(open: Float) {
        GL11.glRotated(90.0, 0.0, 1.0, 0.0)
        GL11.glTranslated(OFFSET.x, OFFSET.y, OFFSET.z)
        for (part in static_parts) part.draw()
        for (arm in arms) preserveMatrix {
            GL11.glTranslated(-arm.x, 0.0, -arm.z)
            GL11.glRotatef(90 * open * arm.way, 0f, 1f, 0f)
            GL11.glTranslated(arm.x, 0.0, arm.z)
            arm.part.draw()
        }
    }

    override fun rotationIsFixed() = true

    override fun addInformation(stack: ItemStack?, player: EntityPlayer?, list: MutableList<String>, advanced: Boolean) {
        super.addInformation(stack, player, list, advanced)
        list.add(tr("Joins two overhead lines, or parts them on a signal."))
        list.add(tr("Its motor needs %sV.", Cable.LVU.toInt()))
    }

    companion object {
        val OFFSET = Vec3d(2.5, -0.5, 1.5)
    }
}

private fun swing() = PhysicalInterpolator(1f, 4f, 2f, 0f)

class GridSwitchElement(node: TransparentNode, descriptor: TransparentNodeDescriptor) : GridElement(node, descriptor, 12) {
    private val desc = descriptor as GridSwitchDescriptor
    private val control = NbtElectricalGateInput("control")
    private val motor = NbtElectricalLoad("motor")
    private val motorCoil = Resistor(motor, null)
    private val a = NbtElectricalLoad("a")
    private val b = NbtElectricalLoad("b")
    private val contact = Resistor(a, b)
    private val arms = swing()
    private var closed = true
    private var ghosts = emptyList<GhostPowerNode>()

    init {
        desc.cableDescriptor.applyTo(a)
        desc.cableDescriptor.applyTo(b)
        mods.eln.init.Descriptors.lowVoltageCableDescriptor.applyTo(motor)
        motorCoil.setR(IDLE)
        electricalLoadList.addAll(listOf(control, motor, a, b))
        electricalComponentList.addAll(listOf(motorCoil, contact))
        val explosion = WorldExplosion(this).machineExplosion()
        slowProcessList.add(VoltageStateWatchDog().set(motor).setUNominal(Cable.LVU).set(explosion))
        slowProcessList.add(VoltageStateWatchDog().set(a).setUNominal(GRID).set(explosion))
        slowProcessList.add(VoltageStateWatchDog().set(b).setUNominal(GRID).set(explosion))
        slowProcessList.add(IProcess { swing(it) })
    }

    override fun initialize() {
        setContact()
        ghosts = listOf(
            GhostPowerNode(node.coordinate, front, Coordinate(-1, 0, -1, 0), motor),
            GhostPowerNode(node.coordinate, front, Coordinate(-1, 0, 0, 0), control, NodeBase.maskElectricalInputGate)
        )
        ghosts.forEach { it.initialize() }
        super.initialize()
    }

    override fun onBreakElement() {
        super.onBreakElement()
        ghosts.forEach { it.onBreakBlock() }
    }

    private fun setContact() = if (closed) contact.setR(desc.resistance) else contact.highImpedance()

    private fun swing(time: Double) {
        val target = if (control.stateHigh()) 1f else 0f
        val moving = abs(arms.get() - target) > 0.01f
        motorCoil.setR(if (moving) MOVING else IDLE)
        if (!moving) return
        // Without current the arms stay where they are.
        val strength = min(abs(motor.u) / Cable.LVU, 1.0)
        if (strength < 0.5) return
        arms.target = target
        arms.step((time * strength).toFloat())
        val close = if (closed) arms.get() < PART else arms.get() < TOUCH
        if (close != closed) {
            closed = close
            setContact()
        }
        needPublish()
    }

    override fun getGridElectricalLoad(side: Direction): ElectricalLoad? = when (side) {
        front.left() -> a
        front.right() -> b
        else -> null
    }

    override fun canConnect(other: GridElement) = true

    override fun getCablePoint(side: Direction, i: Int): Vec3d {
        val end = if (side == front.right()) 1 else 0
        val point = (if (i == 0) desc.plus else desc.gnd)[end].boundingBox().centre().add(GridSwitchDescriptor.OFFSET)
        return Vec3d(point.z, point.y, -point.x)
    }

    override fun getElectricalLoad(side: Direction, lrdu: LRDU): ElectricalLoad? = null
    override fun getThermalLoad(side: Direction, lrdu: LRDU): ThermalLoad? = null
    override fun getConnectionMask(side: Direction, lrdu: LRDU) = 0

    override fun multiMeterString(side: Direction): String = Utils.plotUIP(a.u, a.i) + " / " + Utils.plotUIP(b.u, b.i)
    override fun thermoMeterString(side: Direction) = ""

    override fun getWaila(): Map<String, String> = linkedMapOf(
        tr("Switch") to if (closed) tr("Closed") else tr("Open"),
        tr("Motor") to Utils.plotVolt("", motor.u),
        tr("Power") to Utils.plotPower("", contact.p)
    )

    override fun networkSerialize(stream: DataOutputStream) {
        super.networkSerialize(stream)
        stream.writeFloat(arms.get())
        stream.writeBoolean(closed && arms.get() > TOUCH && abs(contact.i) > 0.01)
    }

    override fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound {
        super.writeToNBT(nbt)
        nbt.setFloat("arms", arms.get())
        nbt.setBoolean("open", !closed)
        return nbt
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        arms.setPos(nbt.getFloat("arms"))
        closed = !nbt.getBoolean("open")
    }

    private companion object {
        const val GRID = 51200.0
        const val IDLE = 10000.0
        const val MOVING = 20.0

        /** How far the arms are apart when the arc breaks, and when they touch again. */
        const val PART = 0.5f
        const val TOUCH = 0.1f
    }
}

class GridSwitchRender(entity: TransparentNodeEntity, descriptor: TransparentNodeDescriptor) : GridRender(entity, descriptor) {
    private val desc = descriptor as GridSwitchDescriptor
    private var open = 0f
    private var shown = 0f
    private var arcing = false

    init {
        addLoopedSound(object : LoopedSound("eln:arc", coordinate()) {
            override fun getVolume() = if (arcing) 1f else 0f
        })
    }

    override fun networkUnserialize(stream: DataInputStream) {
        super.networkUnserialize(stream)
        open = stream.readFloat()
        arcing = stream.readBoolean()
    }

    override fun refresh(deltaT: Float) {
        super.refresh(deltaT)
        shown += (open - shown) * min(1f, deltaT * 10)
    }

    override fun drawBody() = preserveMatrix {
        front.glRotateXnRef()
        desc.drawSwitch(shown)
    }
}
