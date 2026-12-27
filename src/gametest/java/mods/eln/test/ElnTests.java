package mods.eln.test;

import mods.eln.Eln;
import mods.eln.generic.GenericItemBlockUsingDamage;
import mods.eln.generic.GenericItemUsingDamage;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mods.eln.fluid.FuelRegistry;
import mods.eln.integration.Guide;
import mods.eln.init.Config;
import mods.eln.mechanical.ShaftNetwork;
import mods.eln.mechanical.TurbineElement;
import mods.eln.node.transparent.TransparentNodeElement;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import mods.eln.init.ModBlock;
import mods.eln.misc.Coordinate;
import mods.eln.misc.Direction;
import mods.eln.misc.Recipe;
import mods.eln.misc.RecipesList;
import mods.eln.node.NodeBase;
import mods.eln.node.NodeManager;
import mods.eln.node.six.SixNode;
import mods.eln.node.six.SixNodeElement;
import mods.eln.node.transparent.TransparentNode;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Runs on a server with the mod, IC2 Classic and, if wanted, everything else: starts, checks, writes the results to the log and stops. */
@Mod(modid = "elntests", name = "Electrical Age Tests", version = "1.0", dependencies = "required-after:eln;after:*", acceptableRemoteVersions = "*")
public class ElnTests {

    private static final Logger LOGGER = LogManager.getLogger("ElnTests");
    private static final int HEIGHT = 150, GAP = 12, ROW = 16, PLACE = 5, SAVE = 200, BREAK = 210, END = 230;
    /** Not made by crafting: found, creative only, or left behind by another item. */
    private static final Set<String> NOT_CRAFTED = new HashSet<>(Arrays.asList("Electrical Source", "Signal Source", "Blown Lead Fuse", "Data Logger Print", "Ghost", "Flubber"));

    /** With -Deln.test=build the parts stay in the world, and with -Deln.test=reload the next start looks for them. */
    private static final String MODE = System.getProperty("eln.test", "");

    private final List<ItemStack> parts = new ArrayList<>();
    private final Map<ItemStack, BlockPos> placed = new LinkedHashMap<>();
    private WorkingParts working;
    private BookCircuits book;
    private int tick, problems, before;
    private long started, slowest;
    private BlockPos poweredBox, idleBox, press, burning, dry;

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        recipes();
        pictures();
        texts();
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void check(boolean fine, String problem) {
        if (!fine) {
            problems++;
            LOGGER.error("FAILED: {}", problem);
        }
    }

    private static String key(ItemStack stack) {
        return stack.getItem().getRegistryName() + ":" + stack.getMetadata();
    }

    private void recipes() {
        Map<String, String> all = new LinkedHashMap<>();
        for (GenericItemUsingDamage<?> item : new GenericItemUsingDamage<?>[]{Eln.getSharedItem(), Eln.getSharedItemStackOne()}) {
            item.subItemList.forEach((meta, part) -> {
                ItemStack stack = new ItemStack(item, 1, meta);
                all.put(key(stack), part.name);
                check(!stack.getDisplayName().endsWith(".name"), part.name + " has no name");
            });
        }
        for (GenericItemBlockUsingDamage<?> item : new GenericItemBlockUsingDamage<?>[]{Eln.getSixNodeItem(), Eln.getTransparentNodeItem()}) {
            for (int meta : item.orderList) {
                ItemStack stack = new ItemStack(item, 1, meta);
                parts.add(stack);
                all.put(key(stack), item.getDescriptor(meta).name);
                check(!stack.getDisplayName().endsWith(".name"), item.getDescriptor(meta).name + " has no name");
            }
        }
        Set<String> made = new HashSet<>();
        Map<String, Integer> uses = new HashMap<>();
        int recipes = 0;
        for (IRecipe recipe : ForgeRegistries.RECIPES) {
            made.add(key(recipe.getRecipeOutput()));
            if (!recipe.getRegistryName().getNamespace().equals(Eln.MODID)) {
                continue;
            }
            recipes++;
            for (Ingredient ingredient : recipe.getIngredients()) {
                check(ingredient == Ingredient.EMPTY || ingredient.getMatchingStacks().length > 0, "missing ingredient of " + recipe.getRecipeOutput().getDisplayName());
                Arrays.stream(ingredient.getMatchingStacks()).forEach(stack -> uses.merge(key(stack), 1, Integer::sum));
            }
        }
        for (RecipesList machine : RecipesList.listOfList) {
            for (Recipe recipe : machine.getRecipes()) {
                Arrays.stream(recipe.output).forEach(output -> made.add(key(output)));
                uses.merge(key(recipe.input), 1, Integer::sum);
                check(!machine.getMachines().isEmpty(), "no machine makes " + recipe.output[0].getDisplayName());
            }
        }
        net.minecraft.item.crafting.FurnaceRecipes.instance().getSmeltingList().forEach((in, out) -> {
            made.add(key(out));
            uses.merge(key(in), 1, Integer::sum);
        });
        List<String> missing = new ArrayList<>();
        all.forEach((stack, name) -> {
            if (!made.contains(stack) && !NOT_CRAFTED.contains(name)) {
                missing.add(name);
            }
        });
        all.forEach((stack, name) -> LOGGER.debug("Item {} {}", stack, name));
        LOGGER.info("Recipes: {} recipes for {} items", recipes, all.size());
        check(missing.isEmpty(), missing.size() + " items cannot be made: " + missing);
    }

