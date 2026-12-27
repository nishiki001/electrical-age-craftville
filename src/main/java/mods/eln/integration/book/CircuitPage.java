package mods.eln.integration.book;

import mods.eln.Eln;
import mods.eln.misc.Utils;
import mods.eln.sim.mna.component.Capacitor;
import mods.eln.sim.mna.component.Inductor;
import mods.eln.sim.mna.component.Resistor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import vazkii.patchouli.api.IComponentRenderContext;
import vazkii.patchouli.api.VariableHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static mods.eln.i18n.I18N.tr;

/** A page of the guide book on which a circuit runs. Only Patchouli makes these, by their name in the template. */
public class CircuitPage extends LivePage {
    private static final ResourceLocation SYMBOLS = new ResourceLocation(Eln.MODID, "textures/gui/circuit.png");
    private static final List<String> NAMES = Arrays.asList("source", "generator", "ground", "lamp", "lampon", "resistor", "coil", "capacitor",
        "diode", "open", "closed", "relayopen", "relayclosed", "chip", "trimmer", "probe", "logger", "swing");
    /** Room for a circuit, more of it if there is no hint, the size of a block, the edge above it for labels, and the height of the graph. */
    private static final int HEIGHT = 76, HINT = 9, BLOCK = 16, EDGE = 4, GRAPH = 30;
    /** Where the button is that turns symbols into blocks. */
    private static final int BUTTON = 131;
    /** Whether all pages show blocks, as the reader left it. */
    private static boolean blocks;

    /** The name of a circuit in circuits.json. */
    @VariableHolder
    public String circuit;

    private transient float scale;
    private transient Circuit running;
    private transient boolean touched;

    @Override
    public void build(int x, int y, int page) {
        super.build(x, y, page);
        if (!Circuit.PLANS.containsKey(circuit)) {
            throw new IllegalArgumentException("There is no circuit " + circuit);
        }
    }

    @Override
    public void onDisplayed(IComponentRenderContext context) {
        running = new Circuit(Circuit.PLANS.get(circuit));
        scale = Math.min(1, Math.min((float) WIDTH / (running.width * BLOCK), (float) (HEIGHT - EDGE + (running.plan.hint.isEmpty() ? HINT : 0)) / (running.height * BLOCK)));
        begin();
        touched = false;
    }

    private int columns() {
        return left + Math.round((WIDTH - running.width * BLOCK * scale) / 2);
    }

    private int below() {
        return top + EDGE + (int) Math.ceil(running.height * BLOCK * scale) + 4;
    }

    @Override
    public void render(IComponentRenderContext context, float partial, int mouseX, int mouseY) {
        run();
        GlStateManager.pushMatrix();
        GlStateManager.translate(columns(), top + EDGE, 0);
        GlStateManager.scale(scale, scale, 1);
        if (blocks) {
            drawFloor();
        }
        running.wires.forEach(this::drawWire);
        running.wires.forEach(this::drawDots);
        running.tiles.forEach(this::drawTile);
        if (!blocks) {
            running.tiles.forEach(tile -> drawLabel(context.getFont(), tile));
        }
        GlStateManager.popMatrix();
        FontRenderer font = context.getFont();
        boolean unicode = font.getUnicodeFlag();
        font.setUnicodeFlag(true);
        int y = below();
        if (running.memory.length > 0) {
            drawGraph(font, y);
            y += GRAPH + 11;
        }
        font.drawSplitString(running.plan.hint, left, y, WIDTH, context.getHeaderColor());
        String button = tr(blocks ? "Show symbols" : "Show blocks");
        font.drawString(button, left + WIDTH - font.getStringWidth(button), top + BUTTON, 0x2D6BE0);
        font.setUnicodeFlag(unicode);
        Circuit.Tile tile = under(context, mouseX, mouseY);
        if (tile != null) {
            context.setHoverTooltip(describe(tile));
        }
    }

    @Override
    protected void step() {
        running.step();
        for (Circuit.Wire wire : running.wires) {
            double current = wire.link.getCurrent();
            // A trickle still has to be seen to move, and a flood must not blur.
            wire.way += Math.abs(current) < 1e-4 ? 0 : Math.signum(current) * Math.min(0.5 + Math.sqrt(Math.abs(current)), 3);
        }
    }

