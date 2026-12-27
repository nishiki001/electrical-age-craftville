package mods.eln.transparentnode.floodlight

import mods.eln.gui.GuiContainerEln
import mods.eln.gui.GuiVerticalTrackBar
import mods.eln.gui.HelperStdContainer
import mods.eln.gui.IGuiObject
import mods.eln.gui.ISlotSkin.SlotSkin
import mods.eln.gui.ISlotWithComment
import mods.eln.gui.SlotWithSkin
import mods.eln.i18n.I18N.tr
import mods.eln.misc.BasicContainer
import mods.eln.misc.Direction
import mods.eln.misc.LRDU
import mods.eln.node.transparent.TransparentNodeDescriptor
import mods.eln.node.transparent.TransparentNodeElementInventory
import mods.eln.node.transparent.TransparentNodeElementRender
import mods.eln.node.transparent.TransparentNodeEntity
import net.minecraft.client.renderer.GLAllocation
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.inventory.IInventory
import net.minecraft.inventory.Slot
import net.minecraft.item.ItemStack
import org.lwjgl.opengl.GL11
import java.io.DataInputStream

private class BulbSlot(inventory: IInventory, id: Int, x: Int, y: Int, private val desc: FloodlightDescriptor) :
    SlotWithSkin(inventory, id, x, y, SlotSkin.medium), ISlotWithComment {
    override fun isItemValid(stack: ItemStack) = desc.accepts(stack)
    override fun getSlotStackLimit() = 1
    override fun getComment(list: MutableList<String>) {
        list.add(tr("Halogen or LED bulb, %sV", desc.voltage.toInt()))
    }
}

class FloodlightContainer(player: EntityPlayer, bulbs: IInventory, desc: FloodlightDescriptor) :
    BasicContainer(player, bulbs, arrayOf<Slot>(BulbSlot(bulbs, 0, 26, 24, desc), BulbSlot(bulbs, 1, 26, 46, desc)))

class FloodlightRender(entity: TransparentNodeEntity, descriptor: TransparentNodeDescriptor) : TransparentNodeElementRender(entity, descriptor) {
    val desc = descriptor as FloodlightDescriptor
    private val bulbs = TransparentNodeElementInventory(2, 1, this)
    private val fitted = BooleanArray(2)
    private val pose = GLAllocation.createDirectFloatBuffer(16)
    private var powered = false
    var turn = 0f
        private set
    var tilt = 0f
        private set
    var width = 0f
        private set

    override fun getInventory(): IInventory = bulbs

    override fun networkUnserialize(stream: DataInputStream) {
        super.networkUnserialize(stream)
        val ahead = front.applyLRDU(LRDU.fromInt(stream.readByte().toInt()))
        turn = stream.readFloat()
        tilt = stream.readFloat()
        width = stream.readFloat()
        powered = stream.readBoolean()
        for (i in 0..1) fitted[i] = stream.readBoolean()
        // The model looks along x and stands on y.
        val aim = Aim(front, ahead)
        pose.clear()
        for (axis in arrayOf(aim.toWorld(0.0, 0.0, 1.0), aim.toWorld(0.0, 1.0, 0.0), aim.toWorld(-1.0, 0.0, 0.0)))
            pose.put(axis.x.toFloat()).put(axis.y.toFloat()).put(axis.z.toFloat()).put(0f)
        pose.put(0f).put(0f).put(0f).put(1f)
        pose.flip()
    }

    override fun draw() {
        GL11.glMultMatrix(pose)
        desc.draw(turn, tilt, fitted, powered)
    }

    override fun newGuiDraw(side: Direction, player: EntityPlayer) = FloodlightGui(player, this)
}

class FloodlightGui(player: EntityPlayer, private val render: FloodlightRender) :
    GuiContainerEln(FloodlightContainer(player, render.inventory, render.desc)) {
    private class Setting(val bar: GuiVerticalTrackBar, val id: Byte, val text: String, val value: () -> Float)

    private var settings = emptyList<Setting>()

    override fun newHelper() = HelperStdContainer(this)

    override fun initGui() {
        super.initGui()
        fun setting(column: Int, id: Byte, max: Float, text: String, value: () -> Float): Setting {
            val bar = newGuiVerticalTrackBar(74 + column * 32, 10, 20, 60)
            bar.setStepIdMax(max.toInt())
            bar.setEnable(!render.desc.motorized)
            bar.setRange(0f, max)
            bar.value = value()
            return Setting(bar, id, text, value)
        }
        settings = listOf(
            setting(0, FloodlightElement.SET_TURN, FloodlightElement.MAX_TURN, tr("Turn")) { render.turn },
            setting(1, FloodlightElement.SET_TILT, FloodlightElement.MAX_TILT, tr("Tilt")) { render.tilt },
            setting(2, FloodlightElement.SET_WIDTH, FloodlightElement.MAX_WIDTH, tr("Beam width")) { render.width }
        )
    }

    override fun preDraw(f: Float, x: Int, y: Int) {
        super.preDraw(f, x, y)
        for (setting in settings) {
            if (render.desc.motorized) setting.bar.value = setting.value()
            setting.bar.setComment(0, "${setting.text}: ${setting.bar.value.toInt()}\u00B0")
        }
    }

    override fun guiObjectEvent(obj: IGuiObject) {
        super.guiObjectEvent(obj)
        settings.firstOrNull { it.bar === obj }?.let { render.clientSendFloat(it.id, it.bar.value) }
    }
}
