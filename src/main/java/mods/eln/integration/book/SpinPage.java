package mods.eln.integration.book;

import mods.eln.mechanical.ShaftNetworkKt;
import mods.eln.misc.Utils;
import net.minecraft.client.gui.FontRenderer;
import vazkii.patchouli.api.IComponentRenderContext;
import vazkii.patchouli.api.VariableHolder;

import java.util.Collections;

import static mods.eln.i18n.I18N.tr;

/** A page of the guide book on which a line of shafts turns. Only Patchouli makes these, by their name in the template. */
public class SpinPage extends LivePage {
    private static final int FLOOR = 30, BUTTONS = 34, GRAPH = 50, HEIGHT = 46, TEXT = 99;
    private static final int GREEN = 0xFF4E9A5B, GREY = 0xFF8A8C92, RED = 0xFFD23C28, GOLD = 0xFFE0A000;
    /** The graph shows twice as many seconds as a circuit's. */
    private static final int EVERY = 4;

    /** The name of a line in shafts.json. */
    @VariableHolder
    public String line;

    private transient Spin running;
    private transient double[] memory;
    private transient int steps;
    private transient double way;

    @Override
    public void build(int x, int y, int page) {
        super.build(x, y, page);
        if (!Spin.PLANS.containsKey(line)) {
            throw new IllegalArgumentException("There is no line " + line);
        }
    }

    @Override
    public void onDisplayed(IComponentRenderContext context) {
        running = new Spin(Spin.PLANS.get(line));
        memory = new double[WIDTH];
        begin();
    }

    @Override
    protected void step() {
        running.step();
        way += running.rads / 100;
        if (steps++ % EVERY == 0) {
            System.arraycopy(memory, 1, memory, 0, WIDTH - 1);
            memory[WIDTH - 1] = running.broken ? 0 : running.rads;
        }
    }

    /** The switches, from left to right. Those which this line does not have are left out. */
    private String[] names() {
        return new String[]{running.plan.starter > 0 ? tr("Starter") : null, running.plan.load > 0 ? tr("Load") : null, tr("Fuel")};
    }

    private boolean on(int button) {
        return button == 0 ? running.starter : button == 1 ? running.load : running.fuel;
    }

    @Override
    public void render(IComponentRenderContext context, float partial, int mouseX, int mouseY) {
        run();
        drawLine();
        FontRenderer font = context.getFont();
        boolean unicode = font.getUnicodeFlag();
        font.setUnicodeFlag(true);
        String[] names = names();
        for (int i = 0; i < names.length; i++) {
            if (names[i] != null) {
                rect(left + i * 39, top + BUTTONS, left + i * 39 + 37, top + BUTTONS + 11, on(i) ? GREEN : GREY);
                font.drawString(names[i], left + i * 39 + (37 - font.getStringWidth(names[i])) / 2, top + BUTTONS + 1, 0xFFFFFF);
            }
        }
        drawGraph(font);
        font.drawString(running.broken ? tr("Broken") : Math.round(running.rads) + " rad/s", left, top + TEXT, running.broken ? RED : 0x333333);
        font.drawSplitString(state(), left, top + TEXT + 9, WIDTH, context.getTextColor());
        font.setUnicodeFlag(unicode);
        int count = running.stacks.length;
        for (int i = 0; i < count; i++) {
            if (context.isAreaHovered(mouseX, mouseY, left + i * WIDTH / count, top, WIDTH / count, FLOOR)) {
                context.setHoverTooltip(Collections.singletonList(running.stacks[i].getDisplayName()));
            }
        }
    }

    private String state() {
        if (running.broken) {
            return tr("It turned too fast. Click a switch to build it again.");
        }
        if (running.fuel && running.engine.efficiency(running.rads) == 0) {
            return tr("Too slow: the fuel does not burn yet.");
        }
        String state = "";
        if (running.drives > 1) {
            state += tr("The generator turns it with %s. ", Utils.plotPower("", running.drives).trim());
        }
        if (running.burns >= 1) {
            state += tr("Burns %s mB/s. ", Math.round(running.burns));
        }
        if (running.takes > 1) {
            state += tr("Gives %s. ", Utils.plotPower("", running.takes).trim());
        }
        return state.isEmpty() ? running.plan.hint : state;
    }

    private void drawLine() {
        rect(left, top, left + WIDTH, top + FLOOR, 0xFFD9D9D3);
        double middle = top + FLOOR / 2.0;
        if (!running.broken) {
            rect(left + 6, middle - 2, left + WIDTH - 6, middle + 2, 0xFF6A6D75);
            // Light on a turning axle.
            for (double x = way % 8; x < WIDTH - 14; x += 8) {
                rect(left + 7 + x, middle - 2, left + 9 + x, middle + 2, 0xFFB9BCC4);
            }
        }
        int count = running.stacks.length;
        for (int i = 0; i < count; i++) {
            if (!running.broken) {
                drawItem(running.stacks[i], left + WIDTH * (2 * i + 1) / (2 * count) - 8, top + FLOOR / 2 - 8);
            }
        }
    }

    private void drawGraph(FontRenderer font) {
        int bottom = top + GRAPH + HEIGHT;
        rect(left, top + GRAPH, left + WIDTH, bottom, 0xFF1E2E24);
        double most = ShaftNetworkKt.getAbsoluteMaximumShaftSpeed();
        drawLimit(font, most, tr("%s breaks", Math.round(most)), RED, bottom);
        if (running.engine.getIgnitionRads() > 0) {
            drawLimit(font, running.engine.getIgnitionRads(), tr("%s burns", (int) Math.ceil(running.engine.getIgnitionRads())), GOLD, bottom);
        }
        for (int x = 1; x < WIDTH; x++) {
            double before = height(memory[x - 1]), now = height(memory[x]);
            rect(left + x, bottom - 1 - Math.max(before, now), left + x + 1, bottom - Math.min(before, now), 0xFF7CE690);
        }
    }

    private void drawLimit(FontRenderer font, double rads, String text, int color, int bottom) {
        double y = bottom - height(rads);
        rect(left, y, left + WIDTH, y + 0.5, color);
        font.drawString(text, left + 2, (int) y, color);
    }

    private static double height(double rads) {
        return Math.min(rads / 280, 1) * (HEIGHT - 1);
    }

    @Override
    public void mouseClicked(IComponentRenderContext context, int mouseX, int mouseY, int button) {
        int at = 0;
        while (at < 3 && !context.isAreaHovered(mouseX, mouseY, left + at * 39, top + BUTTONS, 37, 11)) {
            at++;
        }
        if (at == 3 || names()[at] == null) {
            return;
        }
        click();
        if (running.broken) {
            running = new Spin(running.plan);
            return;
        }
        if (at == 0) {
            running.starter = !running.starter;
        } else if (at == 1) {
            running.load = !running.load;
        } else {
            running.fuel = !running.fuel;
        }
    }
}
