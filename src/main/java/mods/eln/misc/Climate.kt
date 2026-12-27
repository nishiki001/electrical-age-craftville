package mods.eln.misc

import net.minecraft.world.biome.Biome

/** The weather at one place: degrees Celsius, and humidity from 0 to 1. */
class Climate private constructor(val temperature: Double, val humidity: Double) {
    companion object {
        /** Below this, Minecraft snows instead of raining: water freezes at zero degrees. */
        private const val FREEZING = 0.15
        private const val DEGREES = 25.0

        @JvmStatic
        fun at(place: Coordinate): Climate {
            val world = place.world()
            val biome: Biome = world.getBiome(place.pos)
            val temperature = (biome.getTemperature(place.pos) - FREEZING) * DEGREES
            val raining = world.isRaining && biome.canRain()
            return Climate(temperature, if (raining) 1.0 else biome.rainfall.toDouble().coerceIn(0.0, 1.0))
        }
    }
}
