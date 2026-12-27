package mods.eln.mechanical

import mods.eln.i18n.I18N.tr
import mods.eln.Eln
import mods.eln.cable.CableRender
import mods.eln.cable.CableRenderDescriptor
import mods.eln.cable.CableRenderType
import mods.eln.misc.*
import mods.eln.node.NodeManager
import mods.eln.node.transparent.*
import mods.eln.sim.IProcess
import mods.eln.sim.process.destruct.WorldExplosion
import mods.eln.sound.LoopedSound
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.text.TextComponentString
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
import java.io.DataInputStream
import java.io.DataOutputStream
import kotlin.reflect.KClass

abstract class SimpleShaftDescriptor(name: String, elm: KClass<out TransparentNodeElement>, render: KClass<out TransparentNodeElementRender>, tag: EntityMetaTag) :
    TransparentNodeDescriptor(name, elm.java, render.java, tag) {

    data class ShaftGhostPort(val offset: Coordinate, val localFacing: Direction, val localOwnerSide: Direction) {
        fun position(origin: Coordinate, front: Direction) = Coordinate(offset).apply { applyTransformation(front, origin) }
    }

    internal val shaftGhostPorts = mutableListOf<ShaftGhostPort>()

    abstract val obj: Obj3D
    abstract val static: Array<out Obj3D.Obj3DPart>
    abstract val rotating: Array<out Obj3D.Obj3DPart>
    // If you set this you should also set volumeSetting in render.
    // (Otherwise it'll stick to 100% volume.)
    internal open val sound: String? = null
    open var modelScale = 1f
    open var modelTranslationX = 0f
    open var modelTranslationY = 0f
    open var modelTranslationZ = 0f
    open var shaftMass = 5.0
    open var disableCameraOptimization = false

    init {
        voltageLevelColor = VoltageLevelColor.Neutral
    }

    open fun preDraw() {}

    open fun draw(angle: Double) {
        preDraw()
        for (part in static) {
            part.draw()
        }
        if(rotating.isNotEmpty()) {
            preserveMatrix {
                assert(rotating.isNotEmpty())
                val bb = rotating[0].boundingBox()
                val centre = bb.centre()
                val ox = centre.x
                val oy = centre.y
                val oz = centre.z
                GL11.glTranslated(ox, oy, oz)
                GL11.glRotatef(((angle * 360) / 2.0 / Math.PI).toFloat(), 0f, 0f, 1f)
                GL11.glTranslated(-ox, -oy, -oz)
                for (part in rotating) {
                    part.draw()
                }
            }
        }
    }



    fun addShaftGhostPort(offset: Coordinate, facing: Direction, ownerSide: Direction) {
        shaftGhostPorts.add(ShaftGhostPort(offset, facing, ownerSide))
    }

    override fun checkCanPlace(coord: Coordinate, front: Direction): String? = super.checkCanPlace(coord, front)
        ?: if (shaftGhostPorts.all { Eln.ghostManager.canCreateGhostAt(coord.world(), it.position(coord, front).pos) }) null
        else tr("Not enough space for this block")
}

open class ShaftRender(entity: TransparentNodeEntity, desc: TransparentNodeDescriptor) : TransparentNodeElementRender(entity, desc) {
    private val desc = desc as SimpleShaftDescriptor
    var rads = 0.0
    var logRads = 0.0
    var angle = 0.0
    // Cable drawing:
    val eConn = LRDUMask()
    val mask = LRDUMask()
    var connectionType: CableRenderType? = null

    open val cableRender: CableRenderDescriptor? = null
    var cableRefresh = true
    // Sound:
    private var soundLooper: ShaftSoundLooper? = null
    val volumeSetting = SlewLimiter(0.5f)

