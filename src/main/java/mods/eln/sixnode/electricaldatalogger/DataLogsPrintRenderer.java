package mods.eln.sixnode.electricaldatalogger;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/** The curve on a sheet of paper, in the hand and in item frames. */
public class DataLogsPrintRenderer extends TileEntityItemStackRenderer {

    @Override
    public void renderByItem(ItemStack stack, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 1, 0.5);
        GlStateManager.scale(1, -1, 1);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableTexture2D();
        GlStateManager.color(0.95f, 0.94f, 0.88f, 1);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(0, 0);
        GL11.glVertex2f(0, 1);
        GL11.glVertex2f(1, 1);
        GL11.glVertex2f(1, 0);
        GL11.glEnd();
        GlStateManager.enableTexture2D();
        GlStateManager.translate(0.04, 0.06, 0.01);
        GlStateManager.color(0.7f, 0.1f, 0.1f, 1);
        DataLogs.draw(stack.getTagCompound(), 0.58f, 0.8f, "");
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}
