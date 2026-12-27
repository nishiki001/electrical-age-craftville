package mods.eln.sim.process.destruct;

import mods.eln.Eln;
import mods.eln.init.Config;
import mods.eln.i18n.I18N;
import mods.eln.misc.Coordinate;
import mods.eln.node.NodeBase;
import mods.eln.node.NodeManager;
import mods.eln.node.six.SixNodeElement;
import mods.eln.node.transparent.TransparentNode;
import mods.eln.node.transparent.TransparentNodeElement;
import mods.eln.simplenode.energyconverter.EnergyConverterElnToOtherNode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class WorldExplosion implements IDestructable {

    Object origine;

    Coordinate c;
    float strength;
    String type;

    public WorldExplosion(Coordinate c) {
        this.c = c;
    }

    public WorldExplosion(SixNodeElement e) {
        this.c = e.getCoordinate();
        this.type = e.toString();
        origine = e;
    }

    public WorldExplosion(TransparentNodeElement e) {
        this.c = e.coordinate();
        this.type = e.toString();
        origine = e;
    }

    public WorldExplosion(EnergyConverterElnToOtherNode e) {
        this.c = e.coordinate;
        this.type = e.toString();
        origine = e;
    }

    public WorldExplosion cableExplosion() {
        strength = 1.5f;
        return this;
    }

    public WorldExplosion machineExplosion() {
        strength = 3;
        return this;
    }

    @Override
    public void destructImpl() {
        //NodeManager.instance.removeNode(NodeManager.instance.getNodeFromCoordinate(c));

        if (Config.explosionEnable)
            c.world().createExplosion((Entity) null, c.pos.getX(), c.pos.getY(), c.pos.getZ(), strength, true);
        else
            c.world().setBlockToAir(new BlockPos(c.pos.getX(), c.pos.getY(), c.pos.getZ()));
    }

    /** World time of the last message: when a whole line goes, one is enough. */
    private static long told;
    private static final int QUIET = 40, NEAR = 48;

    @Override
    public void destructImpl(String reason) {
        World world = c.world();
        String name = name();
        destructImpl();
        if (!Config.explosionEnable) {
            world.playSound(null, c.pos, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 0.6f, 1.4f);
            ((WorldServer) world).spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, c.pos.getX() + 0.5, c.pos.getY() + 0.5, c.pos.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0);
        }
        long time = world.getTotalWorldTime();
        if (time >= told && time < told + QUIET) {
            return;
        }
        told = time;
        for (EntityPlayer player : world.playerEntities) {
            if (player.getDistanceSq(c.pos) < NEAR * NEAR) {
                player.sendMessage(new TextComponentString(I18N.tr("%s broke: %s.", name, reason)));
            }
        }
    }

    private String name() {
        NodeBase node = NodeManager.instance.getNodeFromCoordinate(c);
        if (origine instanceof SixNodeElement) {
            return ((SixNodeElement) origine).sixNodeElementDescriptor.newItemStack().getDisplayName();
        }
        if (node instanceof TransparentNode) {
            return ((TransparentNode) node).element.transparentNodeDescriptor.newItemStack().getDisplayName();
        }
        return new ItemStack(c.world().getBlockState(c.pos).getBlock()).getDisplayName();
    }

    @Override
    public String describe() {
        return String.format("%s (%s)", this.type, this.c.toString());
    }
}
