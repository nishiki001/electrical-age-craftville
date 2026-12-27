package mods.eln.init

import mods.eln.Eln
import mods.eln.misc.Utils
import net.minecraftforge.common.config.Config

@Config(modid = Eln.MODID, type = Config.Type.INSTANCE)
object Config {
    /* Sound */
    @Config.RequiresMcRestart
    @JvmField
    var maxSoundDistance = 16.0

    /* Balancing */
    @Config.RequiresMcRestart
    @JvmField
    var heatTurbinePowerFactor = 1.0

    @Config.RequiresMcRestart
    @JvmField
    var solarPanelPowerFactor = 1.0

    @Config.RequiresMcRestart
    @JvmField
    var windTurbinePowerFactor = 1.0

    @Config.RequiresMcRestart
    @JvmField
    var waterTurbinePowerFactor = 1.0

    @Config.RequiresMcRestart
    @JvmField
    var fuelGeneratorPowerFactor = 1.0

    @Config.RequiresMcRestart
    @JvmField
    var fuelGeneratorTankCapacityInSeconds = 20.0 * 60.0

    @Config.RequiresMcRestart
    @JvmField
    var fuelHeatFurnacePowerFactor = 1.0

    @Config.RequiresMcRestart
    @JvmField
    var fuelEnergyContentFactor = 1.0
    val fuelHeatValueFactor get() = fuelEnergyContentFactor * 0.0000675

    @JvmField
    var autominerRange = 24

    @JvmField
    var batteryHalfLifeDays = 2.0
    val stdBatteryHalfLife get() = batteryHalfLifeDays * Utils.minecraftDay

    @JvmField
    var batteryCapacityFactor = 1.0


    /* Signals */
    @JvmField
    var wirelessTxRange = 32


    /* Compatibility */
    @JvmField
    var elnToIc2ConversionRatio = 1.0 / 3.0

    @Config.RequiresMcRestart
    @JvmField
    var elnToOtherEnergyConverterEnable = true


    /* X-ray scanner */
    @JvmField
    var scannerRange = 10.0

    @Config.RequiresMcRestart
    @JvmField
    var addOtherModOreToXRay = true


    /* Difficulty */
    @JvmField
    var explosionEnable = false

    @JvmField
    var replicatorSpawn = true

    @JvmField
    var replicatorSpawnPerSecondPerPlayer = 1.0 / 120.0

    @JvmField
    var wailaEasyMode = false

    @Config.RangeDouble(min = 0.1, max = 4.0)
    @JvmField
    var cablePowerFactor = 1.0


    /* Lamps */
    @JvmField
    var incandescentLampLifeInHours = 16.0
    val incandescentLampLife get() = incandescentLampLifeInHours * 3600.0

    @JvmField
    var economicLampLifeInHours = 64.0
    val economicLampLife get() = economicLampLifeInHours * 3600.0

    @JvmField
    var carbonLampLifeInHours = 6.0
    val carbonLampLife get() = carbonLampLifeInHours * 3600.0

    @JvmField
    var ledLampLifeInHours = 512.0
    val ledLampLife get() = ledLampLifeInHours * 3600.0

    @JvmField
    var ledLampInfiniteLife = false


    /* Map generation */
    /** One vein kind in each line: dimension, rock, veins in a chunk, lowest and highest layer. */
    @Config.RequiresMcRestart
    @Config.Comment("Where tungsten is found. In each line: dimension, rock, veins in a chunk, lowest and highest layer")
    @JvmField
    var tungstenVeins = arrayOf("0 minecraft:stone 6 0 32")

    @Config.RequiresMcRestart
    @Config.Comment("Where cinnabar is found, written the same way")
    @JvmField
    var cinnabarVeins = arrayOf("0 minecraft:stone 3 0 32")


    /* Modbus */
    @Config.RequiresWorldRestart
    @JvmField
    var modbusEnable = false

    @Config.RequiresWorldRestart
    @JvmField
    var modbusPort = 1502


    /* Simulation */
    @JvmField
    var electricalFrequency = 20.0

    @JvmField
    var electricalInterSystemOverSampling = 50

    @JvmField
    var thermalFrequency = 400.0


    /* Debugging */
    @JvmField
    var debugEnable = false

}
