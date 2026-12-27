package mods.eln.sim.mna.component;

import mods.eln.sim.mna.state.State;

/** Lets current through from a to b only. The circuit it is in solves itself again until every diode fits its voltages. */
public class Diode extends ResistorSwitch {

    /** Less than this does not open it, so rounding does not make it flicker. */
    private static final double THRESHOLD = 1e-6;

    public Diode(String name, State aPin, State bPin) {
        super(name, aPin, bPin);
    }

    /** Opens or closes for the voltage across it, and tells whether that was a change. */
    public boolean settle(double u) {
        boolean open = u > (getState() ? 0 : THRESHOLD);
        if (open == getState()) {
            return false;
        }
        setState(open);
        return true;
    }
}
