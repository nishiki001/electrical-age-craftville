package mods.eln.ghost;

import mods.eln.Eln;
import mods.eln.fluid.FluidProxy;
import mods.eln.misc.Coordinate;
import mods.eln.node.NodeBase;
import mods.eln.node.NodeManager;
import mods.eln.node.transparent.TransparentNode;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.EmptyFluidHandler;

import javax.annotation.Nullable;

/**
 * Lets pipes at the body of a large machine reach its tanks. Machines live in the node manager and not in their chunk,
 * so this never loads one, and it works while the middle of the machine is unloaded.
 */
public class GhostEntity extends TileEntity implements FluidProxy {

    /** What the server told the client: whether pipes reach a tank here, and which machine this is a part of. */
    private boolean fluid;
    private int part;

    @Nullable
    private IFluidHandler machine() {
        if (world.isRemote) {
            return fluid ? EmptyFluidHandler.INSTANCE : null;
        }
        TransparentNode node = node();
        return node == null ? null : node.getFluidHandler(pos);
    }

    @Nullable
    private TransparentNode node() {
        GhostElement ghost = Eln.ghostManager.getGhost(new Coordinate(pos, world));
        NodeBase node = ghost == null ? null : NodeManager.instance.getNodeFromCoordinate(ghost.getObservatorCoordinate());
        return node instanceof TransparentNode ? (TransparentNode) node : null;
    }

    ItemStack getPart() {
        return part == 0 ? ItemStack.EMPTY : new ItemStack(Eln.transparentNodeItem, 1, part);
    }

    @Override
    public IFluidHandler tanks() {
        IFluidHandler tanks = machine();
        return tanks == null ? EmptyFluidHandler.INSTANCE : tanks;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY ? machine() != null : super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return machine() == null ? null : CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(this);
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = super.getUpdateTag();
        TransparentNode node = node();
        tag.setBoolean("fluid", node != null && node.getFluidHandler(pos) != null);
        tag.setShort("part", (short) (node == null ? 0 : node.elementId));
        return tag;
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        fluid = tag.getBoolean("fluid");
        part = tag.getShort("part");
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
        handleUpdateTag(packet.getNbtCompound());
    }
}
