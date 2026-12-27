package mods.eln.integration.book;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import mods.eln.Eln;
import mods.eln.generic.GenericItemBlockUsingDamage;
import mods.eln.generic.GenericItemUsingDamage;
import mods.eln.init.Cable;
import mods.eln.item.LampDescriptor;
import mods.eln.sim.mna.RootSystem;
import mods.eln.sim.mna.component.Bipole;
import mods.eln.sim.mna.component.Capacitor;
import mods.eln.sim.mna.component.Component;
import mods.eln.sim.mna.component.Diode;
import mods.eln.sim.mna.component.Inductor;
import mods.eln.sim.mna.component.PowerSource;
import mods.eln.sim.mna.component.Resistor;
import mods.eln.sim.mna.component.VoltageSource;
import mods.eln.sim.mna.state.VoltageState;
import mods.eln.sixnode.electricalcable.ElectricalCableDescriptor;
import mods.eln.sixnode.logicgate.LogicFunction;
import mods.eln.sixnode.logicgate.LogicGateDescriptor;
import mods.eln.sixnode.powercapacitorsix.PowerCapacitorSixDescriptor;
import mods.eln.sixnode.powerinductorsix.PowerInductorSixDescriptor;
import mods.eln.sixnode.resistor.ResistorDescriptor;
import mods.eln.transparentnode.FuelGeneratorDescriptor;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nullable;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An example circuit of the guide book, laid out as it lies on the floor and solved like a circuit in the world.
 * It lives in nobody's world. The tests build each of them for real and compare.
 */
public final class Circuit {
    /** Seconds in one step: a tick, as in the world. */
    public static final double STEP = 0.05;
    /** Steps that a graph remembers. */
    public static final int MEMORY = 108;

    /** What circuits.json says about a circuit. North is up on the page. */
    public static final class Plan {
        /** One letter for each block: a letter from the parts, = for a power cable, - for a signal cable, a dot for nothing. */
        public String[] map;
        public String cable = "Low Voltage Cable";
        public Map<String, Part> parts;
        public Trace[] graph;
        /** The voltage at the upper edge of the graph. */
        public double top;
        public String hint = "";
    }

    public static final class Part {
        public String part;
        /** Where current leaves it, or its signal. */
        public EnumFacing to = EnumFacing.EAST;
        /** The side for the signal of a relay. */
        public EnumFacing gate;
        /** What lies in its slots, in their order. */
        public Map<String, Integer> holds = Collections.emptyMap();
        /** What a source gives, or what a probe calls full. */
        public double volts;
        public boolean closed;
        /** A name for the text of the page to speak of it. */
        public String label;
    }

    public static final class Trace {
        public int[] at;
        public String name;
        public String color;
    }

    public static final Map<String, Plan> PLANS = Collections.unmodifiableMap(new Gson().fromJson(
        new InputStreamReader(Circuit.class.getResourceAsStream("/assets/" + Eln.MODID + "/circuits.json"), StandardCharsets.UTF_8),
        new TypeToken<LinkedHashMap<String, Plan>>() {
        }.getType()));

    /** A connection of a block. Signals and power do not join, as in the world. */
    private static final int POWER = 1, SIGNAL = 2;

    /** One block of the circuit. */
    public final class Tile {
        public final int x, y;
        public final Part part;
        public final ItemStack stack;
        final VoltageState[] sides = new VoltageState[4];
        private final int[] kinds = new int[4];
        private double resistance = cable.electricalRs;
        /** How many wires meet here. */
        int joints;
        /** What the current flows through, if it is one thing. */
        @Nullable
        Bipole body;
        /** Runs after each step. */
        private Runnable process = () -> {
        };

        private Tile(int x, int y, Part part) {
            this.x = x;
            this.y = y;
            this.part = part;
            this.stack = stack(part.part, 1);
            build();
        }

        public boolean isCable() {
            return part == power || part == signal;
        }

