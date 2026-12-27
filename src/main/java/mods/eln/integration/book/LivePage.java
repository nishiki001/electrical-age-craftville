package mods.eln.integration.book;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import vazkii.patchouli.api.ICustomComponent;

/** A page of the guide book on which something runs, in steps of a twentieth of a second. */
abstract class LivePage implements ICustomComponent {
    static final int WIDTH = 116;
    /** A page that was away for longer than this does not catch up. */
    private static final int MOST_STEPS = 5, STEP = 50;

    protected transient int left, top;
    private transient long time;

    @Override
    public void build(int x, int y, int page) {
        left = x;
        top = y;
    }

    protected void begin() {
        time = Minecraft.getSystemTime();
    }

    protected abstract void step();

    protected void run() {
        long steps = (Minecraft.getSystemTime() - time) / STEP;
        for (int i = 0; i < Math.min(steps, MOST_STEPS); i++) {
            step();
        }
        time += steps * STEP;
    }

    static void click() {
        Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1));
    }

    static void drawItem(ItemStack stack, int x, int y) {
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        // Later lines go over it.
        GlStateManager.disableDepth();
    }

    static void rect(double x0, double y0, double x1, double y1, int color) {
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255, a = color >>> 24;
        double left = Math.min(x0, x1), right = Math.max(x0, x1), top = Math.min(y0, y1), bottom = Math.max(y0, y1);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(left, bottom, 0).color(r, g, b, a).endVertex();
        buffer.pos(right, bottom, 0).color(r, g, b, a).endVertex();
        buffer.pos(right, top, 0).color(r, g, b, a).endVertex();
        buffer.pos(left, top, 0).color(r, g, b, a).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableTexture2D();
    }
}
