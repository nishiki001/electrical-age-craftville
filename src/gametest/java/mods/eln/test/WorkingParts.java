package mods.eln.test;

import mods.eln.Eln;
import mods.eln.generic.GenericItemUsingDamage;
import mods.eln.gridnode.GridElement;
import mods.eln.init.ModBlock;
import mods.eln.integration.book.Circuit;
import mods.eln.integration.book.Spin;
import mods.eln.mechanical.ShaftElement;
import mods.eln.misc.Coordinate;
import mods.eln.misc.Direction;
import mods.eln.misc.LRDU;
import mods.eln.node.NodeManager;
import mods.eln.node.six.SixNode;
import mods.eln.node.six.SixNodeElement;
import mods.eln.node.transparent.TransparentNodeElement;
import mods.eln.sim.ThermalLoad;
import mods.eln.sixnode.electricaldatalogger.ElectricalDataLoggerElement;
import mods.eln.sixnode.lampsocket.LampSocketElement;
import mods.eln.sixnode.resistor.ResistorDescriptor;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.apache.logging.log4j.LogManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import static mods.eln.test.ElnTests.element;
import static mods.eln.test.ElnTests.ground;
import static mods.eln.test.ElnTests.inventory;
import static mods.eln.test.ElnTests.put;
import static mods.eln.test.ElnTests.source;
import static mods.eln.test.ElnTests.world;

/** Small set-ups that show each machine at work, most of them next to one that must stand still. */
class WorkingParts {
    private static final int GAP = 24;

    private static class Check {
        final int tick;
        final String problem;
        final BooleanSupplier fine;

        Check(int tick, String problem, BooleanSupplier fine) {
            this.tick = tick;
            this.problem = problem;
            this.fine = fine;
        }
    }

    private final List<Runnable> everyTick = new ArrayList<>();
    private final List<Check> checks = new ArrayList<>();
    private final BlockPos corner;
    private int scenes, tick;

    WorkingParts(BlockPos corner) {
        this.corner = corner;
        shafts();
        clutch(5, true, true);
        clutch(0, true, false);
        clutch(5, false, false);
        rolling();
        arcFurnace(800, true);
        arcFurnace(0, false);
        floodlight();
        channelLamps();
        fuelGenerator();
        powerSocket();
        farmingLamp();
        exchanger(FluidRegistry.WATER, 400, "steam", true);
        exchanger(FluidRegistry.WATER, 20, "steam", false);
        exchanger(FluidRegistry.LAVA, 20, null, true);
        converter(5, 200);
        converter(2.5, 50);
        converter(0, 12.5);
        gridSwitch(5, true);
        gridSwitch(0, false);
        thermometer();
        largeMachine("Radial Motor", true, "fuel_light", true);
        largeMachine("Large Steam Turbine", false, "steam", true);
        largeMachine("Large Flywheel", false, "steam", false);
        crowded();
        starter(true);
        starter(false);
        loaded();
        governed(true);
        governed(false);
        print();
        wire("Low Voltage Switch");
        wire("25A Diode");
        switching(true, true, 80, 200);
        switching(true, false, 45, 51);
        switching(false, true, 15, 35);
        switching(false, false, -1, 1);
    }

    void tick(Consumer<String> problems) {
        tick++;
        everyTick.forEach(Runnable::run);
        for (Check check : checks) {
            if (check.tick == tick) {
                try {
                    if (!check.fine.getAsBoolean()) {
                        problems.accept(check.problem);
                    }
                } catch (RuntimeException e) {
                    problems.accept(check.problem + ": " + e + " " + e.getStackTrace()[0]);
                }
            }
        }
    }

    private void check(int after, String problem, BooleanSupplier fine) {
        checks.add(new Check(after, problem, fine));
    }

    /** A free floor for the next set-up. */
    private BlockPos floor() {
        BlockPos floor = corner.add(scenes % 8 * GAP, 0, scenes / 8 * GAP);
        scenes++;
        ground(floor, 10);
        return floor;
    }

    private static ItemStack item(String name, int count) {
        for (GenericItemUsingDamage<?> item : new GenericItemUsingDamage<?>[]{Eln.getSharedItem(), Eln.getSharedItemStackOne()}) {
            for (int meta : item.subItemList.keySet()) {
                if (item.subItemList.get(meta).name.equals(name)) {
                    return new ItemStack(item, count, meta);
                }
            }
        }
        throw new IllegalArgumentException(name);
    }

