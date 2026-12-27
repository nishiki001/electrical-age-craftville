package mods.eln.init;

import mods.eln.Eln;
import mods.eln.generic.GenericItemUsingDamage;
import mods.eln.generic.GenericItemUsingDamageDescriptor;
import mods.eln.generic.GenericItemBlockUsingDamageDescriptor;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.Map;

/**
 * The crafting recipes, as they were in the 1.7.10 mod. Metals that other mods have too go by their ore dictionary names,
 * this mod's own parts by theirs. A name that does not exist stops the game from starting instead of losing the recipe.
 */
@Mod.EventBusSubscriber(modid = Eln.MODID)
public final class CraftingRecipes {

    static final String CHEAP_CHIP = "circuitElnBasic", ADVANCED_CHIP = "circuitElnAdvanced";

    private static final ItemStack NO_ITEM = ItemStack.EMPTY;
    private static final String[] BRUSHES = {"Black", "Red", "Green", "Brown", "Blue", "Purple", "Cyan", "Silver", "Gray", "Pink", "Lime", "Yellow", "Light Blue", "Magenta", "Orange", "White"};
    private static IForgeRegistry<IRecipe> registry;

    private CraftingRecipes() {
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<IRecipe> event) {
        registry = event.getRegistry();
        recipeGround();
        recipeElectricalCable();
        recipeThermalCable();
        recipeLampSocket();
        recipeLampSupply();
        recipePowerSocket();
        recipePassiveComponent();
        recipeSwitch();
        recipeElectricalRelay();
        recipeWirelessSignal();
        recipeChips();
        recipeTransformer();
        recipeHeatFurnace();
        recipeTurbine();
        recipeBattery();
        recipeElectricalFurnace();
        recipeSixNodeMisc();
        recipeAutoMiner();
        recipeWindTurbine();
        recipeFuelGenerator();
        recipeSolarPanel();
        recipeThermalDissipatorPassiveAndActive();
        recipeHeatingCorp();
        recipeRegulatorItem();
        recipeLampItem();
        recipeProtection();
        recipeCombustionChamber();
        recipeFerromagneticCore();
        recipeDust();
        recipeElectricalMotor();
        recipeSolarTracker();
        recipeMeter();
        recipeElectricalDrill();
        recipeOreScanner();
        recipeMiningPipe();
        recipeRawCable();
        recipeBatteryItem();
        recipeElectricalTool();
        recipeECoal();
        recipePortableCapacitor();
        recipeMiscItem();
        recipeFuelBurnerItem();
        recipeElectricalSensor();
        recipeThermalSensor();
        recipeTransporter();
        recipeTurret();
        recipeMachine();
        recipeElectricalGate();
        recipeElectricalRedstone();
        recipeElectricalEnvironmentalSensor();
        recipeElectricalVuMeter();
        recipeElectricalBreaker();
        recipeFuses();
        recipeElectricalGateSource();
        recipeElectricalDataLogger();
        recipeElectricalAlarm();
        recipeElectricalAntenna();
        recipeBatteryCharger();
        recipeEggIncubator();
        recipeEnergyConverter();
        recipeUtilityPole();
        recipeNewParts();
    }

    /** One of this mod's items by its English name. */
    static ItemStack item(String name) {
        return item(name, 1);
    }

    static ItemStack item(String name, int count) {
        for (GenericItemUsingDamage<?> parent : new GenericItemUsingDamage<?>[]{Eln.getSharedItem(), Eln.getSharedItemStackOne()}) {
            for (Map.Entry<Integer, ? extends GenericItemUsingDamageDescriptor> entry : parent.subItemList.entrySet()) {
                if (name.equals(entry.getValue().name)) {
                    return entry.getValue().newItemStack(count);
                }
            }
        }
        for (Map<Integer, ? extends GenericItemBlockUsingDamageDescriptor> parts : java.util.Arrays.asList(Eln.getSixNodeItem().subItemList, Eln.getTransparentNodeItem().subItemList)) {
            for (GenericItemBlockUsingDamageDescriptor part : parts.values()) {
                if (name.equals(part.name)) {
                    return part.newItemStack(count);
                }
            }
        }
        throw new IllegalArgumentException("Electrical Age has no " + name);
    }

    private static void shaped(ItemStack output, Object... pattern) {
        register(new ShapedOreRecipe(null, output, pattern));
    }

    private static void shapeless(ItemStack output, Object... parts) {
        register(new ShapelessOreRecipe(null, output, parts));
    }

    private static void register(IRecipe recipe) {
        ItemStack output = recipe.getRecipeOutput();
        String name = output.getItem().getRegistryName().getPath() + "_" + output.getMetadata();
        ResourceLocation id = new ResourceLocation(Eln.MODID, name);
        for (int other = 2; registry.containsKey(id); other++) {
            id = new ResourceLocation(Eln.MODID, name + "_" + other);
        }
        registry.register(recipe.setRegistryName(id));
    }

    private static void recipeGround() {
        shaped(item("Ground Cable"),
            " C ",
            " C ",
            "CCC",
            'C', item("Copper Cable"));
    }

    private static void recipeElectricalCable() {
        shaped(item("Signal Cable"),
            "R",
            "C",
            'C', item("Iron Cable"),
            'R', "itemRubber");

        shaped(item("Low Voltage Cable"),
            "R",
            "C",
            'C', item("Copper Cable"),
            'R', "itemRubber");

        shaped(item("Medium Voltage Cable"),
            "R",
            "C",
            'C', item("Low Voltage Cable"),
            'R', "itemRubber");

        shaped(item("High Voltage Cable"),
            "R",
            "C",
            'C', item("Medium Voltage Cable"),
            'R', "itemRubber");

        shaped(item("Signal Cable", 6),
            "RRR",
            "CCC",
            "RRR",
            'C', "ingotIron",
            'R', "itemRubber");

        shaped(item("Low Voltage Cable", 6),
            "RRR",
            "CCC",
            "RRR",
            'C', "ingotCopper",
            'R', "itemRubber");


        shaped(item("Very High Voltage Cable", 6),
            "RRR",
            "CCC",
            "RRR",
            'C', item("Alloy Ingot"),
            'R', "itemRubber");

    }

    private static void recipeThermalCable() {
        shaped(item("Copper Thermal Cable", 6),
            "SSS",
            "CCC",
            "SSS",
            'S', new ItemStack(Blocks.COBBLESTONE),
            'C', "ingotCopper");

        shaped(item("Copper Thermal Cable"),
            "S",
            "C",
            'S', new ItemStack(Blocks.COBBLESTONE),
            'C', item("Copper Cable"));
    }

