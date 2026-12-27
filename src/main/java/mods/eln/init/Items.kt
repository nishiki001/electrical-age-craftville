package mods.eln.init

import mods.eln.item.DielectricItem
import mods.eln.sixnode.electricaldatalogger.DataLogsPrintDescriptor
import mods.eln.mechanical.ClutchPinItem
import mods.eln.mechanical.ClutchPlateItem
import mods.eln.Eln
import mods.eln.item.CaseItemDescriptor
import mods.eln.item.EntitySensorFilterDescriptor
import mods.eln.item.MachineBoosterDescriptor
import mods.eln.item.ThermalIsolatorElement
import net.minecraft.entity.monster.IMob
import net.minecraft.entity.player.EntityPlayer
import mods.eln.generic.GenericItemUsingDamageDescriptor
import mods.eln.generic.GenericItemUsingDamageDescriptorWithComment
import mods.eln.init.Config
import mods.eln.item.*
import mods.eln.item.electricalitem.*
import mods.eln.item.regulator.RegulatorAnalogDescriptor
import mods.eln.item.regulator.RegulatorOnOffDescriptor
import mods.eln.sixnode.lampsocket.LampSocketType
import mods.eln.sixnode.wirelesssignal.WirelessSignalAnalyserItemDescriptor
import net.minecraft.init.Blocks
import net.minecraft.init.Items as McItems
import net.minecraft.item.ItemStack
import net.minecraftforge.oredict.OreDictionary

/**
 * Central registry for shared items in Electrical Age.
 * These are damage-based items that share a single Item instance.
 */
object Items {
    private val ores = LinkedHashMap<String, GenericItemUsingDamageDescriptor>()
    // Multi-meter, thermometer, all-meter descriptors
    lateinit var multiMeterElement: GenericItemUsingDamageDescriptor

    lateinit var thermometerElement: GenericItemUsingDamageDescriptor

    lateinit var allMeterElement: GenericItemUsingDamageDescriptor

    // Tree resin item

    /**
     * Initialize shared items. Must be called during preInit after sharedItem is created.
     */
    @JvmStatic
    fun init() {
        val sharedItem = Eln.sharedItem
        val sharedItemStackOne = Eln.sharedItemStackOne

        // MultiMeter (id=14, subId=0)
        multiMeterElement = GenericItemUsingDamageDescriptor("MultiMeter")
        sharedItem.addElement(0 + (14 shl 6), multiMeterElement)

        // Thermometer (id=14, subId=1)
        thermometerElement = GenericItemUsingDamageDescriptor("Thermometer")
        sharedItem.addElement(1 + (14 shl 6), thermometerElement)

        // AllMeter (id=14, subId=2)
        allMeterElement = GenericItemUsingDamageDescriptor("AllMeter")
        sharedItem.addElement(2 + (14 shl 6), allMeterElement)

        // Wireless Analyser (id=122, subId=8)
        val wirelessAnalyser = WirelessSignalAnalyserItemDescriptor("Wireless Analyser")
        sharedItem.addElement(8 + (122 shl 6), wirelessAnalyser)

        registerHeatingCorp(sharedItem)
        registerRegulatorItem(sharedItem)
        registerLampItems(sharedItem)
        registerProtection(sharedItem)
        registerCombustionChamber(sharedItem)
        registerFerromagneticCore(sharedItem)
        registerIngot(sharedItem)
        registerDust(sharedItem)
        registerElectricalMotor(sharedItem)
        registerSolarTracker(sharedItem)
        registerRawCable(sharedItem)
        registerMiscItem(sharedItem)
        registerBrush(sharedItem)
        registerPlate(sharedItem)
        registerMagnet(sharedItem)
        registerFuses(sharedItem)
        registerElectricalDrill(sharedItem) // id 15
        registerOreScanner(sharedItem) // id 16
        registerMiningPipe(sharedItem) // id 17
        registerMechanicalParts(sharedItem)
        
        registerElectricalTool(sharedItemStackOne)
        registerPortableItem(sharedItemStackOne)
        registerFuelBurnerItem(sharedItemStackOne)

        registerArmor()
        registerTool()
    }

