package mods.eln.simplenode.energyconverter;

import mods.eln.Eln;
import mods.eln.misc.Direction;
import mods.eln.misc.Utils;
import mods.eln.node.simple.SimpleNode;
import mods.eln.node.simple.SimpleNodeBlock;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Turns this mod's power into EU. The cable goes to the front, IC2 cables to the back. */
public class EnergyConverterElnToOtherBlock extends SimpleNodeBlock {

    public EnergyConverterElnToOtherBlock(EnergyConverterElnToOtherDescriptor descriptor) {
        super(Material.IRON);
        setDescriptor(descriptor);
        setRegistryName(Eln.MODID, descriptor.descriptorKey);
        setTranslationKey(Eln.MODID + "." + descriptor.descriptorKey);
        setCreativeTab(Eln.Tab);
        setHardness(1.5f);
        setSoundType(SoundType.METAL);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BlockDirectional.FACING);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(BlockDirectional.FACING, EnumFacing.byIndex(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BlockDirectional.FACING).getIndex();
    }

    /** The same side that the node behind the block takes for its front. */
    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
        Direction front = Utils.entityLivingViewDirection(placer).getInverse();
        return getDefaultState().withProperty(BlockDirectional.FACING, front.toForge());
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new EnergyConverterElnToOtherEntity();
    }

    @Override
    protected SimpleNode newNode() {
        return new EnergyConverterElnToOtherNode();
    }
}