        private VoltageState join(int kind, EnumFacing... to) {
            VoltageState state = new VoltageState();
            solver.addState(state);
            add(new Resistor(state, null).pullDown());
            for (EnumFacing side : to) {
                sides[side.getHorizontalIndex()] = state;
                kinds[side.getHorizontalIndex()] = kind;
            }
            return state;
        }

        private <T extends Component> T add(T component) {
            solver.addComponent(component);
            return component;
        }

        private IInventory slots() {
            InventoryBasic slots = new InventoryBasic("", false, 2);
            int slot = 0;
            for (Map.Entry<String, Integer> held : part.holds.entrySet()) {
                slots.setInventorySlotContents(slot++, stack(held.getKey(), held.getValue()));
            }
            return slots;
        }

        private void build() {
            EnumFacing to = part.to, from = to.getOpposite();
            switch (part.part) {
                case "Electrical Source":
                    body = add(new VoltageSource("", join(POWER, EnumFacing.HORIZONTALS), null).setU(part.volts));
                    return;
                case "50V Fuel Generator":
                    FuelGeneratorDescriptor generator = (FuelGeneratorDescriptor) ((GenericItemBlockUsingDamage<?>) stack.getItem()).getDescriptor(stack);
                    PowerSource engine = new PowerSource("", join(POWER, to, from));
                    engine.setUmax(generator.getMaxVoltage());
                    engine.setImax(generator.getNominalPower() * 5 / generator.getMaxVoltage());
                    engine.setP(generator.getNominalPower());
                    body = add(engine);
                    process = () -> {
                        weak = getU() < generator.getMaxVoltage() * FuelGeneratorDescriptor.GeneratorBailOutVoltageRatio ? weak + 1 : 0;
                        if (weak * STEP >= FuelGeneratorDescriptor.GracePeriod) {
                            engine.setP(0);
                        }
                    };
                    restart = () -> {
                        weak = 0;
                        engine.setP(generator.getNominalPower());
                    };
                    return;
                case "Alternating":
                    VoltageSource swing = add(new VoltageSource("", join(POWER, to), join(POWER, from)).setU(part.volts));
                    body = swing;
                    process = () -> swing.setU(steps / SWING % 2 == 0 ? part.volts : -part.volts);
                    return;
                case "Ground Cable":
                    body = add(new VoltageSource("", join(POWER, EnumFacing.HORIZONTALS), null));
                    return;
                case "Signal Cable":
                    join(SIGNAL, EnumFacing.HORIZONTALS);
                    return;
                case "Signal Trimmer":
                    body = add(new VoltageSource("", join(SIGNAL, to), null).setU(part.volts));
                    return;
                case "Voltage Probe":
                    VoltageState seen = join(POWER | SIGNAL, from);
                    VoltageSource told = add(new VoltageSource("", join(SIGNAL, to), null));
                    process = () -> told.setU(Math.min(Math.max(seen.getU() / part.volts, 0), 1) * Cable.SVU);
                    return;
                case "Data Logger":
                    join(SIGNAL, from);
                    return;
                case "Simple Lamp Socket":
                    body = add(new Resistor(join(POWER, EnumFacing.HORIZONTALS), null)
                        .setR(((LampDescriptor) GenericItemUsingDamage.class.cast(slots().getStackInSlot(0).getItem()).getDescriptor(slots().getStackInSlot(0))).getR()));
                    return;
                default:
            }
            Object descriptor = ((GenericItemBlockUsingDamage<?>) stack.getItem()).getDescriptor(stack);
            if (descriptor instanceof ElectricalCableDescriptor) {
                join(POWER, EnumFacing.HORIZONTALS);
            } else if (descriptor instanceof LogicGateDescriptor) {
                VoltageState asked = join(SIGNAL, from);
                VoltageSource answer = add(new VoltageSource("", join(SIGNAL, to), null));
                LogicFunction function = ((LogicGateDescriptor) descriptor).newFunction();
                process = () -> answer.setU(function.process(new Double[]{asked.getU() / Cable.SVU, null, null}) ? Cable.SVU : 0);
            } else if (descriptor instanceof ResistorDescriptor) {
                body = add(new Resistor(join(POWER, from), join(POWER, to)).setR(((ResistorDescriptor) descriptor).getRsValue(slots())));
            } else if (descriptor instanceof PowerInductorSixDescriptor) {
                resistance = ((PowerInductorSixDescriptor) descriptor).getRsValue(slots());
                Inductor coil = new Inductor("", join(POWER, from), join(POWER, to));
                coil.setL(((PowerInductorSixDescriptor) descriptor).getlValue(slots()));
                body = add(coil);
            } else if (descriptor instanceof PowerCapacitorSixDescriptor) {
                Capacitor capacitor = new Capacitor(join(POWER, from), join(POWER, to));
                capacitor.setC(((PowerCapacitorSixDescriptor) descriptor).getCValue(slots()));
                body = add(capacitor);
            } else if (part.part.endsWith("Diode")) {
                Diode diode = new Diode("", join(POWER, from), join(POWER, to));
                diode.setR(DIODE);
                body = add(diode);
            } else if (part.part.endsWith("Switch") || part.part.endsWith("Relay")) {
                closed = part.closed;
                Resistor contact = add(new Resistor(join(POWER, from), join(POWER, to)));
                body = contact;
                set(contact);
                if (part.gate == null) {
                    process = () -> set(contact);
                } else {
                    VoltageState gate = join(SIGNAL, part.gate);
                    process = () -> {
                        boolean pulled = closed != part.closed;
                        if (gate.getU() > Cable.SVU * (pulled ? 0.3 : 0.7) != pulled) {
                            closed = !closed;
                            set(contact);
                        }
                    };
                }
            } else {
                throw new IllegalArgumentException(part.part);
            }
        }