    private fun registerArmor() {
        // Armor is handled in Eln.kt/ElnContent.kt usually, 
    }

    private fun registerTool() {
        // Same as armor.
    }

    /** Names that other mods may share. Items have no number before they are registered, so this comes after that. */
    @JvmStatic
    fun registerOres() {
        ores.forEach { (name, item) -> OreDictionary.registerOre(name, item.newItemStack()) }
    }

    private fun registerPlate(sharedItem: mods.eln.generic.SharedItem) {
        val id = 12
        
        val siliconPlate = GenericItemUsingDamageDescriptorWithComment("Silicon Plate", arrayOf())
        sharedItem.addElement(4 + (id shl 6), siliconPlate)

        val alloyPlate = GenericItemUsingDamageDescriptorWithComment("Alloy Plate", arrayOf())
        sharedItem.addElement(5 + (id shl 6), alloyPlate)

        val coalPlate = GenericItemUsingDamageDescriptorWithComment("Coal Plate", arrayOf())
        sharedItem.addElement(6 + (id shl 6), coalPlate)
        
    }

    private fun registerMagnet(sharedItem: mods.eln.generic.SharedItem) {
        val id = 13
        sharedItem.addElement(0 + (id shl 6), GenericItemUsingDamageDescriptor("Basic Magnet"))
        sharedItem.addElement(1 + (id shl 6), GenericItemUsingDamageDescriptor("Advanced Magnet"))
    }

    private fun registerFuses(sharedItem: mods.eln.generic.SharedItem) {
        val id = 98 // From Eln_old.java registerElectricalManager(98)
        
        val breakerObj = Eln.obj.getObj("ElectricalFuse")
        
        sharedItem.addElement(7 + (id shl 6), mods.eln.item.ElectricalFuseDescriptor("Lead Fuse for low voltage cables", Descriptors.lowVoltageCableDescriptor, breakerObj).apply({ setDefaultIcon("lowvoltageleadfuse") }))
        sharedItem.addElement(8 + (id shl 6), mods.eln.item.ElectricalFuseDescriptor("Lead Fuse for medium voltage cables", Descriptors.mediumVoltageCableDescriptor, breakerObj).apply { setDefaultIcon("mediumvoltageleadfuse") })
        sharedItem.addElement(9 + (id shl 6), mods.eln.item.ElectricalFuseDescriptor("Lead Fuse for high voltage cables", Descriptors.highVoltageCableDescriptor, breakerObj).apply { setDefaultIcon("highvoltageleadfuse") })
        sharedItem.addElement(10 + (id shl 6), mods.eln.item.ElectricalFuseDescriptor("Lead Fuse for very high voltage cables", Descriptors.veryHighVoltageCableDescriptor, breakerObj).apply { setDefaultIcon("veryhighvoltageleadfuse") })
        
        val blownFuse = mods.eln.item.ElectricalFuseDescriptor("Blown Lead Fuse", null, breakerObj)
        blownFuse.setDefaultIcon("blownelectricalfuse")
        mods.eln.item.ElectricalFuseDescriptor.BlownFuse = blownFuse
        sharedItem.addElement(11 + (id shl 6), blownFuse)
    }