    /** Every part has a tooltip that can be shown, and a page in the guide. */
    private void texts() {
        FakePlayer reader = FakePlayerFactory.getMinecraft(world());
        for (Item item : new Item[]{Eln.getSharedItem(), Eln.getSharedItemStackOne(), Eln.getSixNodeItem(), Eln.getTransparentNodeItem()}) {
            Map<Integer, String> names = new LinkedHashMap<>();
            if (item instanceof GenericItemUsingDamage) {
                ((GenericItemUsingDamage<?>) item).subItemList.forEach((meta, part) -> names.put(meta, part.name));
            } else {
                ((GenericItemBlockUsingDamage<?>) item).subItemList.forEach((meta, part) -> names.put(meta, part.name));
            }
            names.forEach((meta, name) -> {
                try {
                    ItemStack stack = new ItemStack(item, 1, meta);
                    List<String> lines = new ArrayList<>();
                    if (item instanceof GenericItemUsingDamage) {
                        ((GenericItemUsingDamage<?>) item).getDescriptor(stack).addInformation(stack, reader, lines, true);
                    } else {
                        ((GenericItemBlockUsingDamage<?>) item).getDescriptor(stack).addInformation(stack, reader, lines, true);
                    }
                } catch (RuntimeException | LinkageError e) {
                    check(false, "the tooltip of " + name + ": " + e + " " + e.getStackTrace()[0]);
                }
                check(NOT_CRAFTED.contains(name) || Guide.about(name) != null, "the guide says nothing about " + name);
            });
        }
    }

    /** Every item has a model and every model its textures, or players see black and magenta. */
    private void pictures() {
        for (GenericItemUsingDamage<?> item : new GenericItemUsingDamage<?>[]{Eln.getSharedItem(), Eln.getSharedItemStackOne()}) {
            item.subItemList.forEach((meta, part) -> picture(part.name, "item/" + part.IconName.substring(part.IconName.indexOf(':') + 1)));
        }
        for (GenericItemBlockUsingDamage<?> item : new GenericItemBlockUsingDamage<?>[]{Eln.getSixNodeItem(), Eln.getTransparentNodeItem()}) {
            item.subItemList.forEach((meta, part) -> {
                picture(part.name, "item/" + part.IconName);
                models(part.name, part);
            });
        }
    }

