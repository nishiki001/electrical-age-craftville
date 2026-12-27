package mods.eln.node.transparent;

import mods.eln.fluid.FluidProxy;
import mods.eln.node.Node;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.EmptyFluidHandler;

import javax.annotation.Nullable;

/** A machine with tanks. The client only knows that there are some. */
public class TransparentNodeEntityWithFluid extends TransparentNodeEntity implements FluidProxy {

    @Override
    public IFluidHandler tanks() {
        Node node = world.isRemote ? null : getNode();
        IFluidHandler tanks = node instanceof TransparentNode ? ((TransparentNode) node).getFluidHandler(pos) : null;
        return tanks == null ? EmptyFluidHandler.INSTANCE : tanks;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(this);
        }
        return super.getCapability(capability, facing);
    }
}
