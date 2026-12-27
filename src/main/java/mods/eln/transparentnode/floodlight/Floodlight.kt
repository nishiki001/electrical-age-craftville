package mods.eln.transparentnode.floodlight

import mods.eln.i18n.I18N.tr
import mods.eln.init.Cable
import mods.eln.item.LampDescriptor
import mods.eln.light.LightBlock
import mods.eln.misc.Direction
import mods.eln.misc.LRDU
import mods.eln.misc.Obj3D
import mods.eln.misc.Utils
import mods.eln.misc.UtilsClient
import mods.eln.misc.VoltageLevelColor
import mods.eln.node.NodeBase
import mods.eln.node.transparent.TransparentNode
import mods.eln.node.transparent.TransparentNodeDescriptor
import mods.eln.node.transparent.TransparentNodeElement
import mods.eln.node.transparent.TransparentNodeElementInventory
import mods.eln.sim.ElectricalLoad
import mods.eln.sim.IProcess
import mods.eln.sim.ThermalLoad
import mods.eln.sim.mna.component.Resistor
import mods.eln.sim.mna.misc.MnaConst
import mods.eln.sim.nbt.NbtElectricalGateInput
import mods.eln.sim.nbt.NbtElectricalLoad
import mods.eln.sim.process.destruct.VoltageStateWatchDog
import mods.eln.sim.process.destruct.WorldExplosion
import mods.eln.sixnode.lampsocket.LampSocketType
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.inventory.IInventory
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.math.Vec3d
import org.lwjgl.opengl.GL11
import java.io.DataInputStream
import java.io.DataOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/** Two bulbs behind one reflector, on any surface. The motorized one is aimed by three signals. */
class FloodlightDescriptor(name: String, obj: Obj3D, val motorized: Boolean) :
    TransparentNodeDescriptor(name, FloodlightElement::class.java, FloodlightRender::class.java) {
    private val base = obj.getPart("Lamp_Base_Cube.008")
    private val swivel = obj.getPart("Lamp_Swivel_Cube.014")
    private val head = obj.getPart("Lamp_Head_Cylinder.004")
    private val off = arrayOf(obj.getPart("Lamp1_OFF_Cylinder.003"), obj.getPart("Lamp2_OFF_Cylinder.002"))
    private val on = arrayOf(obj.getPart("Lamp1_ON_Cylinder.000"), obj.getPart("Lamp2_ON_Cylinder.001"))

    val voltage = if (motorized) Cable.MVU else Cable.LVU

    init {
        voltageLevelColor = VoltageLevelColor.fromVoltage(voltage)
    }

    /** The front is the way up from whatever it stands on. */
    override fun getFrontFromPlace(side: Direction, player: EntityLivingBase?): Direction = side.inverse

    override fun mustHaveFloor() = false

    override fun addInformation(stack: ItemStack?, player: EntityPlayer?, list: MutableList<String>, advanced: Boolean) {
        super.addInformation(stack, player, list, advanced)
        list.add(tr("Lights up large spaces, up to %s blocks away.", 2 * FloodlightElement.THROW))
        list.add(tr("Takes one or two halogen or LED bulbs for %sV.", voltage.toInt()))
        list.add(tr("Fits on floors, walls and ceilings; a wrench turns it."))
        if (motorized) list.add(tr("Signals from the sides turn and tilt it, one from the front opens the beam."))
    }

    fun draw(turn: Float, tilt: Float, bulbs: BooleanArray, powered: Boolean) {
        GL11.glTranslated(-0.5, -0.5, 0.5)
        base.draw()
        around(turn + 90, 0f, 1f)
        swivel.draw()
        around(-tilt, 1f, 0f)
        head.draw()
        for (i in 0..1) if (bulbs[i]) if (powered) UtilsClient.drawLight(on[i]) else off[i].draw()
    }

    private fun around(angle: Float, x: Float, y: Float) {
        GL11.glTranslated(0.5, 0.5, -0.5)
        GL11.glRotatef(angle, x, y, 0f)
        GL11.glTranslated(-0.5, -0.5, 0.5)
    }

    fun accepts(stack: ItemStack): Boolean {
        val bulb = Utils.getItemObject(stack) as? LampDescriptor ?: return false
        return bulb.nominalU == voltage && (bulb.socket == LampSocketType.Halogen || bulb.type == LampDescriptor.Type.LED)
    }
}

/** Where a floodlight points: [up] is away from what it stands on, [ahead] the way it faces with nothing turned. */
class Aim(val up: Direction, val ahead: Direction) {
    private val y = up.vector()
    private val z = ahead.vector()
    val right: Vec3d = y.crossProduct(z)

