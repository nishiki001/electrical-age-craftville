package mods.eln.simplenode.energyconverter;

import mods.eln.misc.DescriptorBase;

/** What one size of converter takes, and the IC2 tier it feeds. */
public class EnergyConverterElnToOtherDescriptor extends DescriptorBase {

    final double voltage, power;
    final int tier;

    public EnergyConverterElnToOtherDescriptor(String key, double voltage, double power, int tier) {
        super(key);
        this.voltage = voltage;
        this.power = power;
        this.tier = tier;
    }

    /** The largest packet cables of this tier carry. */
    double maxPacket() {
        return 8 << 2 * tier;
    }
}
