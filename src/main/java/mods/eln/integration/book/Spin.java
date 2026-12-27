package mods.eln.integration.book;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import mods.eln.Eln;
import mods.eln.fluid.FuelRegistry;
import mods.eln.generic.GenericItemBlockUsingDamage;
import mods.eln.mechanical.GeneratorDescriptor;
import mods.eln.mechanical.ShaftEngine;
import mods.eln.mechanical.ShaftNetworkKt;
import net.minecraft.item.ItemStack;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** A line of shafts from the guide book, with the formulas of the machines. */
public final class Spin {
    /** What shafts.json says about a line. */
    public static final class Plan {
        /** From left to right. The first is a generator, the last an engine. */
        public String[] parts;
        /** The sum of what the parts weigh. */
        public double mass;
        public String fluid;
        /** Most of it that the pipe brings in a second, mB. */
        public double supply = Double.MAX_VALUE;
        /** The volts of a line that can turn the generator, or 0 if there is none. */
        public double starter;
        /** The ohms of a load on the generator, or 0 if there is none. */
        public double load;
        /** The signal from the trimmer of a PID regulator with a Kp of 5, or 0 for no regulator. */
        public double governor;
        public String hint = "";
    }

    public static final Map<String, Plan> PLANS = Collections.unmodifiableMap(new Gson().fromJson(
        new InputStreamReader(Spin.class.getResourceAsStream("/assets/" + Eln.MODID + "/shafts.json"), StandardCharsets.UTF_8),
        new TypeToken<LinkedHashMap<String, Plan>>() {
        }.getType()));

    private static final double KP = 5, SIGNAL = 5, TICK = 0.05;
    /** How long it bears too much speed, in seconds times rad/s. */
    private static final double BEARS = 2;

    public final Plan plan;
    final ItemStack[] stacks;
    final ShaftEngine engine;
    private final GeneratorDescriptor generator;
    private final double heat;
    public double rads;
    /** What burns, mB in a second, and what the generator turns into motion or takes out of it, in watts. */
    double burns, drives, takes;
    boolean starter, fuel, load, broken;
    private double strain;

    public Spin(Plan plan) {
        this.plan = plan;
        stacks = new ItemStack[plan.parts.length];
        for (int i = 0; i < stacks.length; i++) {
            stacks[i] = Circuit.stack(plan.parts[i], 1);
        }
        engine = (ShaftEngine) descriptor(stacks[stacks.length - 1]);
        generator = (GeneratorDescriptor) descriptor(stacks[0]);
        heat = FuelRegistry.INSTANCE.heatEnergyPerMilliBucket(plan.fluid);
    }

    private static Object descriptor(ItemStack stack) {
        return ((GenericItemBlockUsingDamage<?>) stack.getItem()).getDescriptor(stack);
    }

    /** For tests: as if somebody had switched it on at this speed, with a load or else with the starter. */
    public void start(double rads, boolean load) {
        this.rads = rads;
        this.load = load;
        starter = plan.starter > 0 && !load;
        fuel = true;
    }

    /** The share of its fuel that a regulator lets through. */
    double throttle() {
        return plan.governor == 0 ? 1 : Math.min(Math.max(KP * (plan.governor / SIGNAL - rads / ShaftNetworkKt.getAbsoluteMaximumShaftSpeed()), 0), 1);
    }

    /** One twentieth of a second. */
    public void step() {
        if (broken) {
            return;
        }
        double efficiency = engine.efficiency(rads);
        burns += ((fuel && efficiency > 0 ? Math.min(engine.fluidConsumption(heat) * throttle(), plan.supply) : 0) - burns) / engine.getDelay() * TICK;
        double volts = generator.getRtoU().getValue(rads);
        drives = starter ? Math.min(generator.getMotorP(), Math.max(0, generator.getPowerOutPerDeltaU() * (plan.starter - volts))) : 0;
        takes = load && !starter ? volts * volts / plan.load : 0;
        double loss = ShaftNetworkKt.getDefaultDrag() * Math.max(rads, 10);
        double energy = plan.mass * rads * rads * 0.5 * ShaftNetworkKt.shaftEnergyFactor + burns * heat * efficiency * TICK
            - ((takes - drives * GeneratorDescriptor.MOTOR_EFFICIENCY) * TICK + loss) * generator.getGenerationEfficiency();
        rads = Math.sqrt(2 * Math.max(energy, 0) / (plan.mass * ShaftNetworkKt.shaftEnergyFactor));
        strain = Math.max(0, strain + (rads - ShaftNetworkKt.getAbsoluteMaximumShaftSpeed()) * TICK);
        broken = strain > BEARS;
    }
}
