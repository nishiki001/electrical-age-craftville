package mods.eln.sim;

import mods.eln.sim.mna.component.Diode;

/** For a diode between two circuits, which neither of them settles. */
public class DiodeProcess implements IProcess {

    private final Diode diode;

    public DiodeProcess(Diode diode) {
        this.diode = diode;
    }

    @Override
    public void process(double time) {
        diode.settle(diode.getU());
    }
}