        /** Steps that a generator has been pulled down. */
        private int weak;
        @Nullable
        Runnable restart;

        /** Whether a switch or a relay lets current through. */
        boolean closed;

        private void set(Resistor contact) {
            if (closed) {
                contact.setR(cable.electricalRs);
            } else {
                contact.ultraImpedance();
            }
        }

        /** The voltage at this side. */
        public double getU(EnumFacing side) {
            VoltageState state = sides[side.getHorizontalIndex()];
            return state == null ? 0 : state.getU();
        }

        /** The voltage at one of its connections, for a block that has the same everywhere. */
        public double getU() {
            for (VoltageState state : sides) {
                if (state != null) {
                    return state.getU();
                }
            }
            return 0;
        }

        /** The current through a cable is half of what goes in and out. A capacitor does not know its own. */
        public double getCurrent() {
            if (body != null && !(body instanceof Capacitor)) {
                return body.getCurrent();
            }
            double sum = 0;
            for (Wire wire : wires) {
                if (wire.from == this || wire.to == this) {
                    sum += Math.abs(wire.link.getCurrent());
                }
            }
            return sum / 2;
        }
    }

    /** The place where two blocks touch. Current that flows from the first to the second counts as positive. */
    static final class Wire {
        final Tile from, to;
        final EnumFacing side;
        final Resistor link;
        final boolean signal;
        /** How far its dots have come. */
        double way;

        private Wire(Tile from, Tile to, EnumFacing side) {
            this.from = from;
            this.to = to;
            this.side = side;
            int there = side.getOpposite().getHorizontalIndex();
            signal = (from.kinds[side.getHorizontalIndex()] & to.kinds[there]) == SIGNAL;
            link = new Resistor(from.sides[side.getHorizontalIndex()], to.sides[there]);
            link.setR(from.resistance + to.resistance);
        }
    }

    private static final double DIODE = 0.1;
    /** Steps between two turns of an alternating source. */
    public static final int SWING = 10;

    public final Plan plan;
    public final int width, height;
    public final List<Tile> tiles = new ArrayList<>();
    final List<Wire> wires = new ArrayList<>();
    /** What each graph remembers, the oldest first. */
    final double[][] memory;
    private final RootSystem solver = new RootSystem(STEP, 1);
    private final ElectricalCableDescriptor cable;
    private final Part power = new Part(), signal = new Part();
    private int steps;