    private static void recipeLampSocket() {
        shaped(item("Lamp Socket A", 3),
            "G ",
            "IG",
            "G ",
            'G', "paneGlass",
            'I', "plateIron");

        shaped(item("Lamp Socket B Projector", 3),
            " I",
            "IG",
            " I",
            'G', "paneGlass",
            'I', "plateIron");

        shaped(item("Street Light"),
            "G",
            "I",
            "I",
            'G', "paneGlass",
            'I', "plateIron");

        shaped(item("Robust Lamp Socket", 3),
            "GIG",
            'G', "paneGlass",
            'I', "plateIron");
        shaped(item("Flat Lamp Socket", 3),
            "IGI",
            'G', "paneGlass",
            'I', "plateIron");
        shaped(item("Simple Lamp Socket", 3),
            " I ",
            "GGG",
            'G', "paneGlass",
            'I', "plateIron");

        shaped(item("Fluorescent Lamp Socket", 3),
            " I ",
            "I I",
            'I', "plateIron");


        shaped(item("Suspended Lamp Socket", 2),
            "I",
            "G",
            'G', item("Robust Lamp Socket"),
            'I', "plateIron");

        shaped(item("Long Suspended Lamp Socket", 2),
            "I",
            "I",
            "G",
            'G', item("Robust Lamp Socket"),
            'I', "plateIron");

        shaped(item("Sconce Lamp Socket", 2),
            "GCG",
            "GIG",
            'G', "paneGlass",
            'C', "dustCoal",
            'I', "plateIron");

        shaped(item("50V Emergency Lamp"),
            "cbc",
            " l ",
            " g ",
            'c', item("Low Voltage Cable"),
            'b', item("Portable Battery Pack"),
            'l', item("50V LED Bulb"),
            'g', "paneGlass");

        shaped(item("200V Emergency Lamp"),
            "cbc",
            " l ",
            " g ",
            'c', item("Medium Voltage Cable"),
            'b', item("Portable Battery Pack"),
            'l', item("200V LED Bulb"),
            'g', "paneGlass");

        shaped(item("50V Floodlight"),
            "SGS",
            "S S",
            "SCS",
            'S', "plateIron",
            'G', "paneGlass",
            'C', item("Low Voltage Cable"));

        shaped(item("200V Motorized Floodlight"),
            "SMS",
            "SFS",
            "ScS",
            'S', "plateIron",
            'M', item("Electrical Motor"),
            'F', item("50V Floodlight"),
            'c', item("Signal Cable"));

        shaped(item("Wall Street Light"),
            "GI",
            " I",
            'G', item("200V LED Bulb"),
            'I', "plateIron");

        shapeless(item("String Lights", 2), item("200V LED Bulb"), "string");
        shapeless(item("Christmas Tree"), item("String Lights"), item("String Lights"), new ItemStack(Blocks.SAPLING, 1, 1));
        shaped(item("Holiday Candle"),
            " g ",
            "gbg",
            " i ",
            'g', "paneGlass",
            'b', item("200V LED Bulb"),
            'i', "plateIron");
    }

    private static void recipeLampSupply() {
        shaped(item("Lamp Supply"),
            " I ",
            "ICI",
            " I ",
            'C', "ingotCopper",
            'I', "plateIron");

    }

    private static void recipePowerSocket() {
        shaped(item("50V Power Socket", 16),
            "RUR",
            "ACA",
            'R', "itemRubber",
            'U', "plateCopper",
            'A', item("Alloy Plate"),
            'C', item("Low Voltage Cable"));
        shaped(item("200V Power Socket", 16),
            "RUR",
            "ACA",
            'R', "itemRubber",
            'U', "plateCopper",
            'A', item("Alloy Plate"),
            'C', item("Medium Voltage Cable"));
    }

    private static void recipePassiveComponent() {
        shaped(item("Signal Diode", 4),
            " RB",
            "IIR",
            " RB",
            'R', "dustRedstone",
            'I', item("Iron Cable"),
            'B', "itemRubber");

        shaped(item("10A Diode", 3),
            " RB",
            "IIR",
            " RB",
            'R', "dustRedstone",
            'I', "ingotIron",
            'B', "itemRubber");

        shaped(item("25A Diode"),
            "D",
            "D",
            "D",
            'D', item("10A Diode"));


        shaped(item("Power Capacitor"),
            "cPc",
            "III",
            'I', "plateIron",
            'c', item("Iron Cable"),
            'P', "plateIron");

        shaped(item("Power Inductor"),
            " P ",
            "cIc",
            "IPI",
            'I', "ingotIron",
            'c', item("Copper Cable"),
            'P', "plateIron");

        shaped(item("Resistor"),
            " P ",
            "c c",
            "IPI",
            'I', "ingotIron",
            'c', item("Copper Cable"),
            'P', "plateCopper");

        shaped(item("Rheostat"),
            " R ",
            " MS",
            "cmc",
            'R', item("Resistor"),
            'c', item("Copper Cable"),
            'm', item("Machine Block"),
            'M', item("Electrical Motor"),
            'S', item("Signal Cable")
        );

        shaped(item("Thermistor"),
            " P ",
            "csc",
            "IPI",
            's', item("Silicon Dust"),
            'I', "ingotIron",
            'c', item("Copper Cable"),
            'P', "plateCopper");

        shaped(item("Large Rheostat"),
            "   ",
            " D ",
            "CRC",
            'R', item("Rheostat"),
            'C', item("Copper Thermal Cable"),
            'D', item("Small Passive Thermal Dissipator")
        );
    }

    private static void recipeSwitch() {
		

        shaped(item("Low Voltage Switch"),
            "  I",
            " I ",
            "CAC",
            'A', "itemRubber",
            'I', item("Copper Cable"),
            'C', item("Low Voltage Cable"));

        shaped(item("Medium Voltage Switch"),
            "  I",
            "AIA",
            "CAC",
            'A', "itemRubber",
            'I', item("Copper Cable"),
            'C', item("Medium Voltage Cable"));

        shaped(item("High Voltage Switch"),
            "AAI",
            "AIA",
            "CAC",
            'A', "itemRubber",
            'I', item("Copper Cable"),
            'C', item("High Voltage Cable"));

        shaped(item("Very High Voltage Switch"),
            "AAI",
            "AIA",
            "CAC",
            'A', "itemRubber",
            'I', item("Copper Cable"),
            'C', item("Very High Voltage Cable"));

    }

    private static void recipeElectricalRelay() {
        shaped(item("Low Voltage Relay"),
            "GGG",
            "OIO",
            "CRC",
            'R', "dustRedstone",
            'O', "ingotIron",
            'G', "paneGlass",
            'I', item("Copper Cable"),
            'C', item("Low Voltage Cable"));

        shaped(item("Medium Voltage Relay"),
            "GGG",
            "OIO",
            "CRC",
            'R', "dustRedstone",
            'O', "ingotIron",
            'G', "paneGlass",
            'I', item("Copper Cable"),
            'C', item("Medium Voltage Cable"));

        shaped(item("High Voltage Relay"),
            "GGG",
            "OIO",
            "CRC",
            'R', "dustRedstone",
            'O', "ingotIron",
            'G', "paneGlass",
            'I', item("Copper Cable"),
            'C', item("High Voltage Cable"));

        shaped(item("Very High Voltage Relay"),
            "GGG",
            "OIO",
            "CRC",
            'R', "dustRedstone",
            'O', "ingotIron",
            'G', "paneGlass",
            'I', item("Copper Cable"),
            'C', item("Very High Voltage Cable"));

        shaped(item("Signal Relay"),
            "GGG",
            "OIO",
            "CRC",
            'R', "dustRedstone",
            'O', "ingotIron",
            'G', "paneGlass",
            'I', item("Copper Cable"),
            'C', item("Signal Cable"));
    }

    private static void recipeWirelessSignal() {
        shaped(item("Wireless Signal Transmitter"),
            " S ",
            " R ",
            "ICI",
            'R', "dustRedstone",
            'I', "plateIron",
            'C', CHEAP_CHIP,
            'S', item("Signal Antenna"));

        shaped(item("Wireless Signal Repeater"),
            "S S",
            "R R",
            "ICI",
            'R', "dustRedstone",
            'I', "plateIron",
            'C', CHEAP_CHIP,
            'S', item("Signal Antenna"));

        shaped(item("Wireless Signal Receiver"),
            " S ",
            "ICI",
            'I', "plateIron",
            'C', CHEAP_CHIP,
            'S', item("Signal Antenna"));
    }