    private fun registerHeatingCorp(sharedItem: mods.eln.generic.SharedItem) {
        val id = 1
        val lv = Cable.LVU
        val mv = Cable.MVU
        
        // Copper Heating Corps
        sharedItem.addElement(0 + (id shl 6), HeatingCorpElement("Small 50V Copper Heating Corp", lv, 150.0, 190.0, Descriptors.lowVoltageCableDescriptor))
        sharedItem.addElement(1 + (id shl 6), HeatingCorpElement("50V Copper Heating Corp", lv, 250.0, 320.0, Descriptors.lowVoltageCableDescriptor))
        sharedItem.addElement(2 + (id shl 6), HeatingCorpElement("Small 200V Copper Heating Corp", mv, 400.0, 500.0, Descriptors.mediumVoltageCableDescriptor))
        sharedItem.addElement(3 + (id shl 6), HeatingCorpElement("200V Copper Heating Corp", mv, 600.0, 750.0, Descriptors.mediumVoltageCableDescriptor))
        
        // Iron Heating Corps
        sharedItem.addElement(4 + (id shl 6), HeatingCorpElement("Small 50V Iron Heating Corp", lv, 100.0, 130.0, Descriptors.lowVoltageCableDescriptor))
        sharedItem.addElement(5 + (id shl 6), HeatingCorpElement("50V Iron Heating Corp", lv, 180.0, 230.0, Descriptors.lowVoltageCableDescriptor))
        sharedItem.addElement(6 + (id shl 6), HeatingCorpElement("Small 200V Iron Heating Corp", mv, 250.0, 320.0, Descriptors.mediumVoltageCableDescriptor))
        sharedItem.addElement(7 + (id shl 6), HeatingCorpElement("200V Iron Heating Corp", mv, 400.0, 500.0, Descriptors.mediumVoltageCableDescriptor))

        // Tungsten Heating Corps
        sharedItem.addElement(8 + (id shl 6), HeatingCorpElement("Small 50V Tungsten Heating Corp", lv, 300.0, 380.0, Descriptors.lowVoltageCableDescriptor))
        sharedItem.addElement(9 + (id shl 6), HeatingCorpElement("50V Tungsten Heating Corp", lv, 500.0, 640.0, Descriptors.lowVoltageCableDescriptor))
        sharedItem.addElement(10 + (id shl 6), HeatingCorpElement("Small 200V Tungsten Heating Corp", mv, 800.0, 1000.0, Descriptors.mediumVoltageCableDescriptor))
        sharedItem.addElement(11 + (id shl 6), HeatingCorpElement("200V Tungsten Heating Corp", mv, 1200.0, 1500.0, Descriptors.mediumVoltageCableDescriptor))
    }

    private fun registerElectricalMotor(sharedItem: mods.eln.generic.SharedItem) {
        val id = 10
        sharedItem.addElement(0 + (id shl 6), GenericItemUsingDamageDescriptorWithComment("Electrical Motor", arrayOf()))
        sharedItem.addElement(1 + (id shl 6), GenericItemUsingDamageDescriptorWithComment("Advanced Electrical Motor", arrayOf()))
    }

    /** What the bigger shaft machines and the arc furnace are made of, and what wears out in a clutch. */
    private fun registerMechanicalParts(sharedItem: mods.eln.generic.SharedItem) {
        val id = 20
        listOf(
            "Motor Cowling", "Reinforced Shaft", "Heavy Winding", "Turbine Blade Set",
            "Graphite Rod", "2x Graphite Rods", "3x Graphite Rods", "4x Graphite Rods", "Synthetic Diamond"
        ).forEachIndexed { subId, name -> sharedItem.addElement(subId + (id shl 6), GenericItemUsingDamageDescriptor(name)) }
        fun plate(subId: Int, metal: String, grip: ClosedFloatingPointRange<Float>, slip: ClosedFloatingPointRange<Float>, wear: Float, explodes: Boolean = false) =
            sharedItem.addElement(subId + (id shl 6), ClutchPlateItem("$metal Clutch Plate", grip.endInclusive, grip.start, slip.endInclusive, slip.start, wear, explodes))
        plate(16, "Iron", 640f..5120f, 160f..640f, 0.0001f)
        plate(17, "Gold", 2048f..10240f, 512f..1024f, 0.001f)
        plate(18, "Copper", 4096f..8192f, 512f..1024f, 0.0003f)
        plate(19, "Lead", 1024f..15360f, 768f..1536f, 0.0015f)
        plate(20, "Coal", 128f..1024f, 32f..128f, 0.1f, explodes = true)
        sharedItem.addElement(21 + (id shl 6), ClutchPinItem("Clutch Pin"))
    }