    /** A part whose model was not found is invisible. */
    private void models(String name, Object part) {
        for (Class<?> type = part.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (field.getType() == mods.eln.misc.Obj3D.class && field.getName().equals("obj")) {
                    try {
                        field.setAccessible(true);
                        check(field.get(part) != null, name + " has no model for the world");
                    } catch (IllegalAccessException e) {
                        check(false, name + ": " + e);
                    }
                }
            }
        }
    }

    private void picture(String name, String model) {
        InputStream file = Eln.class.getResourceAsStream("/assets/eln/models/" + model + ".json");
        check(file != null, name + " has no model " + model);
        if (file == null) {
            return;
        }
        JsonObject json = new JsonParser().parse(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
        if (json.has("textures")) {
            json.getAsJsonObject("textures").entrySet().forEach(texture -> {
                String path = texture.getValue().getAsString();
                check(!path.startsWith("eln:") || Eln.class.getResource("/assets/eln/textures/" + path.substring(4) + ".png") != null, name + " has no texture " + path);
            });
        }
        String parent = json.has("parent") ? json.get("parent").getAsString() : "";
        if (parent.startsWith("eln:")) {
            picture(name, parent.substring(4));
        }
    }

    static WorldServer world() {
        return DimensionManager.getWorld(0);
    }

    static void ground(BlockPos centre, int radius) {
        BlockPos.getAllInBox(centre.add(-radius, 0, -radius), centre.add(radius, 0, radius)).forEach(pos -> world().setBlockState(pos, Blocks.STONE.getDefaultState(), 2));
        BlockPos.getAllInBox(centre.add(-radius, 1, -radius), centre.add(radius, 7, radius)).forEach(pos -> world().setBlockState(pos, Blocks.AIR.getDefaultState(), 2));
    }

    /** Uses the item on the floor as a player looking south would. */
    static void put(ItemStack stack, BlockPos floor) {
        put(stack, floor, EnumFacing.UP);
    }

    static void put(ItemStack stack, BlockPos floor, EnumFacing side) {
        FakePlayer player = FakePlayerFactory.getMinecraft(world());
        player.setPosition(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() - 3);
        player.rotationYaw = 0;
        player.rotationPitch = 0;
        player.setHeldItem(EnumHand.MAIN_HAND, stack.copy());
        stack.getItem().onItemUse(player, world(), floor, EnumHand.MAIN_HAND, side, 0.5f, 1, 0.5f);
    }

    static ItemStack part(String name) {
        for (GenericItemBlockUsingDamage<?> item : new GenericItemBlockUsingDamage<?>[]{Eln.getSixNodeItem(), Eln.getTransparentNodeItem()}) {
            for (int meta : item.orderList) {
                if (item.getDescriptor(meta).name.equals(name)) {
                    return new ItemStack(item, 1, meta);
                }
            }
        }
        throw new IllegalArgumentException(name);
    }

    /** A source set to this voltage. */
    static void source(BlockPos floor, double voltage) {
        source("Electrical Source", floor, voltage);
    }

    static void source(String name, BlockPos floor, double voltage) {
        put(part(name), floor);
        SixNodeElement source = ((SixNode) NodeManager.instance.getNodeFromCoordinate(new Coordinate(floor.up(), world()))).getElement(Direction.YN);
        NBTTagCompound nbt = source.writeToNBT(new NBTTagCompound());
        nbt.setDouble("voltage", voltage);
        source.readFromNBT(nbt);
    }

    /** Source, cable, converter and battery box in a line from north to south. */
    private BlockPos powerLine(BlockPos floor, double voltage) {
        ground(floor, 5);
        source(floor.north(3), voltage);
        put(part("Low Voltage Cable"), floor.north(2));
        put(part("Low Voltage Cable"), floor.north());
        put(new ItemStack(ModBlock.getConverterLV()), floor);
        BlockPos box = floor.up().south();
        Block boxes = Block.getBlockFromName("ic2:blockelectric");
        world().setBlockState(box, boxes.getStateFromMeta(0));
        return box;
    }

    /** The EU in a box, read the way it is saved. */
    private static int stored(BlockPos box) {
        NBTTagCompound nbt = world().getTileEntity(box).writeToNBT(new NBTTagCompound());
        return nbt.getInteger("energy") + nbt.getInteger("Energy") + nbt.getInteger("storedEnergy");
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            started = System.nanoTime();
            return;
        }
        tick++;
        if (tick > PLACE + 40 && tick < SAVE) {
            slowest = Math.max(slowest, System.nanoTime() - started);
        }
        if (tick == 1) {
            ores();
        }
        if (MODE.equals("reload")) {
            reloaded();
            return;
        }
        if (tick == PLACE) {
            place();
            BlockPos lines = new BlockPos(1000, HEIGHT, 900);
            poweredBox = powerLine(lines, 50);
            idleBox = powerLine(lines.east(20), 0);
            burning = turbine(lines.east(60));
            dry = turbine(lines.east(80));
            press = lines.east(40);
            working = new WorkingParts(lines.add(0, 0, -200));
            book = new BookCircuits(lines.add(0, 0, -260));
            BookCircuits.pictures(problem -> check(false, problem));
            ground(press, 5);
            source(press.east(2), 200);
            put(part("Medium Voltage Cable"), press.east());
            put(part("200V Compressor"), press);
            press = press.up();
            inventory(press).setInventorySlotContents(inventory(press).getSizeInventory() - 2, new ItemStack(Blocks.SAND, 3));
        }
        if (tick > PLACE && tick < SAVE) {
            ((TurbineElement) element(burning)).getTank().fill(new FluidStack(FluidRegistry.getFluid("woodgas"), 100), true);
        }
        if (tick > PLACE && tick < SAVE) {
            working.tick(problem -> check(false, problem));
            book.tick(problem -> check(false, problem));
        }
        if (tick == SAVE) {
            running();
        }
        if (tick == BREAK && !MODE.equals("build")) {
            breakAll();
        }
        if (tick == END) {
            finish();
        }
    }

    private void finish() {
        LOGGER.info("RESULT {} problems", problems);
        FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
    }

    /** The big machines stand a little beside the place they were put. */
    private static boolean isNear(BlockPos floor, String name) {
        for (BlockPos pos : BlockPos.getAllInBox(floor.add(-2, 0, -2), floor.add(2, 2, 2))) {
            NodeBase node = NodeManager.instance.getNodeFromCoordinate(new Coordinate(pos, world()));
            if (node instanceof TransparentNode && Eln.getTransparentNodeItem().getDescriptor(((TransparentNode) node).elementId).name.equals(name)) {
                return true;
            }
        }
        return false;
    }

    /** What the last run built is still there after a restart, and the converter goes on filling its box. */
    private void reloaded() {
        if (tick == PLACE) {
            land();
            int here = 0;
            for (int i = 0; i < parts.size(); i++) {
                BlockPos pos = new BlockPos(1000 + i % ROW * GAP, HEIGHT + 1, 1000 + i / ROW * GAP);
                String name = parts.get(i).getDisplayName();
                boolean found = NodeManager.instance.getNodeFromCoordinate(new Coordinate(pos, world())) != null || isNear(pos, name);
                check(found || world().isAirBlock(pos), name + " is an empty shell after a restart");
                here += found ? 1 : 0;
            }
            LOGGER.info("Reloaded {} parts", here);
            check(here >= parts.size() - 5, "parts are missing after a restart");
            poweredBox = new BlockPos(1000, HEIGHT + 1, 901);
            before = stored(poweredBox);
        }
        if (tick == PLACE + 60) {
            LOGGER.info("Converter after a restart: {} EU, then {} EU", before, stored(poweredBox));
            check(before > 1000 && stored(poweredBox) > before + 200, "the converter stands still after a restart");
            finish();
        }
    }

    static TransparentNodeElement element(BlockPos pos) {
        return ((TransparentNode) NodeManager.instance.getNodeFromCoordinate(new Coordinate(pos, world()))).element;
    }

    static IInventory inventory(BlockPos pos) {
        return element(pos).getInventory();
    }

    /** A gas turbine that is already at speed, with a generator on its shaft that feeds an MFE. */
    private BlockPos turbine(BlockPos floor) {
        ground(floor, 5);
        put(part("Gas Turbine"), floor);
        put(part("200V Generator"), floor.east());
        put(part("Medium Voltage Cable"), floor.east().south());
        put(new ItemStack(ModBlock.converterMV), floor.east().south(2));
        world().setBlockState(floor.up().east().south(3), Block.getBlockFromName("ic2:blockelectric").getStateFromMeta(1));
        ShaftNetwork shaft = ((TurbineElement) element(floor.up())).getShaft();
        check(shaft.getElements().size() == 2, "the shaft of the turbine joins " + shaft.getElements().size() + " parts");
        shaft.setRads(((TurbineElement) element(floor.up())).getDesc().getOptimalRads());
        return floor.up();
    }

    private void turbines() {
        int full = stored(burning.east().south(3)), empty = stored(dry.east().south(3));
        LOGGER.info("Gas turbine: {} rad/s and {} EU with wood gas, {} rad/s and {} EU without", (int) ((TurbineElement) element(burning)).getShaft().getRads(), full, (int) ((TurbineElement) element(dry)).getShaft().getRads(), empty);
        check(full > empty + 500, "wood gas does not drive the turbine");
        for (String[] fuels : new String[][]{FuelRegistry.INSTANCE.getDieselList(), FuelRegistry.INSTANCE.getGasolineList(), FuelRegistry.INSTANCE.getGasList(), FuelRegistry.INSTANCE.getSteamList()}) {
            check(FuelRegistry.INSTANCE.fluidListToFluids(fuels).length > 0, "nothing here is one of " + Arrays.toString(fuels));
        }
    }

    private void land() {
        // The land comes first, or a lake that generates later could take the floor from under a part.
        for (int x = 1000 - GAP - 16 >> 4; x <= 1000 + ROW * GAP + 16 >> 4; x++) {
            for (int z = 900 - GAP - 16 >> 4; z <= 1000 + (parts.size() / ROW + 1) * GAP + 16 >> 4; z++) {
                world().getChunk(x, z);
            }
        }
    }

    private void place() {
        land();
        for (int i = 0; i < parts.size(); i++) {
            ItemStack part = parts.get(i);
            BlockPos floor = new BlockPos(1000 + i % ROW * GAP, HEIGHT, 1000 + i / ROW * GAP);
            ground(floor, 5);
            put(part, floor);
            if (world().isAirBlock(floor.up())) {
                // Some machines hang from their middle and want room below.
                ground(floor.down(), 5);
                world().setBlockState(floor, Blocks.STONE.getDefaultState(), 2);
                put(part, floor);
            }
            for (EnumFacing side : new EnumFacing[]{EnumFacing.NORTH, EnumFacing.DOWN}) {
                BlockPos support = floor.up().offset(side.getOpposite());
                if (world().isAirBlock(floor.up()) && world().isAirBlock(support)) {
                    world().setBlockState(support, Blocks.STONE.getDefaultState(), 2);
                    put(part, support, side);
                }
            }
            if (!world().isAirBlock(floor.up())) {
                placed.put(part, floor.up());
            } else {
                LOGGER.info("Not placed: {}", part.getDisplayName());
            }
        }
        LOGGER.info("Placed {} of {} parts", placed.size(), parts.size());
        check(placed.size() >= parts.size() - 5, "too few parts can be placed");
    }

    /** Tungsten and cinnabar lie where the configuration puts them. */
    private void ores() {
        for (String line : Config.tungstenVeins) {
            ore(ModBlock.getTungstenOreBlock(), line);
        }
        for (String line : Config.cinnabarVeins) {
            ore(ModBlock.getCinnabarOreBlock(), line);
        }
    }

    private void ore(Block ore, String line) {
        String[] vein = line.split(" ");
        WorldServer world = world().getMinecraftServer().getWorld(Integer.parseInt(vein[0]));
        int found = 0, chunks = 5;
        for (int x = 0; x < chunks; x++) {
            for (int z = 0; z < chunks; z++) {
                world.getChunk(x + 20, z + 20);
            }
        }
        for (BlockPos pos : BlockPos.getAllInBoxMutable(new BlockPos(20 << 4, 0, 20 << 4), new BlockPos((20 + chunks << 4) - 1, Integer.parseInt(vein[4]) + 8, (20 + chunks << 4) - 1))) {
            found += world.getBlockState(pos).getBlock() == ore ? 1 : 0;
        }
        LOGGER.info("Ores: {} {} in {} chunks of world {}", found, ore.getLocalizedName(), chunks * chunks, vein[0]);
        check(found > 0, "no " + ore.getLocalizedName() + " in world " + vein[0]);
    }

    private void running() {
        long sum = Arrays.stream(world().getMinecraftServer().tickTimeArray).sum();
        LOGGER.info("Ticks: {} ms on average, {} ms at worst", sum / 100 / 1000000.0, slowest / 1000000);
        placed.forEach((part, pos) -> check(!world().isAirBlock(pos), part.getDisplayName() + " is gone from " + world().getBlockState(pos.down())));
        LOGGER.info("Converter: {} EU with power, {} EU without", stored(poweredBox), stored(idleBox));
        check(stored(poweredBox) > 1000, "the converter gives no EU");
        check(stored(idleBox) == 0, "the converter makes EU out of nothing");
        turbines();
        ItemStack pressed = inventory(press).getStackInSlot(0);
        check(pressed.getCount() == 3 && pressed.getItem() == Eln.getSharedItem(), "the compressor made " + pressed);
        try {
            world().saveAllChunks(true, null);
        } catch (Exception e) {
            check(false, "saving: " + e);
        }
    }

    private void breakAll() {
        placed.put(new ItemStack(ModBlock.getConverterLV()), poweredBox.north());
        FakePlayer player = FakePlayerFactory.getMinecraft(world());
        player.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
        placed.forEach((part, pos) -> {
            String name = part.getDisplayName();
            try {
                IBlockState state = world().getBlockState(pos);
                state.getBlock().onBlockActivated(world(), pos, state, player, EnumHand.MAIN_HAND, EnumFacing.UP, 0.5f, 0.5f, 0.5f);
                state = world().getBlockState(pos);
                TileEntity tile = world().getTileEntity(pos);
                state.getBlock().onBlockHarvested(world(), pos, state, player);
                state.getBlock().removedByPlayer(state, world(), pos, player, true);
                state.getBlock().harvestBlock(world(), player, pos, state, tile, new ItemStack(Items.DIAMOND_PICKAXE));
                check(world().isAirBlock(pos), name + " stays when broken");
                int dropped = world().getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(pos).grow(4)).stream().map(EntityItem::getItem)
                        .filter(part::isItemEqual).mapToInt(ItemStack::getCount).sum();
                check(dropped == 1, name + " drops " + dropped + " of itself");
                check(NodeManager.instance.getNodeFromCoordinate(new Coordinate(pos, world())) == null, name + " leaves its node behind");
            } catch (RuntimeException e) {
                check(false, name + ": " + e + " " + e.getStackTrace()[0]);
            }
        });
        LOGGER.info("Broke {} parts", placed.size());
    }
}
