package mods.eln.init

import mods.eln.Eln
import mods.eln.ghost.GhostBlock
import mods.eln.light.LightBlock
import mods.eln.node.six.SixNodeBlock
import mods.eln.node.six.SixNodeEntity
import mods.eln.node.transparent.TransparentNodeBlock
import mods.eln.node.transparent.TransparentNodeEntity
import mods.eln.simplenode.energyconverter.EnergyConverterElnToOtherBlock
import mods.eln.simplenode.energyconverter.EnergyConverterElnToOtherDescriptor
import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.entity.Entity
import net.minecraft.util.math.BlockPos
import net.minecraft.world.World
import java.lang.Math.abs

/**
 * Legacy compatibility object - provides static field access for Java code.
 * These are initialized by ElnContent during preInit.
 *
 * Note: Do not use these before ElnContent.preInit() is called during mod preInit.
 */
object ModBlock {
    @JvmStatic
    lateinit var tungstenOreBlock: Block
    @JvmStatic
    lateinit var cinnabarOreBlock: Block

    @JvmStatic
    lateinit var converterLV: Block
    @JvmStatic
    lateinit var converterMV: Block
    @JvmStatic
    lateinit var converterHV: Block

    @JvmStatic
    lateinit var flubberBlock: RubberBlock

    @JvmStatic
    lateinit var ghostBlock: GhostBlock

    @JvmStatic
    lateinit var lightBlock: LightBlock

    @JvmStatic
    lateinit var sixNodeBlock: SixNodeBlock

    @JvmStatic
    lateinit var transparentNodeBlock: TransparentNodeBlock

    /**
     * Initialize all blocks - called by ElnContent.preInit()
     */
    @JvmStatic
    internal fun init() {
        tungstenOreBlock = ElnBlockMod("tungsten_ore", Material.ROCK).setHardness(3.0f).setResistance(5.0f).apply { setHarvestLevel("pickaxe", 2) }
        cinnabarOreBlock = ElnBlockMod("cinnabar_ore", Material.ROCK).setHardness(3.0f).setResistance(5.0f).apply { setHarvestLevel("pickaxe", 2) }

        converterLV = converter("lv", Cable.LVU, Cable.LVP(), 1)
        converterMV = converter("mv", Cable.MVU, Cable.MVP(), 2)
        converterHV = converter("hv", Cable.HVU, Cable.HVP(), 3)

        flubberBlock = RubberBlock("flubber", 2f)
        ghostBlock = GhostBlock().apply {
            setTranslationKey("ghost")
            setRegistryName(Eln.MODID, "ghost")
        }
        lightBlock = LightBlock()
        sixNodeBlock = SixNodeBlock(Material.ROCK, SixNodeEntity::class.java).apply {
            setRegistryName(Eln.MODID, "sixnode")
            setTranslationKey("sixnode")
            setCreativeTab(Eln.Tab)
        }
        transparentNodeBlock = TransparentNodeBlock(Material.ROCK, TransparentNodeEntity::class.java).apply {
            setRegistryName(Eln.MODID, "transparentnode")
            setTranslationKey("transparentnode")
            setCreativeTab(Eln.Tab)
        }

        // Set creative tab for all blocks
        val tab = Eln.Tab
        tungstenOreBlock.creativeTab = tab
        cinnabarOreBlock.creativeTab = tab
        
        sixNodeBlock.creativeTab = tab
        transparentNodeBlock.creativeTab = tab
        
        // flubber and ghost blocks are kept out of creative menu
        flubberBlock.creativeTab = null
        ghostBlock.creativeTab = null
    }

    private fun converter(name: String, voltage: Double, power: Double, tier: Int): Block =
        EnergyConverterElnToOtherBlock(EnergyConverterElnToOtherDescriptor("energy_converter_$name", voltage, power, tier))
}

class RubberBlock(name: String, private val bounce: Float) : Block(Material.WOOD) {
    init {
        setTranslationKey(name)
        setRegistryName(Eln.MODID, name)
        setCreativeTab(Eln.Tab)
    }
    
    override fun onLanded(worldIn: World, entityIn: Entity) {
        if (abs(entityIn.motionY) > 0.1) {
            entityIn.motionY = abs(entityIn.motionY * bounce)
        } else {
            entityIn.motionY = 0.0
        }
    }

    override fun onFallenUpon(worldIn: World, pos: BlockPos, entityIn: Entity, fallDistance: Float) {
        super.onFallenUpon(worldIn, pos, entityIn, fallDistance / 8.0f)
    }
}

class ElnBlockMod(name: String, material: Material, val uuid: String = name.take(1)) : Block(material) {
    init {
        setTranslationKey("eln.ore.$name")
        setRegistryName(Eln.MODID, name)
        setCreativeTab(Eln.Tab)
    }
}
