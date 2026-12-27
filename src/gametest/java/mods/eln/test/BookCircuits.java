package mods.eln.test;

import mods.eln.generic.GenericItemBlockUsingDamage;
import mods.eln.generic.GenericItemUsingDamage;
import mods.eln.integration.Guide;
import mods.eln.integration.book.Circuit;
import mods.eln.misc.Coordinate;
import mods.eln.misc.Direction;
import mods.eln.misc.LRDU;
import mods.eln.node.NodeManager;
import mods.eln.node.six.SixNode;
import mods.eln.node.six.SixNodeElement;
import mods.eln.node.transparent.TransparentNodeElement;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import org.apache.logging.log4j.LogManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static mods.eln.test.ElnTests.element;
import static mods.eln.test.ElnTests.ground;
import static mods.eln.test.ElnTests.put;
import static mods.eln.test.ElnTests.source;
import static mods.eln.test.ElnTests.world;

/** Builds every circuit of the guide book on the floor and compares it with what the book shows. */
class BookCircuits {
    private static final int GAP = 16, SWITCH = 10, FROM = 100, TO = 180;

    private static final class Pair {
        final String name;
        final Circuit book;
        final BlockPos corner;
        final double[] shown, real;

        Pair(String name, Circuit book, BlockPos corner) {
            this.name = name;
            this.book = book;
            this.corner = corner;
            shown = new double[book.plan.graph.length];
            real = new double[book.plan.graph.length];
        }
    }

    private final List<Pair> pairs = new ArrayList<>();
    private int tick;

    BookCircuits(BlockPos corner) {
        for (Map.Entry<String, Circuit.Plan> plan : Circuit.PLANS.entrySet()) {
            Pair pair = new Pair(plan.getKey(), new Circuit(plan.getValue()), corner.add(pairs.size() * GAP, 0, 0));
            pairs.add(pair);
            ground(pair.corner.add(4, 0, 4), 8);
            pair.book.tiles.forEach(tile -> build(pair, tile));
        }
    }

    /** The pages about parts, each with the number of an item for its picture. */
    static void pictures(Consumer<String> problems) {
        for (Guide.Page page : Guide.pages()) {
            String[] icon = page.icon.split(":");
            Item item = Item.getByNameOrId(icon[0] + ":" + icon[1]);
            int part = Integer.parseInt(icon[2]);
            boolean there = item instanceof GenericItemBlockUsingDamage ? ((GenericItemBlockUsingDamage<?>) item).orderList.contains(part)
                : item instanceof GenericItemUsingDamage && ((GenericItemUsingDamage<?>) item).subItemList.containsKey(part);
            if (!there) {
                problems.accept("no such part for the picture of the page " + page.title);
            }
        }
    }

    private static SixNodeElement onFloor(BlockPos floor) {
        return ((SixNode) NodeManager.instance.getNodeFromCoordinate(new Coordinate(floor.up(), world()))).getElement(Direction.YN);
    }

    /** Turns a part on the floor and changes its settings. */
    static void set(BlockPos floor, EnumFacing front, Consumer<NBTTagCompound> settings) {
        SixNodeElement element = onFloor(floor);
        element.front = element.side.getLRDUGoingTo(Direction.fromFacing(front));
        NBTTagCompound nbt = element.writeToNBT(new NBTTagCompound());
        settings.accept(nbt);
        element.readFromNBT(nbt);
        element.sixNode.reconnect();
    }

