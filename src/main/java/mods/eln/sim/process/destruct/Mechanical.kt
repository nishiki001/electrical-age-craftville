package mods.eln.sim.process.destruct

import mods.eln.mechanical.ShaftElement
import mods.eln.misc.Utils

class ShaftSpeedWatchdog(shaftElement: ShaftElement, max: Double) : ValueWatchdog() {
    val shaftElement = shaftElement

    init {
        this.max = max
    }

    override fun getValue(): Double = shaftElement.shaftConnectivity.maxOf { shaftElement.getShaft(it)?.rads ?: 0.0 }

    override fun plot(value: Double): String = Utils.plotRads("", value)
}