    /** The lamp's own right, up and ahead as a direction in the world. */
    fun toWorld(right: Double, up: Double, ahead: Double): Vec3d = this.right.scale(right).add(y.scale(up)).add(z.scale(ahead))

    companion object {
        fun Direction.vector(): Vec3d = DoubleArray(3).also { applyTo(it, 1.0) }.let { Vec3d(it[0], it[1], it[2]) }
    }
}

class FloodlightElement(node: TransparentNode, descriptor: TransparentNodeDescriptor) : TransparentNodeElement(node, descriptor) {
    private val desc = descriptor as FloodlightDescriptor
    private val bulbs = TransparentNodeElementInventory(2, 1, this)
    private val load = NbtElectricalLoad("load")
    private val lamps = Array(2) { Resistor(load, null) }
    private val turnGate = NbtElectricalGateInput("turn")
    private val tiltGate = NbtElectricalGateInput("tilt")
    private val widthGate = NbtElectricalGateInput("width")

    /** Which of the four ways around [front] it faces. */
    private var quarter = 0
    private var turn = 0f
    private var tilt = 0f
    private var width = 20f
    private var untilShine = 0
    private var wornFor = 0.0

    init {
        load.setRs(MnaConst.noImpedance)
        electricalLoadList.add(load)
        electricalComponentList.addAll(lamps)
        if (desc.motorized) electricalLoadList.addAll(listOf(turnGate, tiltGate, widthGate))
        slowProcessList.add(VoltageStateWatchDog().set(load).setUNominal(desc.voltage).set(WorldExplosion(this).machineExplosion()))
        slowProcessList.add(IProcess { run(it) })
    }

    private val ahead: Direction get() = front.applyLRDU(LRDU.fromInt(quarter))
    private val mountRight: Direction get() = Aim(front, ahead).right.let { v -> Direction.values().first { d -> with(Aim) { d.vector() }.dotProduct(v) > 0.5 } }

    private fun bulb(slot: Int) = Utils.getItemObject(bulbs.getStackInSlot(slot)) as? LampDescriptor

    override fun initialize() {
        fitBulbs()
        connect()
    }

    private fun fitBulbs() {
        for (i in 0..1) bulb(i)?.applyTo(lamps[i]) ?: lamps[i].highImpedance()
    }

    override fun inventoryChange(inventory: IInventory?) {
        super.inventoryChange(inventory)
        fitBulbs()
        needPublish()
    }

    private fun run(time: Double) {
        if (desc.motorized) aim(
            (turnGate.normalized * MAX_TURN).toFloat(), (tiltGate.normalized * MAX_TILT).toFloat(), (widthGate.normalized * MAX_WIDTH).toFloat()
        )
        val voltage = abs(load.u)
        val light = max(bulb(0)?.lightAt(voltage) ?: 0, bulb(1)?.lightAt(voltage) ?: 0)
        if (light != node.lightValue) {
            node.lightValue = light
            untilShine = 0
            needPublish()
        }
        if (light == 0) return
        if (--untilShine < 0) {
            untilShine = LightBlock.PERIOD
            shine(light, voltage)
        }
        wornFor += time
        if (wornFor >= WEAR_EVERY) {
            for (i in 0..1) if (bulb(i)?.wear(bulbs.getStackInSlot(i), voltage, wornFor) == true) {
                bulbs.setInventorySlotContents(i, ItemStack.EMPTY)
                inventoryChange(bulbs)
            }
            wornFor = 0.0
        }
    }

    private fun aim(turn: Float, tilt: Float, width: Float) {
        if (abs(turn - this.turn) < 1 && abs(tilt - this.tilt) < 1 && abs(width - this.width) < 1) return
        this.turn = turn
        this.tilt = tilt
        this.width = width
        untilShine = 0
        needPublish()
    }

    /** A bundle of rays: one down the middle, and rings of them out to the edge of the beam. */
    private fun shine(light: Int, voltage: Double) {
        val aim = Aim(front, ahead)
        val a = turn * PI / 180
        val b = tilt * PI / 180
        val middle = Vec3d(cos(b) * sin(a), sin(b), cos(b) * cos(a))
        val side = Vec3d(cos(a), 0.0, -sin(a))
        val above = middle.crossProduct(side)
        val reach = THROW * (0..1).count { (bulb(it)?.lightAt(voltage) ?: 0) > 0 }
        val rings = ceil(width / RING).toInt()
        for (ring in 0..rings) {
            val off = if (rings == 0) 0.0 else width / 2.0 * ring / rings * PI / 180
            val rays = if (ring == 0) 1 else ring * 6
            for (ray in 0 until rays) {
                val around = 2 * PI * ray / rays
                val v = middle.scale(cos(off)).add(side.scale(sin(off) * cos(around))).add(above.scale(sin(off) * sin(around)))
                LightBlock.shine(world(), coordinate().pos, aim.toWorld(v.x, v.y, v.z), (reach / cos(off)).toInt(), STEP, light)
            }
        }
    }