    private static void build(Pair pair, Circuit.Tile tile) {
        BlockPos floor = pair.corner.add(tile.x, 0, tile.y);
        Circuit.Part part = tile.part;
        if (part.part.equals("Alternating")) {
            return;
        }
        put(tile.stack, floor);
        if (part.part.equals("50V Fuel Generator")) {
            TransparentNodeElement generator = element(floor.up());
            generator.front = Direction.fromFacing(part.to);
            generator.reconnect();
            generator.getFluidHandler().fill(new FluidStack(FluidRegistry.getFluid("fuel_light"), 2000), true);
            generator.onBlockActivated(FakePlayerFactory.getMinecraft(world()), Direction.YP, 0, 0, 0);
            return;
        }
        SixNodeElement element = onFloor(floor);
        EnumFacing front;
        if (part.gate != null) {
            front = part.gate;
        } else if (part.part.endsWith("Diode")) {
            front = part.to.getOpposite();
        } else if (part.part.equals("Resistor") || part.part.startsWith("Power ")) {
            front = part.to.rotateY();
        } else {
            front = part.to;
        }
        element.front = element.side.getLRDUGoingTo(Direction.fromFacing(front));
        if (part.closed) {
            NBTTagCompound nbt = element.writeToNBT(new NBTTagCompound());
            nbt.setBoolean("defaultOutput", true);
            element.readFromNBT(nbt);
        }
        if (part.part.equals("Signal Trimmer") || part.part.equals("Voltage Probe")) {
            NBTTagCompound nbt = element.writeToNBT(new NBTTagCompound());
            nbt.setDouble("outputGateProcessU", part.volts);
            nbt.setFloat("highValue", (float) part.volts);
            element.readFromNBT(nbt);
        }
        int slot = 0;
        for (Map.Entry<String, Integer> held : part.holds.entrySet()) {
            element.getInventory().setInventorySlotContents(slot++, Circuit.stack(held.getKey(), held.getValue()));
            element.getInventory().markDirty();
        }
        if (part.part.endsWith("Lamp Socket")) {
            NBTTagCompound nbt = element.writeToNBT(new NBTTagCompound());
            nbt.setBoolean("poweredByLampSupply", false);
            element.readFromNBT(nbt);
        }
        element.sixNode.reconnect();
    }

    private void drive(Pair pair) {
        for (Circuit.Tile tile : pair.book.tiles) {
            BlockPos floor = pair.corner.add(tile.x, 0, tile.y);
            if (tile.part.part.endsWith("Switch") && tick == SWITCH) {
                pair.book.click(tile);
                onFloor(floor).onBlockActivated(FakePlayerFactory.getMinecraft(world()), Direction.YP, 0, 0, 0);
            } else if (tile.part.part.equals("Alternating") && tick % Circuit.SWING == 1) {
                boolean turned = tick / Circuit.SWING % 2 == 0;
                for (EnumFacing side : new EnumFacing[]{tile.part.to, tile.part.to.getOpposite()}) {
                    world().setBlockToAir(floor.offset(side).up());
                    source(floor.offset(side), side == tile.part.to == turned ? tile.part.volts : 0);
                }
            }
        }
    }

    private static double real(BlockPos floor) {
        SixNodeElement element = onFloor(floor);
        for (LRDU side : LRDU.values()) {
            if (element.getElectricalLoad(side) != null) {
                return element.getElectricalLoad(side).getU();
            }
        }
        throw new IllegalStateException("nothing to measure at " + floor);
    }

    void tick(Consumer<String> problems) {
        tick++;
        if (tick > TO) {
            return;
        }
        for (Pair pair : pairs) {
            drive(pair);
            pair.book.step();
            for (int i = 0; i < pair.real.length && tick > FROM; i++) {
                int[] at = pair.book.plan.graph[i].at;
                pair.shown[i] += pair.book.read(i) / (TO - FROM);
                pair.real[i] += real(pair.corner.add(at[0], 0, at[1])) / (TO - FROM);
            }
            if (tick == TO) {
                for (int i = 0; i < pair.real.length; i++) {
                    LogManager.getLogger("ElnTests").info(String.format("book: %s, %s: %.1f V, in the world %.1f V", pair.name, pair.book.plan.graph[i].name, pair.shown[i], pair.real[i]));
                    if (Math.abs(pair.shown[i] - pair.real[i]) > 1 + Math.abs(pair.real[i]) * 0.1) {
                        problems.accept("the circuit " + pair.name + " in the book is not like the real one");
                    }
                }
            }
        }
    }
}