    /** The part under the mouse. Only the book knows where on the screen its pages are. */
    private Circuit.Tile under(IComponentRenderContext context, int mouseX, int mouseY) {
        int size = Math.round(BLOCK * scale);
        for (Circuit.Tile tile : running.tiles) {
            if (context.isAreaHovered(mouseX, mouseY, (int) (columns() + tile.x * BLOCK * scale), (int) (top + EDGE + tile.y * BLOCK * scale), size, size)) {
                return tile;
            }
        }
        return null;
    }

    @Override
    public void mouseClicked(IComponentRenderContext context, int mouseX, int mouseY, int button) {
        Circuit.Tile tile = under(context, mouseX, mouseY);
        if (tile != null && running.click(tile)) {
            touched = true;
            click();
        } else if (context.isAreaHovered(mouseX, mouseY, left + WIDTH / 2, top + BUTTON, WIDTH / 2, 9)) {
            blocks = !blocks;
            click();
        }
    }

    private void drawFloor() {
        rect(0, 0, running.width * BLOCK, running.height * BLOCK, 0xFFD9D9D3);
        for (int x = 1; x < running.width; x++) {
            rect(x * BLOCK - 0.25, 0, x * BLOCK + 0.25, running.height * BLOCK, 0xFFC6C6BF);
        }
        for (int y = 1; y < running.height; y++) {
            rect(0, y * BLOCK - 0.25, running.width * BLOCK, y * BLOCK + 0.25, 0xFFC6C6BF);
        }
    }

    /** Whether cables reach the middle of this block. Every other part has its own lines in its picture. */
    private static boolean open(Circuit.Tile tile) {
        return tile.isCable() || upright(tile) || symbol(tile).startsWith("lamp");
    }

    /** Whether its picture always stands the same way, with the ground below. */
    private static boolean upright(Circuit.Tile tile) {
        return symbol(tile).matches("source|generator|ground");
    }

    private void drawWire(Circuit.Wire wire) {
        double x = (wire.from.x + 0.5) * BLOCK, y = (wire.from.y + 0.5) * BLOCK;
        int dx = wire.side.getXOffset(), dy = wire.side.getZOffset();
        double from = open(wire.from) ? -1 : BLOCK / 2.0, to = open(wire.to) ? BLOCK + 1 : BLOCK / 2.0;
        double thick = !blocks ? 0.55 : wire.signal ? 0.75 : 1.5;
        rect(x + dx * from - dy * thick, y + dy * from - dx * thick, x + dx * to + dy * thick, y + dy * to + dx * thick, color(wire));
    }

    private int color(Circuit.Wire wire) {
        double most = wire.signal ? 5 : running.plan.top;
        double part = Math.min(Math.abs(wire.from.getU(wire.side)) / most, 1);
        if (blocks) {
            return wire.signal ? mix(0xFF8FA4C4, 0xFF2D6BE0, part) : mix(0xFF7D7F86, 0xFFD23C28, part);
        }
        return wire.signal ? mix(0xFF5A7096, 0xFF2D6BE0, part) : mix(0xFF26282E, 0xFFC8321E, part);
    }