    private fun registerFerromagneticCore(sharedItem: mods.eln.generic.SharedItem) {
        val id = 7
        val obj = Eln.obj.getObj("feromagneticcorea")
        sharedItem.addElement(0 + (id shl 6), FerromagneticCoreDescriptor("Cheap Ferromagnetic Core", obj, 10.0))
        sharedItem.addElement(1 + (id shl 6), FerromagneticCoreDescriptor("Average Ferromagnetic Core", obj, 4.0))
        sharedItem.addElement(2 + (id shl 6), FerromagneticCoreDescriptor("Optimal Ferromagnetic Core", obj, 1.0))
    }

    private fun registerCombustionChamber(sharedItem: mods.eln.generic.SharedItem) {
        val id = 6
        sharedItem.addElement(0 + (id shl 6), CombustionChamber("Combustion Chamber"))
    }

    private fun registerSolarTracker(sharedItem: mods.eln.generic.SharedItem) {
        val id = 11
        sharedItem.addElement(0 + (id shl 6), SolarTrackerDescriptor("Solar Tracker"))
    }

    private fun registerIngot(sharedItem: mods.eln.generic.SharedItem) {
        val id = 8
        
        val tungstenIngot = GenericItemUsingDamageDescriptorWithComment("Tungsten Ingot", arrayOf())
        sharedItem.addElement(5 + (id shl 6), tungstenIngot)
        ores["ingotTungsten"] = tungstenIngot

        val siliconIngot = GenericItemUsingDamageDescriptorWithComment("Silicon Ingot", arrayOf())
        sharedItem.addElement(7 + (id shl 6), siliconIngot)

        val alloyIngot = GenericItemUsingDamageDescriptorWithComment("Alloy Ingot", arrayOf())
        sharedItem.addElement(8 + (id shl 6), alloyIngot)

    }

    private fun registerDust(sharedItem: mods.eln.generic.SharedItem) {
        val id = 9
        
        val tungstenDust = GenericItemUsingDamageDescriptorWithComment("Tungsten Dust", arrayOf())
        sharedItem.addElement(6 + (id shl 6), tungstenDust)
        ores["dustTungsten"] = tungstenDust

        val siliconDust = GenericItemUsingDamageDescriptorWithComment("Silicon Dust", arrayOf())
        sharedItem.addElement(10 + (id shl 6), siliconDust)

        val alloyDust = GenericItemUsingDamageDescriptorWithComment("Alloy Dust", arrayOf())
        sharedItem.addElement(11 + (id shl 6), alloyDust)

        val cinnabarDust = GenericItemUsingDamageDescriptorWithComment("Cinnabar Dust", arrayOf())
        sharedItem.addElement(12 + (id shl 6), cinnabarDust)
        ores["dustCinnabar"] = cinnabarDust
    }

    private fun registerElectricalDrill(sharedItem: mods.eln.generic.SharedItem) {
        val id = 15
        sharedItem.addElement(0 + (id shl 6), ElectricalDrillDescriptor("Cheap Electrical Drill", 8.0, 4000.0))
        sharedItem.addElement(1 + (id shl 6), ElectricalDrillDescriptor("Average Electrical Drill", 5.0, 5000.0))
        sharedItem.addElement(2 + (id shl 6), ElectricalDrillDescriptor("Fast Electrical Drill", 3.0, 6000.0))
        sharedItem.addElement(3 + (id shl 6), ElectricalDrillDescriptor("Turbo Electrical Drill", 1.0, 10000.0))
    }

    private fun registerOreScanner(sharedItem: mods.eln.generic.SharedItem) {
        val id = 16
        sharedItem.addElement(0 + (id shl 6), OreScanner("Ore Scanner"))
    }

    private fun registerMiningPipe(sharedItem: mods.eln.generic.SharedItem) {
        val id = 17
        Eln.miningPipeDescriptor = MiningPipeDescriptor("Mining Pipe")
        Eln.miningPipeDescriptor.setDefaultIcon("miningpipe")
        sharedItem.addElement(0 + (id shl 6), Eln.miningPipeDescriptor)
    }

