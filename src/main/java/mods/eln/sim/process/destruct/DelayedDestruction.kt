package mods.eln.sim.process.destruct

import mods.eln.Eln
import mods.eln.sim.IProcess

/** Blows something up in the next slow tick, instead of in the middle of changing the world around it. */
class DelayedDestruction(private val dest: IDestructable) : IProcess {
    init {
        Eln.simulator.addSlowProcess(this)
    }

    override fun process(time: Double) {
        Eln.simulator.removeSlowProcess(this)
        dest.destructImpl()
    }
}
