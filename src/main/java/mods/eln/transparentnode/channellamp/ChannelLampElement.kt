package mods.eln.transparentnode.channellamp

import mods.eln.i18n.I18N.tr
import mods.eln.init.Cable
import mods.eln.misc.Direction
import mods.eln.misc.Obj3D
import mods.eln.misc.Utils
import mods.eln.node.transparent.TransparentNode
import mods.eln.node.transparent.TransparentNodeDescriptor
import mods.eln.node.transparent.TransparentNodeElement
import mods.eln.node.transparent.TransparentNodeElementRender
import mods.eln.node.transparent.TransparentNodeEntity
import mods.eln.sim.IProcess
import mods.eln.sixnode.lampsupply.LampSupplyElement
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import java.io.DataInputStream
import java.io.DataOutputStream
import kotlin.math.abs

/** A lamp without cables or bulbs: the nearest 200V lamp supply that sends on its channel lights it. */
abstract class ChannelLampDescriptor(name: String, val obj: Obj3D, val channel: String, render: Class<out ChannelLampRender>) :
    TransparentNodeDescriptor(name, ChannelLampElement::class.java, render) {

    abstract fun draw(front: Direction, time: Float, powered: Boolean)

    override fun addInformation(stack: ItemStack?, player: EntityPlayer?, list: MutableList<String>, advanced: Boolean) {
        super.addInformation(stack, player, list, advanced)
        list.add(tr("Needs no cable: a 200V lamp supply"))
        list.add(tr("nearby lights it on the channel \"%s\".", channel))
    }
}

class ChannelLampElement(node: TransparentNode, descriptor: TransparentNodeDescriptor) : TransparentNodeElement(node, descriptor) {
    private val channel = (descriptor as ChannelLampDescriptor).channel
    private var supply: LampSupplyElement.PowerSupplyChannelHandle? = null
    private var untilSearch = 0
    private var voltage = 0.0

    init {
        slowProcessList.add(IProcess { light() })
    }

    override fun initialize() = connect()

    private fun light() {
        if (--untilSearch < 0) {
            untilSearch = SEARCH_TICKS
            val here = coordinate()
            supply = LampSupplyElement.channelMap[channel]
                ?.filter { it.element.sixNode.coordinate.trueDistanceTo(here) <= it.element.range }
                ?.minByOrNull { it.element.sixNode.coordinate.trueDistanceTo(here) }
        }
        val on = supply?.takeIf { it.element.getChannelState(it.id) }
        on?.element?.addToRp(RESISTANCE)
        voltage = abs(on?.element?.powerLoad?.u ?: 0.0)
        val light = (MAX_LIGHT * (voltage - MINIMUM) / (Cable.MVU - MINIMUM)).toInt().coerceIn(0, MAX_LIGHT)
        if (light != node.lightValue) {
            node.lightValue = light
            needPublish()
        }
    }

    override fun networkSerialize(stream: DataOutputStream) {
        super.networkSerialize(stream)
        stream.writeBoolean(node.lightValue > 0)
    }

    override fun multiMeterString(side: Direction): String = Utils.plotVolt("U:", voltage)

    override fun getWaila(): Map<String, String> = mapOf(
        tr("Channel") to channel,
        tr("Voltage") to Utils.plotVolt("", voltage)
    )

    private companion object {
        const val SEARCH_TICKS = 40
        const val RESISTANCE = 1000.0
        const val MINIMUM = 100.0
        const val MAX_LIGHT = 15
    }
}

open class ChannelLampRender(entity: TransparentNodeEntity, descriptor: TransparentNodeDescriptor) :
    TransparentNodeElementRender(entity, descriptor) {
    private val descriptor = descriptor as ChannelLampDescriptor
    private var powered = false
    private var time = 0f

    override fun networkUnserialize(stream: DataInputStream) {
        super.networkUnserialize(stream)
        powered = stream.readBoolean()
    }

    override fun refresh(deltaT: Float) {
        time = (time + deltaT) % 2f
    }

    override fun draw() = descriptor.draw(front, time, powered)

    override fun cameraDrawOptimisation() = false
}