    private fun registerRawCable(sharedItem: mods.eln.generic.SharedItem) {
        val id = 65
        val copperCable = CopperCableDescriptor("Copper Cable")
        sharedItem.addElement(0 + (id shl 6), copperCable)
        
        val ironCable = GenericItemUsingDamageDescriptor("Iron Cable")
        sharedItem.addElement(1 + (id shl 6), ironCable)
        
        val tungstenCable = GenericItemUsingDamageDescriptor("Tungsten Cable")
        sharedItem.addElement(2 + (id shl 6), tungstenCable)
    }

    private fun registerElectricalTool(sharedItem: mods.eln.generic.SharedItem) {
        val id = 121
        sharedItem.addElement(0 + (id shl 6), ElectricalLampItem("Small Flashlight", 10, 6, 20.0, 12, 8, 50.0, 6000.0, 100.0))
        sharedItem.addElement(1 + (id shl 6), ElectricalLampItem("Improved Flashlight", 15, 8, 20.0, 15, 12, 50.0, 24000.0, 400.0))
        sharedItem.addElement(8 + (id shl 6), ElectricalPickaxe("Portable Electrical Mining Drill", 8f, 3f, 40000.0, 200.0, 800.0))
        sharedItem.addElement(12 + (id shl 6), ElectricalAxe("Portable Electrical Axe", 8f, 3f, 40000.0, 200.0, 800.0))
    }

    private fun registerPortableItem(sharedItem: mods.eln.generic.SharedItem) {
        val id = 122
        sharedItem.addElement(0 + (id shl 6), BatteryItem("Portable Battery", 20000.0, 500.0, 100.0, 2))
        sharedItem.addElement(1 + (id shl 6), BatteryItem("Portable Battery Pack", 60000.0, 1500.0, 300.0, 2))
        sharedItem.addElement(16 + (id shl 6), BatteryItem("Portable Condensator", 5000.0, 2000.0, 500.0, 1))
        sharedItem.addElement(17 + (id shl 6), BatteryItem("Portable Condensator Pack", 15000.0, 6000.0, 1500.0, 1))
        
        val xRayScanner = PortableOreScannerItem("X-Ray Scanner", Eln.obj.getObj("XRayScanner"), 10000.0, 400.0, 300.0, 16f, (Math.PI / 2).toFloat(), 32, 20)
        sharedItem.addElement(32 + (id shl 6), xRayScanner)
    }

    private fun registerFuelBurnerItem(sharedItem: mods.eln.generic.SharedItem) {
        val id = 124
        val factor = 1.0 // fuelHeatFurnacePowerFactor
        sharedItem.addElement(0 + (id shl 6), FuelBurnerDescriptor("Small Fuel Burner", 5000.0 * factor, 2, 1.6f))
        sharedItem.addElement(1 + (id shl 6), FuelBurnerDescriptor("Medium Fuel Burner", 10000.0 * factor, 1, 1.4f))
        sharedItem.addElement(2 + (id shl 6), FuelBurnerDescriptor("Big Fuel Burner", 25000.0 * factor, 0, 1f))
    }

    @JvmField
    val dataLogsPrint = DataLogsPrintDescriptor("Data Logger Print")

