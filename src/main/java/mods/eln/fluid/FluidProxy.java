package mods.eln.fluid;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

/** Passes everything on to the tanks of the machine behind this block. */
public interface FluidProxy extends IFluidHandler {

    IFluidHandler tanks();

    @Override
    default IFluidTankProperties[] getTankProperties() {
        return tanks().getTankProperties();
    }

    @Override
    default int fill(FluidStack resource, boolean doFill) {
        return tanks().fill(resource, doFill);
    }

    @Override
    default FluidStack drain(FluidStack resource, boolean doDrain) {
        return tanks().drain(resource, doDrain);
    }

    @Override
    default FluidStack drain(int maxDrain, boolean doDrain) {
        return tanks().drain(maxDrain, doDrain);
    }
}
