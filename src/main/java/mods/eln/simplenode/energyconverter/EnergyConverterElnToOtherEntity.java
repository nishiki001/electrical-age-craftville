package mods.eln.simplenode.energyconverter;

import ic2.api.energy.event.EnergyTileLoadEvent;
import ic2.api.energy.event.EnergyTileUnloadEvent;
import ic2.api.energy.tile.IEnergyAcceptor;
import ic2.api.energy.tile.IEnergySource;
import mods.eln.Other;
import mods.eln.misc.Direction;
import mods.eln.node.simple.SimpleNodeEntity;
import net.minecraft.block.BlockDirectional;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.DataInputStream;
import java.io.IOException;

/** The converter's side towards IC2. The energy itself is kept by the node. */
@Optional.Interface(iface = "ic2.api.energy.tile.IEnergySource", modid = Other.modIdIc2)
public class EnergyConverterElnToOtherEntity extends SimpleNodeEntity implements IEnergySource {

    float inPowerFactor, inPowerMax;
    boolean hasChanges;
    private boolean inEnergyNet;

    @Override
    public void onLoad() {
        if (Other.ic2Loaded && !world.isRemote) {
            joinEnergyNet();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (inEnergyNet) {
            leaveEnergyNet();
        }
    }

    @Override
    public void onChunkUnload() {
        super.onChunkUnload();
        if (inEnergyNet) {
            leaveEnergyNet();
        }
    }

    @Optional.Method(modid = Other.modIdIc2)
    private void joinEnergyNet() {
        MinecraftForge.EVENT_BUS.post(new EnergyTileLoadEvent(this));
        inEnergyNet = true;
    }

    @Optional.Method(modid = Other.modIdIc2)
    private void leaveEnergyNet() {
        MinecraftForge.EVENT_BUS.post(new EnergyTileUnloadEvent(this));
        inEnergyNet = false;
    }

    private EnergyConverterElnToOtherNode converter() {
        return (EnergyConverterElnToOtherNode) getNode();
    }

    @Override
    @Optional.Method(modid = Other.modIdIc2)
    public boolean emitsEnergyTo(IEnergyAcceptor receiver, EnumFacing side) {
        return world.getBlockState(pos).getValue(BlockDirectional.FACING).getOpposite() == side;
    }

    @Override
    @Optional.Method(modid = Other.modIdIc2)
    public double getOfferedEnergy() {
        EnergyConverterElnToOtherNode node = converter();
        return node == null ? 0 : node.offeredEu();
    }

    @Override
    @Optional.Method(modid = Other.modIdIc2)
    public void drawEnergy(double amount) {
        EnergyConverterElnToOtherNode node = converter();
        if (node != null) {
            node.drawEu(amount);
        }
    }

    @Override
    @Optional.Method(modid = Other.modIdIc2)
    public int getSourceTier() {
        return ((EnergyConverterElnToOtherDescriptor) getDescriptor()).tier;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public GuiScreen newGuiDraw(Direction side, EntityPlayer player) {
        return new EnergyConverterElnToOtherGui(player, this);
    }

    @Override
    public void serverPublishUnserialize(DataInputStream stream) {
        super.serverPublishUnserialize(stream);
        try {
            inPowerFactor = stream.readFloat();
            inPowerMax = stream.readFloat();
            hasChanges = true;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getNodeUuid() {
        return EnergyConverterElnToOtherNode.getNodeUuidStatic();
    }
}