    private static void recipeChips() {
        shaped(item("NOT Chip"),
            "   ",
            "cCr",
            "   ",
            'C', CHEAP_CHIP,
            'r', "dustRedstone",
            'c', item("Copper Cable"));

        shaped(item("AND Chip"),
            " c ",
            "cCc",
            " c ",
            'C', CHEAP_CHIP,
            'c', item("Copper Cable"));

        shaped(item("NAND Chip"),
            " c ",
            "cCr",
            " c ",
            'C', CHEAP_CHIP,
            'r', "dustRedstone",
            'c', item("Copper Cable"));

        shaped(item("OR Chip"),
            " r ",
            "rCr",
            " r ",
            'C', CHEAP_CHIP,
            'r', "dustRedstone");

        shaped(item("NOR Chip"),
            " r ",
            "rCc",
            " r ",
            'C', CHEAP_CHIP,
            'r', "dustRedstone",
            'c', item("Copper Cable"));

        shaped(item("XOR Chip"),
            " rr",
            "rCr",
            " rr",
            'C', CHEAP_CHIP,
            'r', "dustRedstone");

        shaped(item("XNOR Chip"),
            " rr",
            "rCc",
            " rr",
            'C', CHEAP_CHIP,
            'r', "dustRedstone",
            'c', item("Copper Cable"));

        shaped(item("PAL Chip"),
            "rcr",
            "cCc",
            "rcr",
            'C', ADVANCED_CHIP,
            'r', "dustRedstone",
            'c', item("Copper Cable"));

        shaped(item("Schmitt Trigger Chip"),
            "   ",
            "cCc",
            "   ",
            'C', ADVANCED_CHIP,
            'c', item("Copper Cable"));

        shaped(item("D Flip Flop Chip"),
            "   ",
            "cCc",
            " p ",
            'C', ADVANCED_CHIP,
            'p', "plateCopper",
            'c', item("Copper Cable"));

        shaped(item("Oscillator Chip"),
            "pdp",
            "cCc",
            "   ",
            'C', ADVANCED_CHIP,
            'p', "plateCopper",
            'c', item("Copper Cable"),
            'd', item("Dielectric"));

        shaped(item("JK Flip Flop Chip"),
            " p ",
            "cCc",
            " p ",
            'C', ADVANCED_CHIP,
            'p', "plateCopper",
            'c', item("Copper Cable"));


        shaped(item("Amplifier"),
            "  r",
            "cCc",
            "   ",
            'r', "dustRedstone",
            'c', item("Copper Cable"),
            'C', ADVANCED_CHIP);

        shaped(item("OpAmp"),
            "  r",
            "cCc",
            " c ",
            'r', "dustRedstone",
            'c', item("Copper Cable"),
            'C', ADVANCED_CHIP);

        shaped(item("Configurable summing unit"),
            " cr",
            "cCc",
            " c ",
            'r', "dustRedstone",
            'c', item("Copper Cable"),
            'C', ADVANCED_CHIP);

        shaped(item("Sample and hold"),
            " rr",
            "cCc",
            " c ",
            'r', "dustRedstone",
            'c', item("Copper Cable"),
            'C', ADVANCED_CHIP);

        shaped(item("Voltage controlled sine oscillator"),
            "rrr",
            "cCc",
            "   ",
            'r', "dustRedstone",
            'c', item("Copper Cable"),
            'C', ADVANCED_CHIP);

        shaped(item("Voltage controlled sawtooth oscillator"),
            "   ",
            "cCc",
            "rrr",
            'r', "dustRedstone",
            'c', item("Copper Cable"),
            'C', ADVANCED_CHIP);

        shaped(item("PID Regulator"),
            "rrr",
            "cCc",
            "rcr",
            'r', "dustRedstone",
            'c', item("Copper Cable"),
            'C', ADVANCED_CHIP);

        shaped(item("Lowpass filter"),
            "CdC",
            "cDc",
            " s ",
            'd', item("Dielectric"),
            'c', item("Copper Cable"),
            'C', "plateCopper",
            'D', "dustCoal",
            's', CHEAP_CHIP);
    }

    private static void recipeTransformer() {
        shaped(item("DC-DC Converter"),
            "C C",
            "III",
            'C', item("Copper Cable"),
            'I', "plateIron");

        shaped(item("Variable DC-DC Converter"),
            "CBC",
            "III",
            'C', item("Copper Cable"),
            'I', "plateIron",
            'B', CHEAP_CHIP);
    }

    private static void recipeHeatFurnace() {
        shaped(item("Stone Heat Furnace"),
            "BBB",
            "BIB",
            "BiB",
            'B', new ItemStack(Blocks.STONE),
            'i', item("Copper Thermal Cable"),
            'I', item("Combustion Chamber"));

        shaped(item("Fuel Heat Furnace"),
            "IcI",
            "mCI",
            "IiI",
            'c', item("Cheap Chip"),
            'm', item("Electrical Motor"),
            'C', new ItemStack(Items.CAULDRON),
            'I', "plateIron",
            'i', item("Copper Thermal Cable"));

        shaped(item("Thermal Heat Exchanger"),
            "STS",
            "CCC",
            "SAS",
            'S', "plateSteel",
            'T', item("Copper Thermal Cable"),
            'C', "plateCopper",
            'A', item("Advanced Machine Block"));
    }

    private static void recipeTurbine() {
        shaped(item("50V Turbine"),
            " m ",
            "HMH",
            " E ",
            'M', item("Machine Block"),
            'E', item("Low Voltage Cable"),
            'H', item("Copper Thermal Cable"),
            'm', item("Electrical Motor")

        );
        shaped(item("200V Turbine"),
            "ImI",
            "HMH",
            "IEI",
            'I', "itemRubber",
            'M', item("Advanced Machine Block"),
            'E', item("Medium Voltage Cable"),
            'H', item("Copper Thermal Cable"),
            'm', item("Advanced Electrical Motor"));
        shaped(item("50V Generator"),
            "mmm",
            "ama",
            " ME",
            'm', item("Electrical Motor"),
            'M', item("Machine Block"),
            'a', "ingotIron",
            'E', item("Low Voltage Cable"));

        shaped(item("200V Generator"),
            "mmm",
            "ama",
            " ME",
            'm', item("Advanced Electrical Motor"),
            'M', item("Advanced Machine Block"),
            'a', "plateSteel",
            'E', item("Medium Voltage Cable"));
        shaped(item("Steam Turbine"),
            " a ",
            "aAa",
            " M ",
            'a', "plateSteel",
            'A', "blockSteel",
            'M', item("Advanced Machine Block")
        );
        shaped(item("Gas Turbine"),
            "msH",
            "sSs",
            " M ",
            'm', item("Advanced Electrical Motor"),
            'H', item("Copper Thermal Cable"),
            's', "plateSteel",
            'S', "blockSteel",
            'M', item("Advanced Machine Block")
        );

        shaped(item("Simple Shaft"),
            "   ",
            "iii",
            " m ",
            'i', "ingotIron",
            'm', item("Machine Block")
        );

        shaped(item("Joint Hub"),
            " i ",
            "iii",
            " m ",
            'i', "ingotIron",
            'm', item("Machine Block")
        );

        shaped(item("Flywheel"),
            "iIi",
            "ImI",
            "iIi",
            'i', "ingotIron",
            'I', "blockIron",
            'm', item("Machine Block")
        );

        shaped(item("Tachometer"),
            "p  ",
            "iii",
            "cm ",
            'i', "ingotIron",
            'm', item("Machine Block"),
            'p', item("Electrical Probe Chip"),
            'c', item("Signal Cable")
        );

        shaped(item("Shaft Motor"),
            "imi",
            " ME",
            'i', "plateIron",
            'M', item("Advanced Machine Block"),
            'm', item("Advanced Electrical Motor"),
            'E', item("High Voltage Cable"));

        shaped(item("Radial Motor"),
            " r ",
            "rSr",
            " rM",
            'r', item("Alloy Plate"),
            'S', "blockSteel",
            'M', item("Advanced Machine Block"));

        shaped(item("Clutch"),
            "iIi",
            " c ",
            'i', "ingotIron",
            'I', "plateIron",
            'c', item("Machine Block"));

        shaped(item("Fixed Shaft"),
            "iBi",
            " c ",
            'i', "ingotIron",
            'B', "blockIron",
            'c', item("Machine Block"));

        shaped(item("Crank Shaft"),
            "  i",
            "iii",
            " m ",
            'i', "ingotIron",
            'm', item("Machine Block"));

        shaped(item("Rolling Shaft Machine"),
            "IiI",
            "IcI",
            "IiI",
            'i', "ingotIron",
            'I', "plateIron",
            'c', item("Machine Block"));

        shaped(item("Motor Cowling"),
            "ISI",
            "MAM",
            "ISI",
            'I', "plateIron",
            'S', "ingotSteel",
            'M', item("Machine Block"),
            'A', item("Advanced Machine Block"));

        shaped(item("Heavy Winding"),
            "cRc",
            "RTR",
            "cRc",
            'c', item("Copper Cable"),
            'R', "itemRubber",
            'T', item("Optimal Ferromagnetic Core"));

        shaped(item("Reinforced Shaft"),
            " s ",
            "sFs",
            "AMA",
            's', "ingotSteel",
            'F', item("Fixed Shaft"),
            'A', item("Advanced Machine Block"),
            'M', "blockSteel");

        shaped(item("Turbine Blade Set"),
            "SIS",
            "BAB",
            "SIS",
            'S', "plateSteel",
            'I', "plateIron",
            'B', item("Alloy Plate"),
            'A', item("Advanced Machine Block"));

        shaped(item("Large Generator"),
            "CMC",
            "RWR",
            "CHC",
            'C', item("Motor Cowling"),
            'H', item("Very High Voltage Cable"),
            'R', item("Reinforced Shaft"),
            'W', item("Heavy Winding"),
            'M', item("Advanced Machine Block"));

        shaped(item("Large Gas Turbine"),
            "CTC",
            "RHR",
            "MAM",
            'C', item("Motor Cowling"),
            'T', item("Turbine Blade Set"),
            'R', item("Reinforced Shaft"),
            'H', item("Heavy Winding"),
            'M', item("Copper Thermal Cable"),
            'A', item("Gas Turbine"));

        shaped(item("Large Steam Turbine"),
            "TTT",
            "RMR",
            "SAS",
            'T', item("Turbine Blade Set"),
            'R', item("Reinforced Shaft"),
            'M', item("Copper Thermal Cable"),
            'S', "plateSteel",
            'A', item("Steam Turbine"));

        shaped(item("Large Flywheel"),
            "PPP",
            "RMR",
            "PPP",
            'P', "blockLead",
            'R', item("Reinforced Shaft"),
            'M', item("Flywheel"));

        shaped(item("Iron Clutch Plate"),
            " t ",
            "tPt",
            " t ",
            't', "dustTungsten",
            'P', "plateIron");

        shaped(item("Gold Clutch Plate"),
            " t ",
            "tPt",
            " t ",
            't', "dustTungsten",
            'P', "plateGold");

        shaped(item("Copper Clutch Plate"),
            " t ",
            "tPt",
            " t ",
            't', "dustTungsten",
            'P', "plateCopper");

        shaped(item("Lead Clutch Plate"),
            " t ",
            "tPt",
            " t ",
            't', "dustTungsten",
            'P', "plateLead");

        shaped(item("Coal Clutch Plate"),
            " t ",
            "tPt",
            " t ",
            't', "dustTungsten",
            'P', item("Coal Plate"));

        shaped(item("Clutch Pin", 4),
            "s",
            "s",
            's', "ingotSteel");
    }

