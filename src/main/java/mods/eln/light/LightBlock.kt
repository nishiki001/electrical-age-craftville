package mods.eln.light

import net.minecraft.util.math.AxisAlignedBB
import net.minecraft.util.EnumFacing
import net.minecraft.util.EnumBlockRenderType
import net.minecraft.block.state.BlockFaceShape
import net.minecraft.block.material.MaterialTransparent
import net.minecraft.block.material.MapColor
import net.minecraft.block.Block
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap
import mods.eln.Eln
import net.minecraft.block.properties.PropertyInteger
import net.minecraft.block.state.BlockStateContainer
import net.minecraft.block.state.IBlockState
import net.minecraft.init.Blocks
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Vec3d
import net.minecraft.world.IBlockAccess
import net.minecraft.world.World
import java.util.Random
import java.util.WeakHashMap

/**
 * Air that shines, for the light a lamp throws away from itself. The lamp has to ask for it again and again: once
 * nobody does, because the lamp went out, was broken or is not loaded, the block's own next tick turns it into air.
 */
class LightBlock : Block(Light) {
    /** Like air in every way but one: a block of the material air gets no scheduled ticks. */
    private object Light : MaterialTransparent(MapColor.AIR) {
        init {
            setNoPushMobility()
        }
    }

    init {
        setRegistryName(Eln.MODID, "lamplight")
        setTranslationKey("lamplight")
        defaultState = blockState.baseState.withProperty(LEVEL, MAX)
    }

    override fun createBlockState() = BlockStateContainer(this, LEVEL)

    override fun getMetaFromState(state: IBlockState): Int = state.getValue(LEVEL)

    @Deprecated("Deprecated in Java")
    override fun getStateFromMeta(meta: Int): IBlockState = defaultState.withProperty(LEVEL, meta)

    @Deprecated("Deprecated in Java")
    override fun getRenderType(state: IBlockState) = EnumBlockRenderType.INVISIBLE

    @Deprecated("Deprecated in Java")
    override fun isOpaqueCube(state: IBlockState) = false

    @Deprecated("Deprecated in Java")
    override fun isFullCube(state: IBlockState) = false

    @Deprecated("Deprecated in Java")
    override fun getCollisionBoundingBox(state: IBlockState, world: IBlockAccess, pos: BlockPos): AxisAlignedBB? = NULL_AABB

    @Deprecated("Deprecated in Java")
    override fun getBlockFaceShape(world: IBlockAccess, state: IBlockState, pos: BlockPos, face: EnumFacing) = BlockFaceShape.UNDEFINED

    override fun canCollideCheck(state: IBlockState, hitIfLiquid: Boolean) = false

    override fun isAir(state: IBlockState, world: IBlockAccess, pos: BlockPos) = true

    override fun isReplaceable(world: IBlockAccess, pos: BlockPos) = true

    override fun dropBlockAsItemWithChance(world: World, pos: BlockPos, state: IBlockState, chance: Float, fortune: Int) = Unit

    override fun getLightValue(state: IBlockState, world: IBlockAccess, pos: BlockPos): Int = state.getValue(LEVEL)

    override fun updateTick(world: World, pos: BlockPos, state: IBlockState, random: Random) {
        val wishes = wishes(world)
        val left = until(wishes.get(pos.toLong())) - world.totalWorldTime
        if (left > 0) {
            world.scheduleUpdate(pos, this, left.toInt())
        } else {
            wishes.remove(pos.toLong())
            world.setBlockToAir(pos)
        }
    }

    companion object {
        const val MAX = 15
        val LEVEL: PropertyInteger = PropertyInteger.create("level", 0, MAX)

        /** How often a lamp asks, and how long a wish lasts. */
        const val PERIOD = 40
        private const val LASTS = 60

        /** Per world and place: the tick the wish ends at, times 16, plus the light. */
        private val worlds = WeakHashMap<World, Long2LongOpenHashMap>()

        private fun wishes(world: World) = worlds.getOrPut(world) { Long2LongOpenHashMap() }

        private fun until(wish: Long) = wish shr 4

        private fun wish(world: World, block: LightBlock, pos: BlockPos, light: Int) {
            val state = world.getBlockState(pos)
            val shining = state.block === block
            if (!shining && state.block !== Blocks.AIR) return
            val wishes = wishes(world)
            val now = world.totalWorldTime
            val old = wishes.get(pos.toLong())
            // A brighter lamp has it: when that one goes out the block does too, and is ours the next time.
            if (shining && until(old) > now && (old and 15) > light) return
            wishes.put(pos.toLong(), ((now + LASTS) shl 4) or light.toLong())
            if (!shining || state.getValue(LEVEL) != light) {
                world.setBlockState(pos, block.defaultState.withProperty(LEVEL, light), 2)
                if (!shining) world.scheduleUpdate(pos, block, LASTS)
            }
        }

        /**
         * Shines from [from] along [direction] (of length 1) for [distance] blocks or up to the first solid block:
         * on the last free block, and with [step] above zero on every so many blocks along the way too.
         */
        @JvmStatic
        fun shine(world: World, from: BlockPos, direction: Vec3d, distance: Int, step: Int, light: Int) {
            val block = mods.eln.init.ModBlock.lightBlock
            val start = Vec3d(from).add(0.5, 0.5, 0.5)
            var last: BlockPos? = null
            for (i in 1..distance) {
                val pos = BlockPos(start.add(direction.scale(i.toDouble())))
                if (!world.isBlockLoaded(pos) || world.getBlockState(pos).isOpaqueCube) break
                last = pos
                if (step > 0 && i % step == 0) wish(world, block, pos, light)
            }
            if (last != null && last != from) wish(world, block, last, light)
        }
    }
}
