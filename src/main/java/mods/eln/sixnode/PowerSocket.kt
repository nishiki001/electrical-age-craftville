package mods.eln.sixnode

import mods.eln.gui.GuiHelper
import mods.eln.gui.GuiScreenEln
import mods.eln.gui.GuiTextFieldEln
import mods.eln.gui.IGuiObject
import mods.eln.i18n.I18N.tr
import mods.eln.misc.Direction
import mods.eln.misc.LRDU
import mods.eln.misc.Obj3D
import mods.eln.misc.Utils
import mods.eln.misc.VoltageLevelColor
import mods.eln.node.NodeBase
import mods.eln.node.published
import mods.eln.node.six.SixNode
import mods.eln.node.six.SixNodeDescriptor
import mods.eln.node.six.SixNodeElement
import mods.eln.node.six.SixNodeElementRender
import mods.eln.node.six.SixNodeEntity
import mods.eln.sim.ElectricalLoad
import mods.eln.sim.IProcess
import mods.eln.sim.ThermalLoad
import mods.eln.sim.mna.component.VoltageSource
import mods.eln.sim.nbt.NbtElectricalLoad
import mods.eln.sixnode.electricalcable.ElectricalCableDescriptor
import mods.eln.sixnode.lampsupply.LampSupplyElement
import net.minecraft.client.gui.GuiScreen
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import java.io.DataInputStream
import java.io.DataOutputStream

/** The other end of a lamp supply, for everything that is not a lamp: it gives out what the supply on its channel takes in. */
class PowerSocketDescriptor(name: String, obj: Obj3D, socket: String, val cable: ElectricalCableDescriptor) :
    SixNodeDescriptor(name, PowerSocketElement::class.java, PowerSocketRender::class.java) {
    private val parts = arrayOf(obj.getPart("SocketBase"), obj.getPart(socket))

    init {
        voltageLevelColor = VoltageLevelColor.fromCable(cable)
    }

    fun draw() = parts.forEach { it.draw() }

    override fun getFrontFromPlace(side: Direction, player: EntityPlayer): LRDU = LRDU.Down

    override fun addInformation(stack: ItemStack?, player: EntityPlayer?, list: MutableList<String>, advanced: Boolean) {
        super.addInformation(stack, player, list, advanced)
        list.add(tr("Gives out the power of a lamp supply"))
        list.add(tr("nearby that sends on the same channel."))
        list.add(tr("The supply must have %s V too.", Utils.plotValue(cable.electricalNominalVoltage)))
    }
}

class PowerSocketElement(sixNode: SixNode, side: Direction, descriptor: SixNodeDescriptor) : SixNodeElement(sixNode, side, descriptor) {
    private val desc = descriptor as PowerSocketDescriptor
    private val load = NbtElectricalLoad("load")
    private val source = VoltageSource("source", load, null)
    private var channel by published("Default channel")

    init {
        electricalLoadList.add(load)
        electricalComponentList.add(source)
        slowProcessList.add(IProcess { supply() })
    }

    /** What is drawn here weighs on the supply, just as a lamp does. */
    private fun supply() {
        val supply = LampSupplyElement.nearest(channel, sixNode.coordinate)?.takeIf { it.element.getChannelState(it.id) }?.element
        val voltage = supply?.powerLoad?.u ?: 0.0
        if (supply != null && source.u > 0 && source.i > 0) supply.addToRp(source.u / source.i)
        source.u = if (voltage in 0.0..desc.cable.electricalNominalVoltage * HIGHEST) voltage else 0.0
    }

    override fun initialize() = desc.cable.applyTo(load)

    override fun getElectricalLoad(lrdu: LRDU): ElectricalLoad = load
    override fun getThermalLoad(lrdu: LRDU): ThermalLoad? = null
    override fun getConnectionMask(lrdu: LRDU) = NodeBase.maskElectricalPower
    override fun multiMeterString(): String = Utils.plotUIP(load.u, source.i)
    override fun thermoMeterString() = ""

    override fun getWaila(): Map<String, String> = mapOf(
        tr("Channel") to channel,
        tr("Voltage") to Utils.plotVolt("", load.u)
    )

    override fun hasGui() = true

    override fun networkSerialize(stream: DataOutputStream) {
        super.networkSerialize(stream)
        stream.writeUTF(channel)
    }

    override fun networkUnserialize(stream: DataInputStream) {
        super.networkUnserialize(stream)
        if (stream.readByte() == SET_CHANNEL) channel = stream.readUTF()
    }

    override fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound {
        super.writeToNBT(nbt)
        nbt.setString("channel", channel)
        return nbt
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        channel = nbt.getString("channel")
    }

    companion object {
        const val SET_CHANNEL: Byte = 1
        private const val HIGHEST = 1.3
    }
}

class PowerSocketRender(entity: SixNodeEntity, side: Direction, descriptor: SixNodeDescriptor) : SixNodeElementRender(entity, side, descriptor) {
    private val desc = descriptor as PowerSocketDescriptor
    var channel = ""
        private set

    override fun draw() {
        super.draw()
        desc.draw()
    }

    override fun getCableRender(lrdu: LRDU) = desc.cable.render

    override fun newGuiDraw(side: Direction, player: EntityPlayer): GuiScreen = PowerSocketGui(this)

    override fun publishUnserialize(stream: DataInputStream) {
        super.publishUnserialize(stream)
        channel = stream.readUTF()
    }
}

class PowerSocketGui(private val render: PowerSocketRender) : GuiScreenEln() {
    private lateinit var channel: GuiTextFieldEln

    override fun initGui() {
        super.initGui()
        channel = newGuiTextField(6, 6, 220)
        channel.text = render.channel
        channel.setComment(0, tr("Specify the supply channel"))
    }

    override fun newHelper() = GuiHelper(this, 232, 24)

    override fun guiObjectEvent(`object`: IGuiObject) {
        if (`object` === channel) render.clientSetString(PowerSocketElement.SET_CHANNEL, channel.text)
        super.guiObjectEvent(`object`)
    }
}