    private static void recipeBattery() {
        shaped(item("Cost Oriented Battery"),
            "C C",
            "PPP",
            "PPP",
            'C', item("Low Voltage Cable"),
            'P', "plateLead");

        shaped(item("Capacity Oriented Battery"),
            "PPP",
            "PBP",
            "PPP",
            'B', item("Cost Oriented Battery"),
            'P', "plateLead");

        shaped(item("Voltage Oriented Battery"),
            "PPP",
            "PBP",
            "PPP",
            'B', item("Cost Oriented Battery"),
            'P', "plateIron");

        shaped(item("Current Oriented Battery"),
            "PPP",
            "PBP",
            "PPP",
            'B', item("Cost Oriented Battery"),
            'P', "plateCopper");

        shaped(item("Life Oriented Battery"),
            "P P",
            " B ",
            "P P",
            'B', item("Cost Oriented Battery"),
            'P', "plateGold");

        shaped(item("Single-use Battery"),
            "ppp",
            "III",
            "ppp",
            'p', new ItemStack(Items.COAL, 1, 0),
            'I', "ingotCopper");

        shaped(item("Single-use Battery"),
            "ppp",
            "III",
            "ppp",
            'p', new ItemStack(Items.COAL, 1, 1),
            'I', "ingotCopper");
    }

    private static void recipeElectricalFurnace() {
        shaped(item("Electrical Furnace"),
            "III",
            "IFI",
            "ICI",
            'C', item("Low Voltage Cable"),
            'F', new ItemStack(Blocks.FURNACE),
            'I', "plateIron");
    }

    private static void recipeSixNodeMisc() {
        shaped(item("Analog Watch"),
            "crc",
            "III",
            'c', item("Iron Cable"),
            'r', "dustRedstone",
            'I', "plateIron");

        shaped(item("Digital Watch"),
            "rcr",
            "III",
            'c', item("Iron Cable"),
            'r', "dustRedstone",
            'I', "plateIron");

        shaped(item("Hub"),
            "I I",
            " c ",
            "I I",
            'c', item("Copper Cable"),
            'I', "plateIron");


        shaped(item("Energy Meter"),
            "IcI",
            "IRI",
            "IcI",
            'c', item("Copper Cable"),
            'R', CHEAP_CHIP,
            'I', "plateIron");

        shaped(item("Advanced Energy Meter"),
            " c ",
            "PRP",
            " c ",
            'c', item("Copper Cable"),
            'R', ADVANCED_CHIP,
            'P', "plateIron");

        shaped(item("Digital Display"),
            "rrr",
            "iii",
            'r', "dustRedstone",
            'i', item("Iron Cable"));

        shaped(item("Nixie Tube"),
            " g ",
            "grg",
            "iii",
            'g', "paneGlass",
            'r', "dustRedstone",
            'i', item("Iron Cable"));
    }

    private static void recipeAutoMiner() {
        shaped(item("Auto Miner"),
            "MCM",
            "BOB",
            " P ",
            'C', ADVANCED_CHIP,
            'O', item("Ore Scanner"),
            'B', item("Advanced Machine Block"),
            'M', item("Advanced Electrical Motor"),
            'P', item("Mining Pipe"));
    }

    private static void recipeWindTurbine() {
        shaped(item("Wind Turbine"),
            " I ",
            "IMI",
            " B ",
            'B', item("Machine Block"),
            'I', "plateIron",
            'M', item("Electrical Motor"));

        shaped(item("Water Turbine"),
            "  I",
            "BMI",
            "  I",
            'I', "plateIron",
            'B', item("Machine Block"),
            'M', item("Electrical Motor"));

    }

    private static void recipeFuelGenerator() {
        shaped(item("50V Fuel Generator"),
            "III",
            " BA",
            "CMC",
            'I', "plateIron",
            'B', item("Machine Block"),
            'A', item("Analogic Regulator"),
            'C', item("Low Voltage Cable"),
            'M', item("Electrical Motor"));

        shaped(item("200V Fuel Generator"),
            "III",
            " BA",
            "CMC",
            'I', "plateIron",
            'B', item("Advanced Machine Block"),
            'A', item("Analogic Regulator"),
            'C', item("Medium Voltage Cable"),
            'M', item("Advanced Electrical Motor"));
    }

    private static void recipeSolarPanel() {
        shaped(item("Small Solar Panel"),
            "III",
            "CSC",
            "III",
            'S', item("Silicon Plate"),
            'I', "plateIron",
            'C', item("Low Voltage Cable"));

        shaped(item("Small Rotating Solar Panel"),
            "ISI",
            "I I",
            'S', item("Small Solar Panel"),
            'I', "plateIron");

        shaped(item("2x3 Solar Panel"),
            "PPP",
            "PPP",
            "I I",
            'P', item("Small Solar Panel"),
            'I', "blockSteel");
        shaped(item("2x3 Rotating Solar Panel"),
            "ISI",
            "IMI",
            "I I",
            'S', item("2x3 Solar Panel"),
            'M', item("Electrical Motor"),
            'I', "plateIron");
    }

    private static void recipeThermalDissipatorPassiveAndActive() {
        shaped(
            item("Small Passive Thermal Dissipator"),
            "I I",
            "III",
            "CIC",
            'I', "plateCopper",
            'C', item("Copper Thermal Cable"));

	

        shaped(
            item("Small Active Thermal Dissipator"),
            "RMR",
            " D ",
            'D', item("Small Passive Thermal Dissipator"),
            'M', item("Electrical Motor"),
            'R', "itemRubber");

	

        shaped(
            item("200V Active Thermal Dissipator"),
            "RMR",
            " D ",
            'D', item("Small Passive Thermal Dissipator"),
            'M', item("Advanced Electrical Motor"),
            'R', "itemRubber");

    }