    private static ItemStack part(String name, int count) {
        ItemStack stack = ElnTests.part(name);
        stack.setCount(count);
        return stack;
    }

    private static mods.eln.mechanical.ShaftNetwork shaft(BlockPos floor) {
        ShaftElement part = (ShaftElement) element(floor.up());
        for (Direction side : Direction.values()) {
            if (part.getShaft(side) != null) {
                return part.getShaft(side);
            }
        }
        throw new IllegalStateException("no shaft");
    }

    private static SixNodeElement onFloor(BlockPos floor) {
        return ((SixNode) NodeManager.instance.getNodeFromCoordinate(new Coordinate(floor.up(), world()))).getElement(Direction.YN);
    }

    private static void fill(IInventory inventory, int slot, ItemStack stack) {
        inventory.setInventorySlotContents(slot, stack);
        inventory.markDirty();
    }

    private static void signal(BlockPos floor, double voltage) {
        source("Signal Source", floor, voltage);
    }

    /** A motor on 800 V turns a large generator, a crank only turns while somebody holds it, and a fixed shaft stops everything. */
    private void shafts() {
        BlockPos motor = floor(), idle = floor(), crank = floor(), brake = floor();
        for (BlockPos floor : new BlockPos[]{motor, idle}) {
            put(ElnTests.part("Shaft Motor"), floor);
            put(ElnTests.part("Flywheel"), floor.east());
            source(floor.north(), floor == motor ? 800 : 0);
        }
        check(190, "the shaft motor does not turn", () -> shaft(motor.east()).getRads() > 20);
        check(190, "the shaft motor turns without power", () -> shaft(idle.east()).getRads() < 0.1);

        put(ElnTests.part("Crank Shaft"), crank);
        put(ElnTests.part("Simple Shaft"), crank.east());
        everyTick.add(() -> {
            if (tick < 40) {
                element(crank.up()).onBlockActivated(FakePlayerFactory.getMinecraft(world()), Direction.YP, 0, 0, 0);
            }
        });
        check(40, "the crank does not turn", () -> shaft(crank.east()).getRads() > 1);

        put(ElnTests.part("Fixed Shaft"), brake);
        put(ElnTests.part("Simple Shaft"), brake.east());
        shaft(brake.east()).setRads(100);
        check(60, "the fixed shaft lets go", () -> shaft(brake.east()).getRads() < 0.1);
    }

    /** A fuel generator turns a generator, and that the gas turbine, until it burns by itself. */
    private void starter(boolean power) {
        BlockPos turbine = floor(), generator = turbine.east(2), engine = generator.north();
        put(ElnTests.part("Gas Turbine"), turbine);
        put(ElnTests.part("Simple Shaft"), turbine.east());
        put(ElnTests.part("200V Generator"), generator);
        put(ElnTests.part("200V Fuel Generator"), engine);
        element(turbine.up()).getFluidHandler().fill(new FluidStack(FluidRegistry.getFluid("fuel_light"), 4000), true);
        TransparentNodeElement starter = element(engine.up());
        starter.front = element(generator.up()).front;
        starter.reconnect();
        starter.getFluidHandler().fill(new FluidStack(FluidRegistry.getFluid("fuel_light"), 2000), true);
        if (power) {
            starter.onBlockActivated(FakePlayerFactory.getMinecraft(world()), Direction.YP, 0, 0, 0);
        }
        // The way up from a standstill takes longer than the test.
        shaft(turbine).setRads(100);
        if (power) {
            like("gas", turbine, 100, false);
        }
        check(190, "a starter " + (power ? "does not start" : "without power starts") + " the gas turbine", () -> shaft(turbine).getRads() > 200 == power);
    }

