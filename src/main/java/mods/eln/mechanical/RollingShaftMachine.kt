package mods.eln.mechanical

import mods.eln.Eln
import mods.eln.gui.GuiContainerEln
import mods.eln.gui.HelperStdContainer
import mods.eln.gui.ISlotSkin.SlotSkin
import mods.eln.gui.SlotWithSkinAndComment
import mods.eln.i18n.I18N.tr
import mods.eln.misc.*
import mods.eln.node.transparent.*
import mods.eln.init.Descriptors
import mods.eln.sim.ElectricalStackMachineProcess
import net.minecraft.util.EnumFacing
import kotlin.math.min
import net.minecraft.client.gui.GuiScreen
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.inventory.Container
import net.minecraft.inventory.IInventory
import net.minecraft.item.ItemStack
import org.lwjgl.opengl.GL11

class RollingShaftMachineDescriptor (name: String, override val obj: Obj3D) :
    SimpleShaftDescriptor(name, RollingShaftMachineElement::class, RollingShaftMachineRender::class, EntityMetaTag.Basic) {

    override val static = arrayOf(obj.getPart("main"))
    override val rotating = arrayOf(obj.getPart("rot1"))
    private val reverseRotating = arrayOf(obj.getPart("rot2"))

    override val sound = "eln:plate_machine"



    override fun draw(angle: Double) {
        super.draw(angle)
        preserveMatrix {
            val bb = reverseRotating[0].boundingBox()
            val centre = bb.centre()
            val ox = centre.x
            val oy = centre.y
            val oz = centre.z
            GL11.glTranslated(ox, oy, oz)
            GL11.glRotatef(((-angle * 360) / 2.0 / Math.PI).toFloat(), 0f, 0f, 1f)
            GL11.glTranslated(-ox, -oy, -oz)
            for (part in reverseRotating) {
                part.draw()
            }
        }
    }
}

class RollingShaftMachineElement(node: TransparentNode, desc: TransparentNodeDescriptor) :
    SimpleShaftElement(node, desc) {
    val desc = desc as RollingShaftMachineDescriptor
    val inv = RollingShaftMachineInventory(2, 64, this)
    private val inventoryStore = inv
    override fun getInventory() = inventoryStore

    override fun onBlockActivated(player: EntityPlayer, side: Direction, vx: Float, vy: Float, vz: Float): Boolean {
        return false
    }

    override fun getWaila(): Map<String, String> {
        val info = mutableMapOf<String, String>()
        info[tr("Energy")] = Utils.plotEnergy("", shaft.energy)
        info[tr("Speed")] = Utils.plotRads("", shaft.rads)
        info[tr("Process State")] = Utils.plotPercent("", operationalProcess.processState())
        info[tr("Can Process")] = if (operationalProcess.smeltCan()) "Yes" else "No"
        return info
    }

    override fun hasGui() = true

    override fun newContainer(side: Direction, player: EntityPlayer): Container {
        return RollingShaftMachineContainer(player, inv)
    }

    /** Rolls with whatever the shaft holds, up to MAXIMUM_POWER, and slows it down by as much. */
    private val operationalProcess = object : ElectricalStackMachineProcess(
        inv, 0, 1, 1, null, 0.0, Descriptors.plateMachineRecipes
    ) {
        override fun getPower(): Double = min(MAXIMUM_POWER, shaft.energy)

        override fun process(time: Double) {
            super.process(time)
            if (smeltCan()) shaft.energy -= power * time
        }
    }

    init {
        slowProcessList.add(operationalProcess)
    }
}

private const val MAXIMUM_POWER = 4000.0

class RollingShaftMachineRender(entity: TransparentNodeEntity, desc: TransparentNodeDescriptor): ShaftRender(entity, desc) {
    val desc = desc as RollingShaftMachineDescriptor
    val inv = RollingShaftMachineInventory(2, 64, this)
    private val inventoryStore = inv
    override fun getInventory() = inventoryStore

    override fun newGuiDraw(side: Direction, player: EntityPlayer): GuiScreen {
        return RollingShaftMachineGui(player, inv, this)
    }
}

const val cellOffset = 20

class RollingShaftMachineContainer(player: EntityPlayer, inv: IInventory) : BasicContainer(
    player, inv, arrayOf(
        SlotWithSkinAndComment(inv, 0, 8 + cellOffset, 12, SlotSkin.medium, arrayOf("Input Slot")),
        SlotWithSkinAndComment(inv, 1, 8 + cellOffset, 12 + cellOffset * 2, SlotSkin.big, arrayOf("Output Slot"))
    )
)

class RollingShaftMachineGui(player: EntityPlayer, inv: IInventory, val render: RollingShaftMachineRender) : GuiContainerEln(RollingShaftMachineContainer(player, inv)) {
    override fun newHelper() = HelperStdContainer(this)
}

class RollingShaftMachineInventory : TransparentNodeElementInventory {
    constructor(size: Int, stackLimit: Int, element: RollingShaftMachineElement) : super(size, stackLimit, element)

    constructor(size: Int, stackLimit: Int, render: TransparentNodeElementRender) : super(size, stackLimit, render)

    override fun getSlotsForFace(side: EnumFacing): IntArray = intArrayOf(if (side == EnumFacing.UP) 0 else 1)

    override fun canInsertItem(slot: Int, stack: ItemStack, side: EnumFacing) = side == EnumFacing.UP

    override fun canExtractItem(slot: Int, stack: ItemStack, side: EnumFacing) = side != EnumFacing.UP
}