    private open inner class ShaftSoundLooper(sound: String, coord: Coordinate) : LoopedSound(sound, coord) {
        override fun getPitch(): Float {
            if (this.sample == "eln:FuelGenerator") {
                return (rads / 250.0).toFloat()
            }
            if (this.sample == "eln:generator") {
                return Math.max(0.05, rads / absoluteMaximumShaftSpeed).toFloat() * 2.0f
            }
            if (this.sample == "eln:plate_machine") {
                return Math.max(0.2, (rads / absoluteMaximumShaftSpeed) * 2).toFloat()
            }
            return Math.max(0.05, rads / absoluteMaximumShaftSpeed).toFloat()
        }
        override fun getVolume(): Float {
            if (this.sample == "eln:FuelGenerator") {
                if (volumeSetting.position < 0.001) {
                    return 0.0f
                }
                return 1.0f
            }
            if (this.sample == "eln:plate_machine") {
                val maxVolume = 0.5f
                return volumeSetting.position * if (rads > maxVolume) maxVolume else rads.toFloat()
            }
            return volumeSetting.position
        }
    }

    open fun initSound(desc: SimpleShaftDescriptor) {
        volumeSetting.target = 1f
        volumeSetting.position = 0f
        val sound = desc.sound
        if (sound != null) {
            soundLooper = ShaftSoundLooper(sound, coordinate())
            addLoopedSound(soundLooper)
        } else {
            soundLooper = null
        }
    }

    init {
        initSound(this.desc)
        mask.set(LRDU.Down, true)
    }

    /**
     * By default, call the descriptor's draw function and nothing else.
     */
    override fun draw() {
        draw {}
    }

    /**
     * But, optionally, do some more drawing in the block context.
     */
    fun draw(extra: () -> Unit) {
        preserveMatrix {
            front!!.glRotateXnRef()
            GL11.glColor4f(1f, 1f, 1f, 1f)
            val scale = desc.modelScale
            val rescaleNormals = scale != 1f
            if (rescaleNormals) {
                GL11.glEnable(GL12.GL_RESCALE_NORMAL)
            }
            if (scale != 1f) {
                GL11.glTranslatef(0f, (scale - 1f) / 2f, 0f)
            }
            val offsetX = desc.modelTranslationX
            val offsetY = desc.modelTranslationY
            val offsetZ = desc.modelTranslationZ
            if (offsetX != 0f || offsetY != 0f || offsetZ != 0f) {
                GL11.glTranslatef(offsetX, offsetY, offsetZ)
            }
            if (scale != 1f) {
                GL11.glScalef(scale, scale, scale)
            }
            if (front == Direction.XP || front == Direction.ZP)
                desc.draw(angle)
            else
                desc.draw(-angle)

            extra()
            GL11.glColor4f(1f, 1f, 1f, 1f)
            if (rescaleNormals) {
                GL11.glDisable(GL12.GL_RESCALE_NORMAL)
            }
        }

        if (cableRender != null) {
            val render = cableRender ?: return
            preserveMatrix {
                if (cableRefresh) {
                    cableRefresh = false
                    connectionType = CableRender.connectionType(tileEntity, eConn, front!!.down())
                }

                glCableTransforme(front!!.down())
                render.bindCableTexture()

                for (lrdu in LRDU.values()) {
                    Utils.setGlColorFromDye(connectionType!!.otherdry[lrdu.toInt()])
                    if (!eConn.get(lrdu)) continue
                    if (lrdu != front!!.down().getLRDUGoingTo(front!!) && lrdu.inverse() != front!!.down().getLRDUGoingTo(front!!)) continue
                    mask.set(1.shl(lrdu.ordinal))
                    CableRender.drawCable(render, mask, connectionType!!)
                }
            }
        }
    }

    override fun cameraDrawOptimisation(): Boolean {
        return !desc.disableCameraOptimization
    }

    override fun refresh(deltaT: Float) {
        super.refresh(deltaT)
        angle += logRads * deltaT
        volumeSetting.step(deltaT)
    }

    override fun networkUnserialize(stream: DataInputStream) {
        super.networkUnserialize(stream)
        rads = stream.readFloat().toDouble()
        logRads = Math.log(rads + 1) / Math.log(1.2)
        eConn.deserialize(stream)
        cableRefresh = true
    }
}