    /** A steam turbine with little steam, and a resistor on its generator. */
    private void loaded() {
        BlockPos turbine = floor(), generator = turbine.east(2), resistor = generator.north();
        put(ElnTests.part("Steam Turbine"), turbine);
        put(ElnTests.part("Simple Shaft"), turbine.east());
        put(ElnTests.part("200V Generator"), generator);
        put(ElnTests.part("Resistor"), resistor);
        put(ElnTests.part("Ground Cable"), resistor.north());
        BookCircuits.set(resistor, EnumFacing.EAST, nbt -> { });
        fill(onFloor(resistor).getInventory(), 0, Circuit.stack("ore:dustCoal", 38));
        everyTick.add(() -> element(turbine.up()).getFluidHandler().fill(new FluidStack(FluidRegistry.getFluid("steam"), (int) Spin.PLANS.get("steam").supply / 20), true));
        shaft(turbine).setRads(150);
        like("steam", turbine, 150, true);
        double ohms = ((ResistorDescriptor) onFloor(resistor).sixNodeElementDescriptor).getRsValue(onFloor(resistor).getInventory());
        check(1, "the load of the steam turbine in the book is not the one here", () -> Math.abs(ohms - Spin.PLANS.get("steam").load) < 0.1);
    }

    /** Compares a shaft with the page of the guide book that shows it. */
    private void like(String name, BlockPos part, double rads, boolean load) {
        Spin book = new Spin(Spin.PLANS.get(name));
        book.start(rads, load);
        everyTick.add(book::step);
        for (int at : new int[]{60, 120, 180}) {
            check(at, "the shaft " + name + " in the book is not like the real one", () -> {
                double real = shaft(part).getRads();
                LogManager.getLogger("ElnTests").info(String.format("book: %s, %.0f rad/s, in the world %.0f rad/s", name, book.rads, real));
                return Math.abs(book.rads - real) < 5 + real * 0.05;
            });
        }
    }