    public Circuit(Plan plan) {
        this.plan = plan;
        height = plan.map.length;
        width = plan.map[0].length();
        memory = new double[plan.graph.length][MEMORY];
        power.part = plan.cable;
        signal.part = "Signal Cable";
        ItemStack wire = stack(plan.cable, 1);
        cable = (ElectricalCableDescriptor) ((GenericItemBlockUsingDamage<?>) wire.getItem()).getDescriptor(wire);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                char letter = plan.map[y].charAt(x);
                if (letter != '.') {
                    tiles.add(new Tile(x, y, letter == '=' ? power : letter == '-' ? signal : plan.parts.get(String.valueOf(letter))));
                }
            }
        }
        for (Tile tile : tiles) {
            for (EnumFacing side : new EnumFacing[]{EnumFacing.EAST, EnumFacing.SOUTH}) {
                Tile next = at(tile.x + side.getXOffset(), tile.y + side.getZOffset());
                if (next != null && (tile.kinds[side.getHorizontalIndex()] & next.kinds[side.getOpposite().getHorizontalIndex()]) != 0) {
                    Wire touch = new Wire(tile, next, side);
                    wires.add(touch);
                    tile.joints++;
                    next.joints++;
                    solver.addComponent(touch.link);
                }
            }
        }
    }

    @Nullable
    public Tile at(int x, int y) {
        for (Tile tile : tiles) {
            if (tile.x == x && tile.y == y) {
                return tile;
            }
        }
        return null;
    }

    public void step() {
        solver.step();
        steps++;
        for (Tile tile : tiles) {
            tile.process.run();
        }
        for (int i = 0; i < memory.length; i++) {
            System.arraycopy(memory[i], 1, memory[i], 0, MEMORY - 1);
            memory[i][MEMORY - 1] = read(i);
        }
    }

    /** The voltage that a graph shows now. */
    public double read(int graph) {
        int[] at = plan.graph[graph].at;
        return at(at[0], at[1]).getU();
    }

    /** What a click does: switches switch, a trimmer goes on by half a volt, and from 5 V back to 2.5, and a generator starts again. */
    public boolean click(Tile tile) {
        if (tile.part.part.endsWith("Switch")) {
            tile.closed = !tile.closed;
        } else if (tile.part.part.equals("Signal Trimmer")) {
            VoltageSource knob = (VoltageSource) tile.body;
            knob.setU(knob.getU() >= Cable.SVU ? 2.5 : knob.getU() + 0.5);
        } else if (tile.restart != null) {
            tile.restart.run();
        } else {
            return false;
        }
        return true;
    }

    /** An item by its English name, by its id, or by ore: and a name from the ore dictionary. */
    public static ItemStack stack(String name, int count) {
        if (name.startsWith("ore:")) {
            NonNullList<ItemStack> ores = OreDictionary.getOres(name.substring(4));
            ItemStack found = ores.isEmpty() ? new ItemStack(Items.COAL) : ores.get(0).copy();
            found.setCount(count);
            return found;
        }
        if (name.contains(":")) {
            return new ItemStack(Item.getByNameOrId(name), count);
        }
        for (GenericItemBlockUsingDamage<?> item : new GenericItemBlockUsingDamage<?>[]{Eln.getSixNodeItem(), Eln.getTransparentNodeItem()}) {
            for (int meta : item.orderList) {
                if (item.getDescriptor(meta).name.equals(name)) {
                    return new ItemStack(item, count, meta);
                }
            }
        }
        for (GenericItemUsingDamage<?> item : new GenericItemUsingDamage<?>[]{Eln.getSharedItem(), Eln.getSharedItemStackOne()}) {
            for (int meta : item.subItemList.keySet()) {
                if (item.subItemList.get(meta).name.equals(name)) {
                    return new ItemStack(item, count, meta);
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