    private static int mix(int cold, int hot, double part) {
        int color = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            color = color << 8 | (int) ((cold >> shift & 255) * (1 - part) + (hot >> shift & 255) * part);
        }
        return color;
    }

    private void drawDots(Circuit.Wire wire) {
        if (wire.signal || wire.way == 0 || Math.abs(wire.link.getCurrent()) < 1e-4) {
            return;
        }
        for (double way = Math.floorMod((long) (wire.way * 100), BLOCK * 50) / 100.0; way < BLOCK; way += BLOCK / 2.0) {
            if (!open(way < BLOCK / 2.0 ? wire.from : wire.to)) {
                continue;
            }
            double x = (wire.from.x + 0.5) * BLOCK + wire.side.getXOffset() * way, y = (wire.from.y + 0.5) * BLOCK + wire.side.getZOffset() * way;
            rect(x - 1, y - 1, x + 1, y + 1, blocks ? 0xFFFFF3B0 : 0xFFE08A00);
        }
    }

    private static String symbol(Circuit.Tile tile) {
        String part = tile.part.part;
        switch (part) {
            case "Electrical Source":
                return "source";
            case "50V Fuel Generator":
                return "generator";
            case "Ground Cable":
                return "ground";
            case "Alternating":
                return "swing";
            case "Signal Trimmer":
                return "trimmer";
            case "Voltage Probe":
                return "probe";
            case "Data Logger":
                return "logger";
            case "Simple Lamp Socket":
                return tile.getU() > 25 ? "lampon" : "lamp";
            case "Power Inductor":
                return "coil";
            case "Power Capacitor":
                return "capacitor";
            case "Resistor":
                return "resistor";
            default:
        }
        if (part.endsWith("Diode")) {
            return "diode";
        }
        if (part.endsWith("Chip")) {
            return "chip";
        }
        return (part.endsWith("Relay") ? "relay" : "") + (tile.closed ? "closed" : "open");
    }

    private void drawTile(Circuit.Tile tile) {
        if (tile.isCable()) {
            if (!blocks && tile.joints > 2) {
                double x = (tile.x + 0.5) * BLOCK, y = (tile.y + 0.5) * BLOCK;
                rect(x - 1.5, y - 1.5, x + 1.5, y + 1.5, 0xFF26282E);
            }
            return;
        }
        EnumFacing to = tile.part.to;
        boolean mirror = false;
        if (tile.part.gate != null) {
            mirror = to.rotateY() != tile.part.gate;
        }
        String symbol = symbol(tile);
        if (blocks && !tile.stack.isEmpty()) {
            drawBlock(tile);
            drawHint(tile, symbol);
            return;
        }
        if (upright(tile)) {
            to = EnumFacing.EAST;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate((tile.x + 0.5) * BLOCK, (tile.y + 0.5) * BLOCK, 0);
        GlStateManager.rotate(to.getHorizontalAngle() + 90, 0, 0, 1);
        GlStateManager.scale(1, mirror ? -1 : 1, 1);
        GlStateManager.color(1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.disableCull();
        Minecraft.getMinecraft().getTextureManager().bindTexture(SYMBOLS);
        int index = NAMES.indexOf(symbol);
        double u = index % 8 / 8.0, v = index / 8 / 4.0, half = BLOCK / 2.0;
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(-half, half, 0).tex(u, v + 0.25).endVertex();
        buffer.pos(half, half, 0).tex(u + 0.125, v + 0.25).endVertex();
        buffer.pos(half, -half, 0).tex(u + 0.125, v).endVertex();
        buffer.pos(-half, -half, 0).tex(u, v).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
        drawHint(tile, symbol);
    }

    /** Its name or its size, small, above it or beside it, and never where its gate is. */
    private void drawLabel(FontRenderer font, Circuit.Tile tile) {
        String text = tile.part.label != null ? tile.part.label : size(tile);
        if (text.isEmpty()) {
            return;
        }
        float small = 0.5F / scale;
        double wide = font.getStringWidth(text) * small, x = (tile.x + 0.5) * BLOCK, y = (tile.y + 0.5) * BLOCK;
        if (tile.part.to.getAxis() == EnumFacing.Axis.X) {
            x -= wide / 2;
            y -= 6 + 8 * small;
        } else {
            // A capacitor stands left of its load, whose label is between them.
            boolean before = tile.part.gate == EnumFacing.EAST || tile.part.gate == null && (tile.x == running.width - 1 || tile.body instanceof Capacitor);
            x += before ? -6 - wide : 6;
            y -= 4 * small;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(small, small, 1);
        font.drawString(text, 0, 0, 0x26282E);
        GlStateManager.popMatrix();
    }

    private static String size(Circuit.Tile tile) {
        if (tile.body instanceof Inductor) {
            return Utils.plotValue(((Inductor) tile.body).getL(), "H").trim();
        }
        if (tile.body instanceof Capacitor) {
            return Utils.plotValue(((Capacitor) tile.body).getC(), "F").trim();
        }
        return tile.part.part.equals("Resistor") ? Utils.plotOhm(((Resistor) tile.body).getR()).trim() : "";
    }

    /** A frame around what wants to be clicked. */
    private void drawHint(Circuit.Tile tile, String symbol) {
        if (!touched && (tile.part.part.endsWith("Switch") || symbol.equals("trimmer"))) {
            int alpha = (int) (110 + 100 * Math.sin(Minecraft.getSystemTime() / 250.0));
            double x = tile.x * BLOCK, y = tile.y * BLOCK;
            int gold = alpha << 24 | 0xE0A000;
            rect(x, y, x + BLOCK, y + 1, gold);
            rect(x, y + BLOCK - 1, x + BLOCK, y + BLOCK, gold);
            rect(x, y, x + 1, y + BLOCK, gold);
            rect(x + BLOCK - 1, y, x + BLOCK, y + BLOCK, gold);
        }
    }

    /** The part as it looks in the inventory, with a mark where its current or its signal leaves, and one where its gate is. */
    private void drawBlock(Circuit.Tile tile) {
        drawItem(tile.stack, tile.x * BLOCK, tile.y * BLOCK);
        if (symbol(tile).matches("diode|chip|trimmer|probe|relay.*")) {
            drawMark(tile, tile.part.to, 0xFFD23C28);
        }
        if (tile.part.gate != null) {
            drawMark(tile, tile.part.gate, 0xFF2D6BE0);
        }
    }

    private static void drawMark(Circuit.Tile tile, EnumFacing side, int color) {
        double x = (tile.x + 0.5 + side.getXOffset() * 0.4) * BLOCK, y = (tile.y + 0.5 + side.getZOffset() * 0.4) * BLOCK;
        rect(x - 1.5, y - 1.5, x + 1.5, y + 1.5, color);
    }

    private void drawGraph(FontRenderer font, int y) {
        rect(left, y, left + WIDTH, y + GRAPH, 0xFF1E2E24);
        for (int line = 1; line < 4; line++) {
            rect(left, y + GRAPH * line / 4.0, left + WIDTH, y + GRAPH * line / 4.0 + 0.5, 0xFF2C4334);
        }
        int x = left;
        for (int i = 0; i < running.memory.length; i++) {
            Circuit.Trace trace = running.plan.graph[i];
            int color = 0xFF000000 | Integer.parseInt(trace.color, 16);
            double before = height(running.memory[i][0]);
            for (int step = 1; step < Circuit.MEMORY; step++) {
                double now = height(running.memory[i][step]);
                double at = left + (double) WIDTH * step / Circuit.MEMORY;
                rect(at - 0.4, y + GRAPH - 1 - Math.max(before, now), at + 0.8, y + GRAPH - Math.min(before, now), color);
                before = now;
            }
            // Dark, so that it can be read on paper.
            String text = trace.name + " " + Math.round(running.read(i) * 10) / 10.0 + " V";
            rect(x, y + GRAPH + 4, x + 4, y + GRAPH + 8, color);
            font.drawString(text, x + 6, y + GRAPH + 1, 0xFF333333);
            x += WIDTH / 2 + 2;
        }
    }

    private double height(double voltage) {
        return Math.min(Math.max(voltage / running.plan.top, 0), 1) * (GRAPH - 2);
    }

    private List<String> describe(Circuit.Tile tile) {
        List<String> lines = new ArrayList<>();
        lines.add(tile.stack.isEmpty() ? tr("Alternating voltage, such as from the inverter") : tile.stack.getDisplayName());
        for (Map.Entry<String, Integer> held : tile.part.holds.entrySet()) {
            lines.add("§7" + held.getValue() + " x " + Circuit.stack(held.getKey(), 1).getDisplayName());
        }
        if (!size(tile).isEmpty()) {
            lines.add("§7" + size(tile));
        }
        double in = tile.getU(tile.part.to.getOpposite()), out = tile.getU(tile.part.to);
        boolean twoPole = tile.body instanceof Resistor || tile.body instanceof Inductor || tile.body instanceof Capacitor;
        lines.add("§e" + (twoPole && in != out ? tr("%s to %s", Utils.plotVolt("", in).trim(), Utils.plotVolt("", out).trim()) : Utils.plotVolt("", tile.getU()).trim()));
        if (tile.sides[tile.part.to.getHorizontalIndex()] != null && !symbol(tile).matches("chip|trimmer|probe|logger")) {
            lines.add("§b" + Utils.plotAmpere("", Math.abs(tile.getCurrent())).trim());
        }
        return lines;
    }
}