    /** The governor from the guide book: a tachometer, a PID regulator and a trimmer hold a radial motor without a load. */
    private void governed(boolean control) {
        BlockPos motor = floor();
        ground(motor.down(), 10);
        world().setBlockState(motor, Blocks.STONE.getDefaultState(), 2);
        put(ElnTests.part("Radial Motor"), motor);
        // Its body stands on one end of the shaft. The regulator looks at the motor, with its right away from the shaft.
        EnumFacing along = world().getBlockState(motor.up().east()).getBlock() == ModBlock.ghostBlock ? EnumFacing.WEST : EnumFacing.EAST;
        EnumFacing free = along.getOpposite().rotateY();
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 3; z++) {
                world().setBlockState(motor.offset(along, x).offset(free, z), Blocks.STONE.getDefaultState(), 2);
            }
        }
        put(ElnTests.part("Flywheel"), motor.offset(along));
        put(ElnTests.part("Simple Shaft"), motor.offset(along, 2));
        put(ElnTests.part("Tachometer"), motor.offset(along, 3));
        put(ElnTests.part("200V Generator"), motor.offset(along, 4));
        element(motor.up()).getFluidHandler().fill(new FluidStack(FluidRegistry.getFluid("fuel_light"), 4000), true);
        if (control) {
            BlockPos line = motor.offset(free);
            put(ElnTests.part("Signal Cable"), line);
            put(ElnTests.part("PID Regulator"), line.offset(along));
            put(ElnTests.part("Signal Trimmer"), line.offset(along, 2));
            for (int x = 1; x < 4; x++) {
                put(ElnTests.part("Signal Cable"), line.offset(free).offset(along, x));
            }
            put(ElnTests.part("Signal Cable"), line.offset(along, 3));
            BookCircuits.set(line.offset(along), along.getOpposite(), nbt -> nbt.setDouble("Kp", 5));
            BookCircuits.set(line.offset(along, 2), along.getOpposite(), nbt -> nbt.setDouble("outputGateProcessU", 4));
        }
        // Without the loop it runs away, and has to break.
        shaft(motor).setRads(control ? 170 : 245);
        if (control) {
            like("governed", motor, 170, false);
        }
        BooleanSupplier there = () -> NodeManager.instance.getNodeFromCoordinate(new Coordinate(motor.up(), world())) != null;
        check(190, control ? "the governor from the book does not hold the radial motor" : "a radial motor without a governor bears any speed",
            () -> control ? there.getAsBoolean() && shaft(motor).getRads() > 175 && shaft(motor).getRads() < 235 : !there.getAsBoolean());
    }

    private void clutch(double signal, boolean plate, boolean joins) {
        BlockPos floor = floor();
        put(ElnTests.part("Flywheel"), floor.west());
        put(ElnTests.part("Clutch"), floor);
        put(ElnTests.part("Flywheel"), floor.east());
        signal(floor.north(), signal);
        if (plate) {
            fill(inventory(floor.up()), 0, item("Iron Clutch Plate", 1));
        }
        check(2, "the clutch joins the shafts for good", () -> {
            shaft(floor.west()).setRads(100);
            return shaft(floor.west()) != shaft(floor.east());
        });
        String name = "the clutch with " + signal + " V " + (plate ? "and" : "without") + " a plate " + (joins ? "slips" : "grips");
        check(190, name, () -> shaft(floor.east()).getRads() > 20 == joins && shaft(floor.west()).getRads() > 20);
    }

    /** It takes its work out of the shaft. */
    private void rolling() {
        BlockPos floor = floor();
        put(ElnTests.part("Rolling Shaft Machine"), floor);
        put(ElnTests.part("Flywheel"), floor.east());
        put(ElnTests.part("Rolling Shaft Machine"), floor.south(5));
        shaft(floor).setRads(200);
        for (BlockPos machine : new BlockPos[]{floor, floor.south(5)}) {
            fill(inventory(machine.up()), 0, item("Alloy Ingot", 2));
        }
        check(190, "the rolling machine rolls nothing", () -> !inventory(floor.up()).getStackInSlot(1).isEmpty());
        check(190, "the rolling machine works without a shaft", () -> inventory(floor.south(5).up()).getStackInSlot(1).isEmpty());
    }

    private void arcFurnace(double voltage, boolean works) {
        BlockPos floor = floor();
        put(ElnTests.part("Arc Furnace"), floor);
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            source(floor.offset(side), voltage);
        }
        IInventory slots = inventory(floor.up());
        fill(slots, slots.getSizeInventory() - 2, item("Alloy Dust", 2));
        check(190, "the arc furnace at " + voltage + " V does the wrong thing", () -> item("Alloy Ingot", 1).isItemEqual(slots.getStackInSlot(0)) == works);
    }

    private static int lights(BlockPos around) {
        int lights = 0;
        for (BlockPos pos : BlockPos.getAllInBoxMutable(around.add(-10, 0, -10), around.add(10, 40, 10))) {
            lights += world().getBlockState(pos).getBlock() == ModBlock.lightBlock ? 1 : 0;
        }
        return lights;
    }

    private void floodlight() {
        BlockPos floor = floor();
        put(ElnTests.part("50V Floodlight"), floor);
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            source(floor.offset(side), 50);
        }
        IInventory bulbs = inventory(floor.up());
        fill(bulbs, 0, item("50V Halogen Light Bulb", 1));
        check(100, "the floodlight throws no light", () -> {
            boolean shines = lights(floor.up()) > 0;
            fill(bulbs, 0, ItemStack.EMPTY);
            return shines;
        });
        check(190, "the light of the floodlight stays behind", () -> lights(floor.up()) == 0);
    }

    /** It runs from a full tank and a click, and stops for the next click. */
    private void fuelGenerator() {
        BlockPos floor = floor(), dry = floor();
        Fluid fuel = FluidRegistry.getFluid("fuel_light");
        for (BlockPos pos : new BlockPos[]{floor, dry}) {
            put(ElnTests.part("50V Fuel Generator"), pos);
            if (pos == floor) {
                element(pos.up()).getFluidHandler().fill(new FluidStack(fuel, 1000), true);
            }
            element(pos.up()).onBlockActivated(FakePlayerFactory.getMinecraft(world()), Direction.YP, 0, 0, 0);
        }
        TransparentNodeElement generator = element(floor.up());
        check(100, "the fuel generator gives no power", () -> {
            boolean runs = generator.getElectricalLoad(generator.front, LRDU.Down).getU() > 45;
            generator.onBlockActivated(FakePlayerFactory.getMinecraft(world()), Direction.YP, 0, 0, 0);
            return runs && generator.getFluidHandler().drain(1000, false).amount < 1000;
        });
        check(190, "the fuel generator does not stop", () -> !generator.writeToNBT(new NBTTagCompound()).getBoolean("on"));
        check(190, "the fuel generator runs on nothing", () -> !element(dry.up()).writeToNBT(new NBTTagCompound()).getBoolean("on"));
    }

    /** A lamp supply on 200 V, sending on this channel. */
    private static SixNodeElement supply(BlockPos floor, String channel) {
        put(ElnTests.part("Lamp Supply"), floor);
        SixNodeElement supply = onFloor(floor);
        fill(supply.getInventory(), 0, part("Medium Voltage Cable", 4));
        NBTTagCompound nbt = supply.writeToNBT(new NBTTagCompound());
        nbt.setString("entry_p0", channel);
        supply.readFromNBT(nbt);
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            source(floor.offset(side), 200);
        }
        supply.sixNode.reconnect();
        return supply;
    }

    private static SixNodeElement socket(String name, BlockPos floor, String channel) {
        put(ElnTests.part(name), floor);
        SixNodeElement socket = onFloor(floor);
        NBTTagCompound nbt = socket.writeToNBT(new NBTTagCompound());
        nbt.setString("channel", channel);
        socket.readFromNBT(nbt);
        return socket;
    }

    /** The socket gives 200 V and the supply feels what is drawn there. The wrong voltage or channel gives nothing. */
    private void powerSocket() {
        BlockPos floor = floor();
        SixNodeElement supply = supply(floor, "house");
        SixNodeElement socket = socket("200V Power Socket", floor.south(5), "house");
        SixNodeElement small = socket("50V Power Socket", floor.south(5).east(3), "house");
        SixNodeElement other = socket("200V Power Socket", floor.south(5).west(3), "garden");
        put(ElnTests.part("200V Compressor"), floor.south(5).east());
        IInventory press = inventory(floor.south(5).east().up());
        fill(press, press.getSizeInventory() - 2, new ItemStack(Blocks.SAND, 64));
        check(100, "the power socket is dead", () -> socket.getElectricalLoad(LRDU.Down).getU() > 150);
        check(100, "the lamp supply does not feel the socket", () -> supply.getElectricalLoad(supply.front).getCurrent() > 0.5);
        check(100, "the 50 V socket takes 200 V", () -> small.getElectricalLoad(LRDU.Down).getU() < 1);
        check(100, "a socket works on the wrong channel", () -> other.getElectricalLoad(LRDU.Down).getU() < 1);
    }

    /** One supply lights the lamps on its channel, and a tree nobody sends to stays dark. */
    private void channelLamps() {
        BlockPos floor = floor(), dark = floor();
        supply(floor, "light");
        BlockPos wall = floor.up(2).south(4);
        world().setBlockState(wall, Blocks.STONE.getDefaultState(), 2);
        put(ElnTests.part("Wall Street Light"), wall, EnumFacing.NORTH);
        put(ElnTests.part("Christmas Tree"), dark);
        check(190, "the wall street light stays dark", () -> element(wall.north()).node.getLightValue() > 8);
        check(190, "the tree lights up by itself", () -> element(dark.up()).node.getLightValue() == 0);
    }

    private void farmingLamp() {
        BlockPos floor = floor(), ceiling = floor.up(4), field = floor.up();
        world().setBlockState(ceiling, Blocks.STONE.getDefaultState(), 2);
        world().setBlockState(ceiling.north(), Blocks.STONE.getDefaultState(), 2);
        BlockPos.getAllInBox(field.add(-3, 0, -3), field.add(3, 0, 3)).forEach(pos -> {
            world().setBlockState(pos, Blocks.FARMLAND.getDefaultState().withProperty(BlockFarmland.MOISTURE, 7), 2);
            world().setBlockState(pos.up(), Blocks.WHEAT.getDefaultState(), 2);
        });
        put(ElnTests.part("Lamp Socket A"), ceiling, EnumFacing.DOWN);
        LampSocketElement socket = (LampSocketElement) ((SixNode) NodeManager.instance.getNodeFromCoordinate(new Coordinate(ceiling.down(), world()))).getElement(Direction.YP);
        fill(socket.getInventory(), 0, item("50V Farming Lamp", 1));
        fill(socket.getInventory(), 1, part("Low Voltage Cable", 1));
        NBTTagCompound wired = socket.writeToNBT(new NBTTagCompound());
        wired.setBoolean("poweredByLampSupply", false);
        socket.readFromNBT(wired);
        put(ElnTests.part("Electrical Source"), ceiling.north(), EnumFacing.DOWN);
        SixNodeElement source = ((SixNode) NodeManager.instance.getNodeFromCoordinate(new Coordinate(ceiling.north().down(), world()))).getElement(Direction.YP);
        NBTTagCompound nbt = source.writeToNBT(new NBTTagCompound());
        nbt.setDouble("voltage", 50);
        source.readFromNBT(nbt);
        socket.sixNode.reconnect();
        check(190, "nothing grows under the farming lamp", () -> {
            // Hours of growth in one go.
            for (int i = 0; i < 1500; i++) {
                socket.lampProcess.process(20);
            }
            int grown = 0;
            for (BlockPos pos : BlockPos.getAllInBox(field.add(-3, 1, -3), field.add(3, 1, 3))) {
                IBlockState crop = world().getBlockState(pos);
                grown += crop.getBlock() == Blocks.WHEAT ? crop.getValue(BlockCrops.AGE) : 0;
            }
            return grown > 5;
        });
    }

    /** Kept at a temperature from outside: water boils off in a hot one, lava cools down in a cool one. */
    private void exchanger(Fluid in, double temperature, String out, boolean works) {
        BlockPos floor = floor();
        put(ElnTests.part("Thermal Heat Exchanger"), floor);
        TransparentNodeElement exchanger = element(floor.up());
        ThermalLoad heat = exchanger.getThermalLoad(exchanger.front.getInverse(), LRDU.Down);
        int[] filled = {0};
        everyTick.add(() -> {
            if (tick < 190) {
                heat.Tc = temperature;
                filled[0] += exchanger.getFluidHandler().fill(new FluidStack(in, 1000), true);
            }
        });
        check(190, "the heat exchanger at " + temperature + " degrees does the wrong thing with " + in.getName(), () -> {
            if (filled[0] > 1000 != works) {
                return false;
            }
            FluidStack made = exchanger.getFluidHandler().drain(100000, false);
            return out == null || !works ? made == null : made != null && made.getFluid().getName().equals(out) && made.amount == (filled[0] - 1000) * 160;
        });
    }

    private void converter(double signal, double expected) {
        BlockPos floor = floor();
        put(ElnTests.part("Variable DC-DC Converter"), floor);
        TransparentNodeElement converter = element(floor.up());
        IInventory slots = converter.getInventory();
        fill(slots, 0, part("Low Voltage Cable", 4));
        fill(slots, 1, part("Low Voltage Cable", 4));
        fill(slots, 2, item("Optimal Ferromagnetic Core", 1));
        source(floor.offset(converter.front.left().toForge()), 50);
        signal(floor.offset(converter.front.toForge()), signal);
        converter.reconnect();
        check(190, "the variable converter does not give " + expected + " V at a signal of " + signal + " V", () -> {
            double voltage = Math.abs(converter.getElectricalLoad(converter.front.right(), LRDU.Down).getU());
            return Math.abs(voltage - expected) < expected * 0.1;
        });
    }

    private void gridSwitch(double signal, boolean opens) {
        BlockPos floor = floor();
        put(ElnTests.part("Grid Switch"), floor);
        BlockPos here = null;
        for (BlockPos pos : BlockPos.getAllInBox(floor.add(-2, 1, -2), floor.add(2, 3, 2))) {
            if (NodeManager.instance.getNodeFromCoordinate(new Coordinate(pos, world())) instanceof mods.eln.node.transparent.TransparentNode) {
                here = pos;
            }
        }
        GridElement grid = (GridElement) element(here);
        source(beside(grid, -1).down(), 50);
        signal(beside(grid, 0).down(), signal);
        check(190, "the grid switch at " + signal + " V stands wrong", () -> grid.writeToNBT(new NBTTagCompound()).getBoolean("open") == opens);
    }

    /** The place next to a terminal of the grid switch, outside of it. */
    private static BlockPos beside(GridElement grid, int row) {
        Coordinate place = new Coordinate(-2, 0, row, 0);
        place.applyTransformation(grid.front, grid.node.coordinate);
        return place.pos.toImmutable();
    }

    private void thermometer() {
        BlockPos floor = floor();
        put(ElnTests.part("Thermometer Sensor"), floor);
        SixNodeElement sensor = onFloor(floor);
        check(190, "the thermometer shows nothing", () -> {
            for (LRDU side : LRDU.values()) {
                if (sensor.getElectricalLoad(side) != null) {
                    double voltage = sensor.getElectricalLoad(side).getU();
                    return voltage > 0.1 && voltage < 5;
                }
            }
            return false;
        });
    }

    private static IFluidHandler tanks(BlockPos pos) {
        TileEntity tile = world().getTileEntity(pos);
        return tile == null ? null : tile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP);
    }

    /** A pipe at any part of the body fills a machine with tanks. */
    private void largeMachine(String name, boolean low, String fluid, boolean tank) {
        BlockPos floor = floor();
        if (low) {
            ground(floor.down(), 10);
            world().setBlockState(floor, Blocks.STONE.getDefaultState(), 2);
        }
        put(ElnTests.part(name), floor);
        BlockPos machine = floor.up();
        List<BlockPos> ghosts = new ArrayList<>();
        BlockPos.getAllInBox(machine.add(-3, -3, -3), machine.add(3, 3, 3)).forEach(pos -> {
            if (world().getBlockState(pos).getBlock() == ModBlock.ghostBlock) {
                ghosts.add(pos);
            }
        });
        check(5, "the " + name + " has no body", () -> ghosts.size() > 8);
        // The Radial Motor has an inlet, the others take pipes all over.
        List<BlockPos> inlets = new ArrayList<>();
        check(5, "pipes and the body of the " + name, () -> {
            ghosts.stream().filter(pos -> tanks(pos) != null).forEach(inlets::add);
            return inlets.size() == (low ? 2 : tank ? ghosts.size() : 0) && (!low || inlets.get(0).distanceSq(inlets.get(1)) == 1 && inlets.get(0).getX() == inlets.get(1).getX() && inlets.get(0).getZ() == inlets.get(1).getZ());
        });
        if (low) {
            check(5, "a pipe fills the axle of the " + name, () -> tanks(machine) == null);
        }
        check(5, "the update for players near the " + name, () -> ghosts.stream().allMatch(pos -> inlets.contains(pos) == world().getTileEntity(pos).getUpdateTag().getBoolean("fluid")));
        check(5, "the body of the " + name + " does not know its machine", () -> ghosts.stream().allMatch(pos -> world().getTileEntity(pos).getUpdateTag().getShort("part") == ElnTests.part(name).getItemDamage()));
        if (tank) {
            check(6, "the body of the " + name + " takes nothing", () -> tanks(inlets.get(0)).fill(new FluidStack(FluidRegistry.getFluid(fluid), 4000), true) > 0);
            check(6, "the " + name + " takes water", () -> tanks(inlets.get(0)).fill(new FluidStack(FluidRegistry.WATER, 4000), true) == 0);
            // Without a load the Radial Motor soon bursts.
            check(low ? 30 : 100, "the " + name + " does not turn", () -> shaft(floor).getRads() > 1);
            check(low ? 31 : 101, "the body of the " + name + " stays behind", () -> {
                world().setBlockToAir(ghosts.get(0));
                return ghosts.stream().allMatch(world()::isAirBlock) && NodeManager.instance.getNodeFromCoordinate(new Coordinate(machine, world())) == null;
            });
        }
    }

    /** A large machine wants room, also where its axle ends, and leaves alone what stands in its way. */
    private void crowded() {
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            BlockPos floor = floor(), wall = floor.up(2).offset(side);
            world().setBlockState(wall, Blocks.CHEST.getDefaultState(), 2);
            put(ElnTests.part("Large Flywheel"), floor);
            check(5, "a large machine goes through a chest", () -> world().getBlockState(wall).getBlock() == Blocks.CHEST && world().isAirBlock(floor.up()));
        }
    }

    /** The data logger prints on paper, once for each sheet. */
    private void print() {
        BlockPos floor = floor();
        put(ElnTests.part("Data Logger"), floor);
        SixNodeElement logger = onFloor(floor);
        fill(logger.getInventory(), 0, new ItemStack(Items.PAPER, 2));
        java.io.DataInputStream button = new java.io.DataInputStream(new java.io.ByteArrayInputStream(new byte[]{ElectricalDataLoggerElement.printId}));
        logger.networkUnserialize(button, null);
        check(20, "the data logger prints nothing", () -> logger.getInventory().getStackInSlot(0).getCount() == 1
            && logger.getInventory().getStackInSlot(1).getTagCompound().hasKey("log"));
    }

    /** Puts a part down and turns its front to this side. */
    private static SixNodeElement turned(String name, BlockPos floor, EnumFacing front) {
        put(ElnTests.part(name), floor);
        SixNodeElement part = onFloor(floor);
        part.front = part.side.getLRDUGoingTo(Direction.fromFacing(front));
        part.sixNode.reconnect();
        return part;
    }

    /** Carries 15 A for as long as wanted. */
    private void wire(String name) {
        BlockPos in = floor(), out = in.east(2);
        source(in, 50);
        SixNodeElement part = turned(name, in.east(), name.endsWith("Diode") ? EnumFacing.WEST : EnumFacing.EAST);
        part.onBlockActivated(FakePlayerFactory.getMinecraft(world()), Direction.YP, 0, 0, 0);
        SixNodeElement load = turned("Resistor", out, EnumFacing.NORTH);
        fill(load.getInventory(), 0, new ItemStack(Items.COAL, 30));
        put(ElnTests.part("Ground Cable"), out.east());
        check(190, "the " + name + " does not carry its current", () -> !world().isAirBlock(in.east().up()) && Math.abs(part.getElectricalLoad(part.side.getLRDUGoingTo(Direction.fromFacing(EnumFacing.EAST))).getCurrent()) > 10);
    }

    /**
     * The two converters of the textbook, out of a coil, a relay, a diode, a capacitor and an oscillator chip for the beat.
     * Boost makes more than 50 V out of 50 V, buck makes less, and with the relay at rest neither does anything.
     */
    private void switching(boolean boost, boolean beats, double least, double most) {
        BlockPos in = floor().west(3), out = in.east(4);
        source(in, 50);
        SixNodeElement coil;
        if (boost) {
            BlockPos node = in.east(2);
            coil = turned("Power Inductor", in.east(), EnumFacing.NORTH);
            put(ElnTests.part("Medium Voltage Cable"), node);
            turned("10A Diode", in.east(3), EnumFacing.WEST);
            turned("Medium Voltage Relay", node.south(), EnumFacing.WEST);
            put(ElnTests.part("Ground Cable"), node.south(2));
            beat(node.south().west(), EnumFacing.EAST, beats);
        } else {
            BlockPos node = in.east(2);
            turned("Medium Voltage Relay", in.east(), EnumFacing.SOUTH);
            beat(in.east().south(), EnumFacing.NORTH, beats);
            put(ElnTests.part("Medium Voltage Cable"), node);
            turned("10A Diode", node.north(), EnumFacing.NORTH);
            put(ElnTests.part("Ground Cable"), node.north(2));
            coil = turned("Power Inductor", in.east(3), EnumFacing.NORTH);
        }
        put(ElnTests.part("Medium Voltage Cable"), out);
        SixNodeElement load = turned("Resistor", in.east(5), EnumFacing.NORTH);
        put(ElnTests.part("Ground Cable"), in.east(6));
        SixNodeElement capacitor = turned("Power Capacitor", out.south(), EnumFacing.EAST);
        put(ElnTests.part("Ground Cable"), out.south(2));
        fill(coil.getInventory(), 0, item("Copper Cable", 13));
        fill(coil.getInventory(), 1, item("Optimal Ferromagnetic Core", 1));
        fill(load.getInventory(), 0, new ItemStack(Items.COAL, 48));
        fill(capacitor.getInventory(), 0, new ItemStack(Items.REDSTONE, 7));
        fill(capacitor.getInventory(), 1, item("Dielectric", 4));
        double[] sum = new double[1];
        everyTick.add(() -> sum[0] += tick > 100 && tick <= 180 ? onFloor(out).getElectricalLoad(LRDU.Down).getU() / 80 : 0);
        String name = (boost ? "boost" : "buck") + " converter" + (beats ? "" : " at rest");
        check(185, "the " + name, () -> {
            LogManager.getLogger("ElnTests").info("50 V in, {} V out of the {}", Math.round(sum[0]), name);
            return sum[0] > least && sum[0] < most;
        });
    }

    /** Opens and closes the relay in front of it three times a second. */
    private static void beat(BlockPos floor, EnumFacing relay, boolean beats) {
        turned("Oscillator Chip", floor, relay);
        if (beats) {
            signal(floor.offset(relay.getOpposite()), 4);
        } else {
            world().setBlockToAir(floor.up());
        }
    }
}