    private fun registerMiscItem(sharedItem: mods.eln.generic.SharedItem) {
        val id = 120
        val cheapChip = GenericItemUsingDamageDescriptorWithComment("Cheap Chip", arrayOf())
        sharedItem.addElement(0 + (id shl 6), cheapChip)
        ores[CraftingRecipes.CHEAP_CHIP] = cheapChip
        val advancedChip = GenericItemUsingDamageDescriptorWithComment("Advanced Chip", arrayOf())
        sharedItem.addElement(1 + (id shl 6), advancedChip)
        ores[CraftingRecipes.ADVANCED_CHIP] = advancedChip
        sharedItem.addElement(2 + (id shl 6), DielectricItem("Dielectric", Cable.LVU))
        sharedItem.addElement(3 + (id shl 6), GenericItemUsingDamageDescriptor("Mercury"))
        sharedItem.addWithoutRegistry(15 + (id shl 6), dataLogsPrint)
        sharedItem.addElement(4 + (id shl 6), GenericItemUsingDamageDescriptor("Machine Block"))
        sharedItem.addElement(5 + (id shl 6), GenericItemUsingDamageDescriptor("Advanced Machine Block"))
        sharedItem.addElement(6 + (id shl 6), GenericItemUsingDamageDescriptor("Electrical Probe Chip"))
        sharedItem.addElement(7 + (id shl 6), GenericItemUsingDamageDescriptor("Thermal Probe Chip"))
        sharedItem.addElement(8 + (id shl 6), GenericItemUsingDamageDescriptor("Signal Antenna"))
        sharedItem.addElement(9 + (id shl 6), MachineBoosterDescriptor("Machine Booster"))
        sharedItem.addElement(12 + (id shl 6), GenericItemUsingDamageDescriptorWithComment("Wrench", arrayOf("Turns the small wall blocks")))
        sharedItem.addElement(14 + (id shl 6), CaseItemDescriptor("Casing"))
        sharedItem.addElement(13 + (id shl 6), ThermalIsolatorElement("Thermal Insulation", 0.5, 500.0))
        sharedItem.addElement(10 + (id shl 6), EntitySensorFilterDescriptor("Player Filter", EntityPlayer::class.java, 0f, 1f, 0f))
        sharedItem.addElement(11 + (id shl 6), EntitySensorFilterDescriptor("Monster Filter", IMob::class.java, 1f, 0f, 0f))
    }

    private fun registerRegulatorItem(sharedItem: mods.eln.generic.SharedItem) {
        val id = 3
        sharedItem.addElement(0 + (id shl 6), RegulatorOnOffDescriptor("On/Off Regulator", "onoffregulator", 5.0))
        sharedItem.addElement(1 + (id shl 6), RegulatorAnalogDescriptor("Analogic Regulator", "analogicregulator"))
    }

    private fun registerProtection(sharedItem: mods.eln.generic.SharedItem) {
        val id = 5
        sharedItem.addElement(0 + (id shl 6), OverVoltageProtectionDescriptor("Overvoltage Protection"))
        sharedItem.addElement(1 + (id shl 6), OverHeatingProtectionDescriptor("Overheating Protection"))
    }

    private fun registerBrush(sharedItem: mods.eln.generic.SharedItem) {
        val id = 119
        val names = arrayOf(
            "Black Brush", "Red Brush", "Green Brush", "Brown Brush",
            "Blue Brush", "Purple Brush", "Cyan Brush", "Silver Brush",
            "Gray Brush", "Pink Brush", "Lime Brush", "Yellow Brush",
            "Light Blue Brush", "Magenta Brush", "Orange Brush", "White Brush"
        )
        for (i in 0..15) {
            sharedItem.addElement(i + (id shl 6), BrushDescriptor(names[i]))
        }
    }

    private fun registerLampItems(sharedItem: mods.eln.generic.SharedItem) {
        val lampItemId = 4
        val lightPower = doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 15.0, 20.0, 25.0, 30.0, 40.0)
        val lightLevel = DoubleArray(16) { (it + 0.49) / 15.0 }
        val economicPowerFactor = 0.5
        val standardGrowRate = 0.0

        fun addLamp(subId: Int, descriptor: LampDescriptor) {
            sharedItem.addElement(subId + (lampItemId shl 6), descriptor)
        }

