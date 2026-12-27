package mods.eln.init

import net.minecraft.block.Block
import net.minecraft.util.math.BlockPos
import net.minecraft.world.World
import net.minecraft.world.chunk.IChunkProvider
import net.minecraft.world.gen.IChunkGenerator
import net.minecraft.world.gen.feature.WorldGenMinable
import net.minecraftforge.fml.common.IWorldGenerator
import java.util.Random

/** Puts the ores that only this mod has where the configuration says. */
class OreGenerator : IWorldGenerator {
    private val veins = Config.tungstenVeins.map { Vein(ModBlock.tungstenOreBlock, it) } + Config.cinnabarVeins.map { Vein(ModBlock.cinnabarOreBlock, it) }

    override fun generate(random: Random, chunkX: Int, chunkZ: Int, world: World, generator: IChunkGenerator, provider: IChunkProvider) {
        for (vein in veins) {
            if (vein.dimension == world.provider.dimension) vein.generate(random, chunkX, chunkZ, world)
        }
    }

    private class Vein(private val ore: Block, line: String) {
        private val words = line.trim().split(Regex("\\s+"))
        val dimension: Int
        private val rock: Block
        private val perChunk: Int
        private val lowest: Int
        private val highest: Int

        init {
            require(words.size == 5) { "Electrical Age cannot read this vein: $line" }
            dimension = words[0].toInt()
            rock = requireNotNull(Block.getBlockFromName(words[1])) { "Electrical Age knows no rock called ${words[1]}" }
            perChunk = words[2].toInt()
            lowest = words[3].toInt()
            highest = words[4].toInt()
            require(highest > lowest) { "Electrical Age cannot read this vein: $line" }
        }

        fun generate(random: Random, chunkX: Int, chunkZ: Int, world: World) {
            repeat(perChunk) {
                val size = SMALLEST + random.nextInt(LARGEST - SMALLEST + 1)
                // Vanilla's generator moves the vein to where a chunk may still be decorated.
                val start = BlockPos(chunkX * 16 + random.nextInt(16), lowest + random.nextInt(highest - lowest), chunkZ * 16 + random.nextInt(16))
                WorldGenMinable(ore.defaultState, size) { it != null && it.block === rock }.generate(world, random, start)
            }
        }
    }

    private companion object {
        const val SMALLEST = 3
        const val LARGEST = 9
    }
}