abstract class SimpleShaftElement(node: TransparentNode, transparentNodeDescriptor: TransparentNodeDescriptor) :
    TransparentNodeElement(node, transparentNodeDescriptor), ShaftElement {
    override val shaftMass: Double
        get() = (transparentNodeDescriptor as? SimpleShaftDescriptor)?.shaftMass ?: 5.0
    open var shaft: ShaftNetwork = ShaftNetwork()
    override fun getShaft(dir: Direction): ShaftNetwork? = shaft
    override fun setShaft(dir: Direction, net: ShaftNetwork?) {
        if(net != null) shaft = net
    }
    var destructing = false
    override fun isShaftElementDestructing() = destructing
    private val shaftGhostNodes = mutableListOf<GhostShaftNode>()

    override val shaftConnectivity: Array<Direction>
        get() = arrayOf(front.left(), front.right())

    override fun linkedShaftParts(fromSide: Direction): Iterable<ShaftPart> {
        return shaftGhostNodes
            .filter { NodeManager.instance.getNodeFromCoordinate(it.coordinate()) === it }
            .filter { isInternallyConnected(fromSide, it.ownerConnectionSide) }
            .map { ShaftPart(it, it.ghostConnectionSide) }
    }

    override fun initialize() {
        // Before the processes start to run, or a new part would bear any speed.
        slowProcessList.add(createShaftWatchdog(this).set(WorldExplosion(coordinate()).machineExplosion()))
        reconnect()
        val rads = shaft.rads  // Carry over loaded rads, if any
        shaft = ShaftNetwork(this, shaftConnectivity.iterator())
        shaft.rads = rads
        shaftConnectivity.forEach {
            // These calls can still change the speed via mergeShaft
            shaft.connectShaft(this, it)
        }

        val desc = transparentNodeDescriptor as? SimpleShaftDescriptor
        desc?.shaftGhostPorts?.forEach { port ->
            spawnGhostShaft(Coordinate(port.offset), port.localFacing, Direction.rotateLocalDirection(front, port.localOwnerSide))
        }
    }

    override fun onBreakElement() {
        super.onBreakElement()
        destructing = true
        clearGhostShafts()
        shaft.disconnectShaft(this)
    }

    override fun networkSerialize(stream: DataOutputStream) {
        super.networkSerialize(stream)
        stream.writeFloat(shaft.rads.toFloat())
        // For cables.
        node!!.lrduCubeMask.getTranslate(front.down()).serialize(stream)
    }

    override fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound? {
        super.writeToNBT(nbt)
        shaft.writeToNBT(nbt, "shaft")
        return nbt
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        shaft.readFromNBT(nbt, "shaft")
    }

    /** What this part does at the moment, or what it waits for. */
    protected open fun status(): String? = null

    /** An empty hand feels how fast the shaft turns. */
    override fun onBlockActivated(player: EntityPlayer, side: Direction, vx: Float, vy: Float, vz: Float): Boolean {
        if (hasGui() || !player.heldItemMainhand.isEmpty) return false
        val speed = tr("%s of at most %s", Utils.plotRads("", shaft.rads).trim(), Utils.plotRads("", absoluteMaximumShaftSpeed).trim())
        player.sendStatusMessage(TextComponentString(status()?.let { "$speed, $it" } ?: speed), true)
        return true
    }

    override fun multiMeterString(side: Direction): String {
        return Utils.plotER(shaft.energy, shaft.rads)
    }

    /**
     * Creates a ghost shaft node based on a coordinate offset (before rotation is applied),
     * a local facing (relative to the unrotated block), and the owner's shaft side that it mirrors.
     *
     * The descriptor must already have plotted a ghost block at the computed world coordinate.
     */
    protected fun spawnGhostShaft(offset: Coordinate, localFacing: Direction, ownerSide: Direction): GhostShaftNode {
        val ghost = GhostShaftNode(node!!.coordinate, front, offset, this, ownerSide, localFacing, descriptor.ghostGroupUuid)
        ghost.placeGhost()
        ghost.attachToOwnerNetwork()
        shaftGhostNodes.add(ghost)
        return ghost
    }

    private fun clearGhostShafts() {
        shaftGhostNodes.forEach {
            if (NodeManager.instance.getNodeFromCoordinate(it.coordinate()) === it) {
                it.onBreakBlock()
            }
        }
        shaftGhostNodes.clear()
    }

}