    private static void recipeHeatingCorp() {
        shaped(item("Small 50V Copper Heating Corp"),
            "C C",
            "CCC",
            "C C",
            'C', item("Copper Cable"));

        shaped(item("50V Copper Heating Corp"),
            "C C",
            "CCC",
            "C C",
            'C', "ingotCopper");

        shaped(item("Small 200V Copper Heating Corp"),
            "CC",
            'C', item("50V Copper Heating Corp"));

        shaped(item("200V Copper Heating Corp"),
            "CC",
            'C', item("Small 200V Copper Heating Corp"));

        shaped(item("Small 50V Iron Heating Corp"),
            "C C",
            "CCC",
            "C C", 'C', item("Iron Cable"));

        shaped(item("50V Iron Heating Corp"),
            "C C",
            "CCC",
            "C C",
            'C', "ingotIron");

        shaped(item("Small 200V Iron Heating Corp"),
            "CC",
            'C', item("50V Iron Heating Corp"));

        shaped(item("200V Iron Heating Corp"),
            "CC",
            'C', item("Small 200V Iron Heating Corp"));

        shaped(item("Small 50V Tungsten Heating Corp"),
            "C C",
            "CCC",
            "C C",
            'C', item("Tungsten Cable"));

        shaped(item("50V Tungsten Heating Corp"),
            "C C",
            "CCC",
            "C C",
            'C', "ingotTungsten");

        shaped(item("Small 200V Tungsten Heating Corp"),
            "CC",
            'C', item("50V Tungsten Heating Corp"));
        shaped(item("200V Tungsten Heating Corp"),
            "CC",
            'C', item("Small 200V Tungsten Heating Corp"));
    }

    private static void recipeRegulatorItem() {
        shaped(item("On/Off Regulator"),
            "RRR",
            " I ",
            'R', "dustRedstone",
            'I', "ingotIron");

        shaped(item("Analogic Regulator"),
            "R R",
            " C ",
            " I ",
            'R', "dustRedstone",
            'I', "ingotIron",
            'C', CHEAP_CHIP);
    }