        addLamp(0, LampDescriptor(
            "Small 50V Incandescent Light Bulb",
            "small50vincandescentlightbulb",
            LampDescriptor.Type.Incandescent,
            LampSocketType.Douille,
            Cable.LVU,
            lightPower[12],
            lightLevel[12],
            Config.incandescentLampLife,
            standardGrowRate
        ))
        addLamp(1, LampDescriptor(
            "50V Incandescent Light Bulb",
            "50vincandescentlightbulb",
            LampDescriptor.Type.Incandescent,
            LampSocketType.Douille,
            Cable.LVU,
            lightPower[14],
            lightLevel[14],
            Config.incandescentLampLife,
            standardGrowRate
        ))
        addLamp(2, LampDescriptor(
            "200V Incandescent Light Bulb",
            "200vincandescentlightbulb",
            LampDescriptor.Type.Incandescent,
            LampSocketType.Douille,
            Cable.MVU,
            lightPower[14],
            lightLevel[14],
            Config.incandescentLampLife,
            standardGrowRate
        ))
        addLamp(4, LampDescriptor(
            "Small 50V Carbon Incandescent Light Bulb",
            "small50vcarbonincandescentlightbulb",
            LampDescriptor.Type.Incandescent,
            LampSocketType.Douille,
            Cable.LVU,
            lightPower[11],
            lightLevel[11],
            Config.carbonLampLife,
            standardGrowRate
        ))
        addLamp(5, LampDescriptor(
            "50V Carbon Incandescent Light Bulb",
            "50vcarbonincandescentlightbulb",
            LampDescriptor.Type.Incandescent,
            LampSocketType.Douille,
            Cable.LVU,
            lightPower[13],
            lightLevel[13],
            Config.carbonLampLife,
            standardGrowRate
        ))
        addLamp(16, LampDescriptor(
            "Small 50V Economic Light Bulb",
            "small50veconomiclightbulb",
            LampDescriptor.Type.eco,
            LampSocketType.Douille,
            Cable.LVU,
            lightPower[12] * economicPowerFactor,
            lightLevel[12],
            Config.economicLampLife,
            standardGrowRate
        ))
        addLamp(17, LampDescriptor(
            "50V Economic Light Bulb",
            "50veconomiclightbulb",
            LampDescriptor.Type.eco,
            LampSocketType.Douille,
            Cable.LVU,
            lightPower[14] * economicPowerFactor,
            lightLevel[14],
            Config.economicLampLife,
            standardGrowRate
        ))
        addLamp(18, LampDescriptor(
            "200V Economic Light Bulb",
            "200veconomiclightbulb",
            LampDescriptor.Type.eco,
            LampSocketType.Douille,
            Cable.MVU,
            lightPower[14] * economicPowerFactor,
            lightLevel[14],
            Config.economicLampLife,
            standardGrowRate
        ))
        addLamp(32, LampDescriptor(
            "50V Farming Lamp",
            "50vfarminglamp",
            LampDescriptor.Type.Incandescent,
            LampSocketType.Douille,
            Cable.LVU,
            120.0,
            lightLevel[15],
            Config.incandescentLampLife,
            0.50
        ))
        addLamp(36, LampDescriptor(
            "200V Farming Lamp",
            "200vfarminglamp",
            LampDescriptor.Type.Incandescent,
            LampSocketType.Douille,
            Cable.MVU,
            120.0,
            lightLevel[15],
            Config.incandescentLampLife,
            0.50
        ))
        addLamp(37, LampDescriptor(
            "50V LED Bulb",
            "50vledbulb",
            LampDescriptor.Type.LED,
            LampSocketType.Douille,
            Cable.LVU,
            lightPower[14] / 2.0,
            lightLevel[14],
            Config.ledLampLife,
            standardGrowRate
        ))
        addLamp(38, LampDescriptor(
            "200V LED Bulb",
            "200vledbulb",
            LampDescriptor.Type.LED,
            LampSocketType.Douille,
            Cable.MVU,
            lightPower[14] / 2.0,
            lightLevel[14],
            Config.ledLampLife,
            standardGrowRate
        ))
        for ((subId, name, voltage) in listOf(Triple(44, "50V", Cable.LVU), Triple(45, "200V", Cable.MVU))) addLamp(subId, LampDescriptor(
            "$name Halogen Light Bulb", "halogenlamp", LampDescriptor.Type.Incandescent, LampSocketType.Halogen,
            voltage, 100.0, lightLevel[15], Config.incandescentLampLife * 2, 0.0
        ))
    }
}