    /** Cables lie on what the lamp stands on. */
    private fun atBase(side: Direction, lrdu: LRDU) = side.applyLRDU(lrdu) == front.inverse

    override fun getElectricalLoad(side: Direction, lrdu: LRDU): ElectricalLoad? = when {
        !atBase(side, lrdu) -> null
        side == ahead.inverse -> load
        !desc.motorized -> null
        side == ahead -> widthGate
        side == mountRight -> turnGate
        else -> tiltGate
    }

    override fun getThermalLoad(side: Direction, lrdu: LRDU): ThermalLoad? = null

    override fun getConnectionMask(side: Direction, lrdu: LRDU): Int = when {
        !atBase(side, lrdu) -> 0
        side == ahead.inverse -> NodeBase.maskElectricalPower
        desc.motorized -> NodeBase.maskElectricalInputGate
        else -> 0
    }

    override fun onBlockActivated(player: EntityPlayer, side: Direction, vx: Float, vy: Float, vz: Float): Boolean {
        if (Utils.isPlayerUsingWrench(player)) {
            quarter = (quarter + 1) % 4
            reconnect()
            needPublish()
            return true
        }
        val held = player.heldItemMainhand
        val slot = (0..1).firstOrNull { bulbs.getStackInSlot(it).isEmpty } ?: return false
        if (!desc.accepts(held)) return false
        bulbs.setInventorySlotContents(slot, held.splitStack(1))
        inventoryChange(bulbs)
        return true
    }

    override fun hasGui() = true
    override fun getInventory(): IInventory = bulbs
    override fun newContainer(side: Direction, player: EntityPlayer) = FloodlightContainer(player, bulbs, desc)

    override fun networkSerialize(stream: DataOutputStream) {
        super.networkSerialize(stream)
        stream.writeByte(quarter)
        stream.writeFloat(turn)
        stream.writeFloat(tilt)
        stream.writeFloat(width)
        stream.writeBoolean(node.lightValue > 0)
        for (i in 0..1) stream.writeBoolean(!bulbs.getStackInSlot(i).isEmpty)
    }

    override fun networkUnserialize(stream: DataInputStream): Byte {
        val id = super.networkUnserialize(stream)
        if (id !in SET_TURN..SET_WIDTH || desc.motorized) return id
        val value = stream.readFloat()
        if (!value.isFinite()) return id
        when (id) {
            SET_TURN -> aim(value.coerceIn(0f, MAX_TURN), tilt, width)
            SET_TILT -> aim(turn, value.coerceIn(0f, MAX_TILT), width)
            SET_WIDTH -> aim(turn, tilt, value.coerceIn(0f, MAX_WIDTH))
        }
        return id
    }

    override fun multiMeterString(side: Direction): String = Utils.plotUIP(load.u, lamps.sumOf { it.current })
    override fun thermoMeterString(side: Direction) = ""

    override fun getWaila(): Map<String, String> = linkedMapOf(
        tr("Voltage") to Utils.plotVolt("", load.u),
        tr("Power consumption") to Utils.plotPower("", lamps.sumOf { it.p }),
        tr("Bulbs") to (0..1).mapNotNull { bulb(it)?.name }.joinToString().ifEmpty { tr("None") }
    )

    override fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound {
        super.writeToNBT(nbt)
        nbt.setByte("quarter", quarter.toByte())
        nbt.setFloat("turn", turn)
        nbt.setFloat("tilt", tilt)
        nbt.setFloat("width", width)
        return nbt
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        quarter = nbt.getByte("quarter").toInt() and 3
        turn = nbt.getFloat("turn")
        tilt = nbt.getFloat("tilt")
        width = nbt.getFloat("width")
    }

    companion object {
        const val SET_TURN: Byte = 1
        const val SET_TILT: Byte = 2
        const val SET_WIDTH: Byte = 3
        const val MAX_TURN = 360f
        const val MAX_TILT = 180f
        const val MAX_WIDTH = 45f

        /** How far one bulb reaches. */
        const val THROW = 16
        private const val STEP = 4
        private const val RING = 15.0
        private const val WEAR_EVERY = 5.0
    }
}