    private static void recipeLampItem() {
        shaped(
            item("Small 50V Incandescent Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', "ingotTungsten",
            'S', item("Copper Cable"));

        shaped(item("50V Incandescent Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', "ingotTungsten",
            'S', item("Low Voltage Cable"));

        shaped(item("200V Incandescent Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', "ingotTungsten",
            'S', item("Medium Voltage Cable"));
        shaped(item("Small 50V Carbon Incandescent Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', new ItemStack(Items.COAL),
            'S', item("Copper Cable"));

        shaped(item("Small 50V Carbon Incandescent Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', new ItemStack(Items.COAL, 1, 1),
            'S', item("Copper Cable"));

        shaped(
            item("50V Carbon Incandescent Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', new ItemStack(Items.COAL),
            'S', item("Low Voltage Cable"));

        shaped(item("50V Carbon Incandescent Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', new ItemStack(Items.COAL, 1, 1),
            'S', item("Low Voltage Cable"));

        shaped(
            item("Small 50V Economic Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', item("Mercury"),
            'S', item("Copper Cable"));

        shaped(item("50V Economic Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', item("Mercury"),
            'S', item("Low Voltage Cable"));

        shaped(item("200V Economic Light Bulb", 4),
            " G ",
            "GFG",
            " S ",
            'G', "paneGlass",
            'F', item("Mercury"),
            'S', item("Medium Voltage Cable"));

        shaped(item("50V Farming Lamp", 2),
            "GGG",
            "FFF",
            "GSG",
            'G', "paneGlass",
            'F', "ingotTungsten",
            'S', item("Low Voltage Cable"));

        shaped(item("200V Farming Lamp", 2),
            "GGG",
            "FFF",
            "GSG",
            'G', "paneGlass",
            'F', "ingotTungsten",
            'S', item("Medium Voltage Cable"));

        shaped(item("50V LED Bulb", 2),
            "GGG",
            "SSS",
            " C ",
            'G', "paneGlass",
            'S', item("Silicon Ingot"),
            'C', item("Low Voltage Cable"));

        shaped(item("200V LED Bulb", 2),
            "GGG",
            "SSS",
            " C ",
            'G', "paneGlass",
            'S', item("Silicon Ingot"),
            'C', item("Medium Voltage Cable"));

        shaped(item("50V Halogen Light Bulb", 2),
            "GGG",
            "CTC",
            "GGG",
            'G', "paneGlass",
            'C', item("Low Voltage Cable"),
            'T', "ingotTungsten");

        shaped(item("200V Halogen Light Bulb", 2),
            "GGG",
            "CTC",
            "GGG",
            'G', "paneGlass",
            'C', item("Medium Voltage Cable"),
            'T', "ingotTungsten");
    }

    private static void recipeProtection() {
        shaped(item("Overvoltage Protection", 4),
            "SCD",
            'S', item("Electrical Probe Chip"),
            'C', CHEAP_CHIP,
            'D', "dustRedstone");

        shaped(item("Overheating Protection", 4),
            "SCD",
            'S', item("Thermal Probe Chip"),
            'C', CHEAP_CHIP,
            'D', "dustRedstone");

    }

    private static void recipeCombustionChamber() {
        shaped(item("Combustion Chamber"),
            " L ",
            "L L",
            " L ",
            'L', new ItemStack(Blocks.STONE));
        shaped(item("Thermal Insulation", 4),
            "WSW",
            "SWS",
            "WSW",
            'S', new ItemStack(Blocks.STONE),
            'W', new ItemStack(Blocks.WOOL));
    }

    private static void recipeFerromagneticCore() {
        shaped(item("Cheap Ferromagnetic Core"),
            "LLL",
            "L  ",
            "LLL",
            'L', "plateIron");

        shaped(item("Average Ferromagnetic Core"),
            "PCP",
            'C', item("Cheap Ferromagnetic Core"),
            'P', "plateIron");

        shaped(item("Optimal Ferromagnetic Core"),
            "P",
            "C",
            "P",
            'C', item("Average Ferromagnetic Core"),
            'P', "plateIron");
    }

    private static void recipeDust() {
        shapeless(item("Alloy Dust", 2),
            "dustIron",
            "dustIron",
            "dustCoal",
            "dustTungsten");

    }

    private static void recipeElectricalMotor() {
        shaped(item("Electrical Motor"),
            " C ",
            "III",
            "C C",
            'I', "ingotIron",
            'C', item("Low Voltage Cable"));

        shaped(item("Advanced Electrical Motor"),
            "RCR",
            "MIM",
            "CRC",
            'M', item("Advanced Magnet"),
            'I', "ingotIron",
            'R', "dustRedstone",
            'C', item("Medium Voltage Cable"));

    }

    private static void recipeSolarTracker() {
        shaped(item("Solar Tracker", 4),
            "VVV",
            "RQR",
            "III",
            'Q', new ItemStack(Items.QUARTZ),
            'V', "paneGlass",
            'R', "dustRedstone",
            'I', "plateIron");

    }

    private static void recipeMeter() {
        shaped(item("MultiMeter"),
            "RGR",
            "RER",
            "RCR",
            'G', "paneGlass",
            'C', item("Electrical Probe Chip"),
            'E', "dustRedstone",
            'R', "itemRubber");

        shaped(item("Thermometer"),
            "RGR",
            "RER",
            "RCR",
            'G', "paneGlass",
            'C', item("Thermal Probe Chip"),
            'E', "dustRedstone",
            'R', "itemRubber");

        shapeless(item("AllMeter"),
            item("MultiMeter"),
            item("Thermometer"));

        shaped(item("Wireless Analyser"),
            " S ",
            "RGR",
            "RER",
            'G', "paneGlass",
            'S', item("Signal Antenna"),
            'E', "dustRedstone",
            'R', "itemRubber");

    }

    private static void recipeElectricalDrill() {
        shaped(item("Cheap Electrical Drill"),
            "CMC",
            " T ",
            " P ",
            'T', item("Mining Pipe"),
            'C', CHEAP_CHIP,
            'M', item("Electrical Motor"),
            'P', new ItemStack(Items.IRON_PICKAXE));

        shaped(item("Average Electrical Drill"),
            "RCR",
            " D ",
            " d ", 'R', Items.REDSTONE,
            'C', CHEAP_CHIP,
            'D', item("Cheap Electrical Drill"),
            'd', "gemDiamond");

        shaped(item("Fast Electrical Drill"),
            "MCM",
            " T ",
            " P ",
            'T', item("Mining Pipe"),
            'C', ADVANCED_CHIP,
            'M', item("Advanced Electrical Motor"),
            'P', new ItemStack(Items.DIAMOND_PICKAXE));

        shaped(item("Turbo Electrical Drill"),
            "RCR",
            " F ",
            " D ",
            'R', item("Graphite Rod"),
            'C', ADVANCED_CHIP,
            'F', item("Fast Electrical Drill"),
            'D', item("Synthetic Diamond"));

        ItemStack rod = item("Graphite Rod");
        ItemStack[] bundles = {rod, item("2x Graphite Rods"), item("3x Graphite Rods"), item("4x Graphite Rods")};
        for (int rods = 2; rods <= 4; rods++) {
            shapeless(bundles[rods - 1], bundles[rods - 2], rod);
            shapeless(item("Graphite Rod", rods), bundles[rods - 1]);
        }
        shapeless(new ItemStack(Items.DIAMOND), item("Synthetic Diamond"));
    }

    private static void recipeOreScanner() {
        shaped(item("Ore Scanner"),
            "IGI",
            "RCR",
            "IGI",
            'C', CHEAP_CHIP,
            'R', "dustRedstone",
            'I', "plateIron",
            'G', "ingotGold");

    }

    private static void recipeMiningPipe() {
        shaped(item("Mining Pipe", 4),
            "A",
            "A",
            "A",
            'A', item("Alloy Ingot"));
    }

    private static void recipeRawCable() {
        shaped(item("Copper Cable", 6),
            "III",
            'I', "ingotCopper");

        shaped(item("Iron Cable", 6),
            "III",
            'I', "ingotIron");

        shaped(item("Tungsten Cable", 6),
            "III",
            'I', "ingotTungsten");

    }

    private static void recipeBatteryItem() {
        shaped(item("Portable Battery"),
            " I ",
            "IPI",
            "IPI",
            'P', "plateLead",
            'I', "plateIron");
        shapeless(
            item("Portable Battery Pack"),
            item("Portable Battery"), item("Portable Battery"), item("Portable Battery"));
    }

    private static void recipeElectricalTool() {
        shaped(item("Small Flashlight"),
            "GLG",
            "IBI",
            " I ",
            'L', item("50V Incandescent Light Bulb"),
            'B', item("Portable Battery"),
            'G', "paneGlass",
            'I', "plateIron");
        shaped(item("Improved Flashlight"),
            "GLG",
            "IBI",
            " I ",
            'L', item("50V LED Bulb"),
            'B', item("Portable Battery Pack"),
            'G', "paneGlass",
            'I', "plateIron");

        shaped(item("Portable Electrical Mining Drill"),
            " T ",
            "IBI",
            " I ",
            'T', item("Average Electrical Drill"),
            'B', item("Portable Battery"),
            'I', "plateIron");

        shaped(item("Portable Electrical Axe"),
            " T ",
            "IMI",
            "IBI",
            'T', new ItemStack(Items.IRON_AXE),
            'B', item("Portable Battery"),
            'M', item("Electrical Motor"),
            'I', "plateIron");

        shaped(item("X-Ray Scanner"),
            "PGP",
            "PCP",
            "PBP",
            'C', ADVANCED_CHIP,
            'B', item("Portable Battery"),
            'P', "ingotIron",
            'G', item("Ore Scanner"));

    }

    private static void recipeECoal() {
        shaped(new ItemStack(Eln.helmetECoal),
            "PPP",
            "PCP",
            'P', item("Coal Plate"),
            'C', ADVANCED_CHIP);
        shaped(new ItemStack(Eln.bootsECoal),
            " C ",
            "P P",
            "P P",
            'P', item("Coal Plate"),
            'C', ADVANCED_CHIP);

        shaped(new ItemStack(Eln.plateECoal),
            "P P",
            "PCP",
            "PPP",
            'P', item("Coal Plate"),
            'C', ADVANCED_CHIP);

        shaped(new ItemStack(Eln.legsECoal),
            "PPP",
            "PCP",
            "P P",
            'P', item("Coal Plate"),
            'C', ADVANCED_CHIP);

    }

    private static void recipePortableCapacitor() {
        shaped(item("Portable Condensator"),
            "RcR",
            "wCw",
            "RcR",
            'C', "dustRedstone",
            'R', "itemRubber",
            'w', item("Copper Cable"),
            'c', "plateCopper");

        shapeless(item("Portable Condensator Pack"),
            item("Portable Condensator"),
            item("Portable Condensator"),
            item("Portable Condensator"));
    }

    private static void recipeMiscItem() {
        shaped(item("Cheap Chip"),
            " R ",
            "RSR",
            " R ",
            'S', item("Silicon Ingot"),
            'R', "dustRedstone");
        shaped(item("Advanced Chip"),
            "LRL",
            "RCR",
            "LRL",
            'C', CHEAP_CHIP,
            'L', item("Silicon Ingot"),
            'R', "dustRedstone");

        shaped(item("Machine Block"),
            "LLL",
            "LcL",
            "LLL",
            'L', "plateIron",
            'c', item("Copper Cable"));

        shaped(item("Advanced Machine Block"),
            " C ",
            "CcC",
            " C ",
            'C', item("Alloy Plate"),
            'c', item("Copper Cable"));

        shaped(item("Electrical Probe Chip"),
            " R ",
            "RCR",
            " R ",
            'C', item("High Voltage Cable"),
            'R', "dustRedstone");

        shaped(item("Thermal Probe Chip"),
            " C ",
            "RIR",
            " C ",
            'I', "ingotIron",
            'C', "ingotCopper",
            'R', "dustRedstone");

        shaped(item("Signal Antenna"),
            "c",
            "c",
            'c', item("Iron Cable"));

        shaped(item("Machine Booster"),
            "m",
            "c",
            "m",
            'm', item("Electrical Motor"),
            'c', ADVANCED_CHIP);

        shaped(item("Wrench"),
            " c ",
            "cc ",
            "  c",
            'c', "ingotIron");

        shaped(item("Player Filter"),
            " g",
            "gc",
            " g",
            'g', "paneGlass",
            'c', new ItemStack(Items.DYE, 1, 2));

        shaped(item("Monster Filter"),
            " g",
            "gc",
            " g",
            'g', "paneGlass",
            'c', new ItemStack(Items.DYE, 1, 1));

    }

    private static void recipeFuelBurnerItem() {
        shaped(item("Small Fuel Burner"),
            "   ",
            " Cc",
            "   ",
            'C', item("Combustion Chamber"),
            'c', item("Copper Thermal Cable"));

        shaped(item("Medium Fuel Burner"),
            "   ",
            " Cc",
            " C ",
            'C', item("Combustion Chamber"),
            'c', item("Copper Thermal Cable"));

        shaped(item("Big Fuel Burner"),
            "   ",
            "CCc",
            "CC ",
            'C', item("Combustion Chamber"),
            'c', item("Copper Thermal Cable"));
    }

    private static void recipeElectricalSensor() {
        shaped(item("Voltage Probe"),
            "SC",
            'S', item("Electrical Probe Chip"),
            'C', item("Signal Cable"));

        shaped(item("Electrical Probe"),
            "SCS",
            'S', item("Electrical Probe Chip"),
            'C', item("Signal Cable"));

    }

    private static void recipeThermalSensor() {
        shaped(item("Thermal Probe"),
            "SCS",
            'S', item("Thermal Probe Chip"),
            'C', item("Signal Cable"));

        shaped(item("Temperature Probe"),
            "SC",
            'S', item("Thermal Probe Chip"),
            'C', item("Signal Cable"));

    }

    private static void recipeTransporter() {
        shaped(item("Experimental Transporter"),
            "RMR",
            "RMR",
            " R ",
            'M', item("Advanced Machine Block"),
            'R', ADVANCED_CHIP);
    }

    private static void recipeTurret() {
        shaped(item("800V Defence Turret"),
            " R ",
            "CMC",
            " c ",
            'M', item("Advanced Machine Block"),
            'C', ADVANCED_CHIP,
            'c', item("High Voltage Cable"),
            'R', new ItemStack(Blocks.REDSTONE_BLOCK));

    }

    private static void recipeMachine() {
        shaped(item("50V Macerator"),
            "IRI",
            "FMF",
            "IcI",
            'M', item("Machine Block"),
            'c', item("Electrical Motor"),
            'F', new ItemStack(Items.FLINT),
            'I', "plateIron",
            'R', "dustRedstone");
        shaped(item("200V Macerator"),
            "ICI",
            "DMD",
            "IcI",
            'M', item("Advanced Machine Block"),
            'C', ADVANCED_CHIP,
            'c', item("Advanced Electrical Motor"),
            'D', "gemDiamond",
            'I', item("Alloy Ingot"));

        shaped(item("50V Compressor"),
            "IRI",
            "FMF",
            "IcI",
            'M', item("Machine Block"),
            'c', item("Electrical Motor"),
            'F', "plateIron",
            'I', "plateIron",
            'R', "dustRedstone");
        shaped(item("200V Compressor"),
            "ICI",
            "DMD",
            "IcI",
            'M', item("Advanced Machine Block"),
            'C', ADVANCED_CHIP,
            'c', item("Advanced Electrical Motor"),
            'D', item("Alloy Plate"),
            'I', item("Alloy Ingot"));

        shaped(item("50V Plate Machine"),
            "IRI",
            "IMI",
            "IcI",
            'M', item("Machine Block"),
            'c', item("Electrical Motor"),
            'I', "plateIron",
            'R', "dustRedstone");

        shaped(item("200V Plate Machine"),
            "DCD",
            "DMD",
            "DcD",
            'M', item("Advanced Machine Block"),
            'C', ADVANCED_CHIP,
            'c', item("Advanced Electrical Motor"),
            'D', item("Alloy Plate"));

        shaped(item("50V Magnetizer"),
            "IRI",
            "cMc",
            "III",
            'M', item("Machine Block"),
            'c', item("Electrical Motor"),
            'I', "plateIron",
            'R', "dustRedstone");

        shaped(item("200V Magnetizer"),
            "ICI",
            "cMc",
            "III",
            'M', item("Advanced Machine Block"),
            'C', ADVANCED_CHIP,
            'c', item("Advanced Electrical Motor"),
            'I', item("Alloy Ingot"));

        shaped(item("Arc Furnace"),
            "ICI",
            "DMD",
            "IcI",
            'M', item("Advanced Machine Block"),
            'C', item("3x Graphite Rods"),
            'c', item("Synthetic Diamond"),
            'D', "plateGold",
            'I', item("Alloy Ingot"));
    }

    private static void recipeElectricalGate() {
        shapeless(item("Electrical Timer"),
            new ItemStack(Items.REPEATER),
            CHEAP_CHIP);

        shaped(item("Signal Processor"),
            "IcI",
            "cCc",
            "IcI",
            'I', "ingotIron",
            'c', item("Signal Cable"),
            'C', CHEAP_CHIP);
    }

    private static void recipeElectricalRedstone() {
        shaped(item("Redstone-to-Voltage Converter"),
            "TCS",
            'S', item("Signal Cable"),
            'C', CHEAP_CHIP,
            'T', new ItemStack(Blocks.REDSTONE_TORCH));

        shaped(item("Voltage-to-Redstone Converter"),
            "CTR",
            'R', "dustRedstone",
            'C', CHEAP_CHIP,
            'T', new ItemStack(Blocks.REDSTONE_TORCH));

    }

    private static void recipeElectricalEnvironmentalSensor() {
        shapeless(item("Electrical Daylight Sensor"),
            new ItemStack(Blocks.DAYLIGHT_DETECTOR),
            item("Redstone-to-Voltage Converter"));

        shapeless(item("Electrical Light Sensor"),
            new ItemStack(Blocks.DAYLIGHT_DETECTOR),
            new ItemStack(Items.QUARTZ),
            item("Redstone-to-Voltage Converter"));

        shaped(item("Electrical Weather Sensor"),
            " r ",
            "rRr",
            " r ",
            'R', "dustRedstone",
            'r', "itemRubber");

        shaped(item("Electrical Anemometer Sensor"),
            " I ",
            " R ",
            "I I",
            'R', "dustRedstone",
            'I', "ingotIron");

        shaped(item("Electrical Entity Sensor"),
            " G ",
            "GRG",
            " G ",
            'G', "paneGlass",
            'R', "dustRedstone");

        shaped(item("Electrical Fire Detector"),
            "cbr",
            "p p",
            "r r",
            'c', item("Signal Cable"),
            'b', CHEAP_CHIP,
            'r', "itemRubber",
            'p', "plateCopper");

        shaped(item("Electrical Fire Buzzer"),
            "rar",
            "p p",
            "r r",
            'a', ADVANCED_CHIP,
            'r', "itemRubber",
            'p', "plateCopper");

        shapeless(item("Scanner"),
            new ItemStack(Items.COMPARATOR),
            ADVANCED_CHIP);

        shaped(item("Humidity Sensor"),
            " r ",
            "rRr",
            " s ",
            'r', "itemRubber",
            'R', "dustRedstone",
            's', "string");

        shaped(item("Thermometer Sensor"),
            " q ",
            "rRr",
            " r ",
            'q', "gemQuartz",
            'R', "dustRedstone",
            'r', "itemRubber");
    }

    private static void recipeElectricalVuMeter() {
        for (int idx = 0; idx < 4; idx++) {
            shaped(item("Analog vuMeter"),
                "WWW",
                "RIr",
                "WSW",
                'W', new ItemStack(Blocks.PLANKS, 1, idx),
                'R', "dustRedstone",
                'I', "ingotIron",
                'r', new ItemStack(Items.DYE, 1, 1),
                'S', item("Signal Cable"));
        }
        for (int idx = 0; idx < 4; idx++) {
            shaped(item("LED vuMeter"),
                " W ",
                "WTW",
                " S ",
                'W', new ItemStack(Blocks.PLANKS, 1, idx),
                'T', new ItemStack(Blocks.REDSTONE_TORCH),
                'S', item("Signal Cable"));
        }

        shaped(item("Multicolor LED vuMeter"),
            " W ",
            "WRW",
            " S ",
            'W', "plankWood",
            'R', "dustRedstone",
            'S', item("Signal Cable"));
    }

    private static void recipeElectricalBreaker() {

        shaped(item("Electrical Breaker"),
            "crC",
            'c', item("Overvoltage Protection"),
            'C', item("Overheating Protection"),
            'r', item("High Voltage Relay"));

    }

    private static void recipeFuses() {

        shaped(item("Electrical Fuse Holder"),
            "i",
            " ",
            "i",
            'i', "ingotIron");

        shaped(item("Lead Fuse for low voltage cables", 4),
            "rcr",
            'r', "itemRubber",
            'c', item("Low Voltage Cable"));

        shaped(item("Lead Fuse for medium voltage cables", 4),
            "rcr",
            'r', "itemRubber",
            'c', item("Medium Voltage Cable"));

        shaped(item("Lead Fuse for high voltage cables", 4),
            "rcr",
            'r', "itemRubber",
            'c', item("High Voltage Cable"));

        shaped(item("Lead Fuse for very high voltage cables", 4),
            "rcr",
            'r', "itemRubber",
            'c', item("Very High Voltage Cable"));

    }

    private static void recipeElectricalGateSource() {
        shaped(item("Signal Trimmer"),
            "RsR",
            "rRr",
            " c ",
            'c', item("Signal Cable"),
            'r', "itemRubber",
            's', new ItemStack(Items.STICK),
            'R', "dustRedstone");

        shaped(item("Signal Switch", 3),
            " r ",
            "rRr",
            " c ",
            'c', item("Signal Cable"),
            'r', "itemRubber",
            'R', "dustRedstone");

        shaped(item("Signal Button", 3),
            " R ",
            "rRr",
            " c ",
            'c', item("Signal Cable"),
            'r', "itemRubber",
            'R', "dustRedstone");

        shaped(item("Wireless Switch", 3),
            " a ",
            "rCr",
            " r ",
            'C', CHEAP_CHIP,
            'a', item("Signal Antenna"),
            'r', "itemRubber");

        shaped(item("Wireless Button", 3),
            " a ",
            "rCr",
            " R ",
            'C', CHEAP_CHIP,
            'a', item("Signal Antenna"),
            'r', "itemRubber",
            'R', "dustRedstone");
    }

    private static void recipeElectricalDataLogger() {
        shaped(item("Data Logger"),
            "RRR",
            "RGR",
            "RCR",
            'R', "itemRubber",
            'C', CHEAP_CHIP,
            'G', "paneGlass");

        shaped(item("Modern Data Logger"),
            "RRR",
            "RGR",
            "RCR",
            'R', "itemRubber",
            'C', ADVANCED_CHIP,
            'G', "paneGlass");

        shaped(item("Industrial Data Logger"),
            "RRR",
            "GGG",
            "RCR",
            'R', "itemRubber",
            'C', ADVANCED_CHIP,
            'G', "paneGlass");
    }

    private static void recipeElectricalAlarm() {
        shaped(item("Nuclear Alarm"),
            "ITI",
            "IMI",
            "IcI",
            'c', item("Signal Cable"),
            'T', new ItemStack(Blocks.REDSTONE_TORCH),
            'I', "plateIron",
            'M', new ItemStack(Blocks.NOTEBLOCK));
        shaped(item("Standard Alarm"),
            "MTM",
            "IcI",
            "III",
            'c', item("Signal Cable"),
            'T', new ItemStack(Blocks.REDSTONE_TORCH),
            'I', "plateIron",
            'M', new ItemStack(Blocks.NOTEBLOCK));

    }

    private static void recipeElectricalAntenna() {
        shaped(item("Low Power Transmitter Antenna"),
            "R i",
            "CI ",
            "R i",
            'C', CHEAP_CHIP,
            'i', "ingotIron",
            'I', "plateIron",
            'R', "dustRedstone");
        shaped(item("Low Power Receiver Antenna"),
            "i  ",
            " IC",
            "i  ",
            'C', CHEAP_CHIP,
            'I', "plateIron",
            'i', "ingotIron");
        shaped(item("Medium Power Transmitter Antenna"),
            "c I",
            "CI ",
            "c I",
            'C', ADVANCED_CHIP,
            'c', CHEAP_CHIP,
            'I', "plateIron");
        shaped(item("Medium Power Receiver Antenna"),
            "I  ",
            " IC",
            "I  ",
            'C', ADVANCED_CHIP,
            'I', "plateIron");

        shaped(item("High Power Transmitter Antenna"),
            "C I",
            "CI ",
            "C I",
            'C', ADVANCED_CHIP,
            'I', "plateIron");
        shaped(item("High Power Receiver Antenna"),
            "I D",
            " IC",
            "I D",
            'C', ADVANCED_CHIP,
            'I', "plateIron",
            'D', "gemDiamond");

    }

    private static void recipeBatteryCharger() {
        shaped(item("Weak 50V Battery Charger"),
            "RIR",
            "III",
            "RcR",
            'c', item("Low Voltage Cable"),
            'I', "ingotIron",
            'R', "dustRedstone");
        shaped(item("50V Battery Charger"),
            "RIR",
            "ICI",
            "RcR",
            'C', CHEAP_CHIP,
            'c', item("Low Voltage Cable"),
            'I', "ingotIron",
            'R', "dustRedstone");

        shaped(item("200V Battery Charger"),
            "RIR",
            "ICI",
            "RcR",
            'C', ADVANCED_CHIP,
            'c', item("Medium Voltage Cable"),
            'I', "ingotIron",
            'R', "dustRedstone");

    }

    private static void recipeEggIncubator() {
        shaped(item("50V Egg Incubator"),
            "IGG",
            "E G",
            "CII",
            'C', CHEAP_CHIP,
            'E', item("Small 50V Tungsten Heating Corp"),
            'I', "ingotIron",
            'G', "paneGlass");

    }

    private static void recipeEnergyConverter() {
        if (Config.elnToOtherEnergyConverterEnable) {
            shaped(new ItemStack(ModBlock.converterLV),
                "III",
                "cCR",
                "III",
                'C', CHEAP_CHIP,
                'c', item("Low Voltage Cable"),
                'I', "ingotIron",
                'R', "ingotCopper");

            shaped(new ItemStack(ModBlock.converterMV),
                "III",
                "cCR",
                "III",
                'C', CHEAP_CHIP,
                'c', item("Medium Voltage Cable"),
                'I', "ingotIron",
                'R', "ingotTungsten");

            shaped(new ItemStack(ModBlock.converterHV),
                "III",
                "cCR",
                "III",
                'C', ADVANCED_CHIP,
                'c', item("High Voltage Cable"),
                'I', "ingotIron",
                'R', "ingotGold");

        }
    }

    private static void recipeUtilityPole() {
        shaped(item("Utility Pole"),
            "WWW",
            "IWI",
            " W ",
            'W', "logWood",
            'I', "ingotSteel");

        shaped(item("Downlink"),
            "H H",
            "PMP",
            "PPP",
            'P', "itemRubber",
            'M', item("Machine Block"),
            'H', item("High Voltage Cable"));

        shaped(item("Grid Transformer"),
            "H H",
            "CTC",
            "SMS",
            'H', item("High Voltage Cable"),
            'C', item("Optimal Ferromagnetic Core"),
            'T', item("DC-DC Converter"),
            'S', "ingotSteel",
            'M', item("Advanced Machine Block"));

        shaped(item("Utility Pole w/DC-DC Converter"),
            "HHH",
            " TC",
            " PH",
            'P', item("Utility Pole"),
            'H', item("High Voltage Cable"),
            'C', item("Optimal Ferromagnetic Core"),
            'T', item("DC-DC Converter"));

        shaped(item("Grid Switch"),
            "AGA",
            "MRM",
            "AGA",
            'A', "ingotSteel",
            'G', "plateGold",
            'M', item("Advanced Electrical Motor"),
            'R', "itemRubber");
    }

    /** What the 1.7.10 mod left without a recipe. */
    private static void recipeNewParts() {
        shaped(item("Signal 20H Inductor"),
            " P ",
            "cIc",
            " c ",
            'P', "plateIron",
            'c', item("Copper Cable"),
            'I', item("Cheap Ferromagnetic Core"));

        shapeless(item("Signal Switch with LED"),
            item("Signal Switch"),
            "dustGlowstone");

        shaped(item("Voltage controlled amplifier"),
            " c ",
            "cAc",
            " s ",
            'c', item("Copper Cable"),
            'A', item("Amplifier"),
            's', item("Signal Cable"));

        shaped(item("Casing", 8),
            "ppp",
            "p p",
            "ppp",
            'p', "plateIron");

        for (EnumDyeColor colour : EnumDyeColor.values()) {
            shaped(item(BRUSHES[colour.getDyeDamage()] + " Brush"),
                "W",
                "D",
                "S",
                'W', new ItemStack(Blocks.WOOL, 1, OreDictionary.WILDCARD_VALUE),
                'D', new ItemStack(Items.DYE, 1, colour.getDyeDamage()),
                'S', "stickWood");
        }

        shapeless(item("Tutorial Sign"),
            Items.SIGN,
            "dustGlowstone");
    }
}
