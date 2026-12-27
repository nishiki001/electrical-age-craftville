package mods.eln.sim.process.destruct;

public interface IDestructable {
    void destructImpl();

    /** Breaks it and tells the players near it why. */
    default void destructImpl(String reason) {
        destructImpl();
    }

    String describe();
}
