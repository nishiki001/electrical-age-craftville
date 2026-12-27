package mods.eln.integration.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableAnimated;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mods.eln.Eln;
import mods.eln.misc.RecipesList;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

/** One input, one output, and an arrow between them. */
class MachineCategory implements IRecipeCategory<MachinePage> {

    static final int WIDTH = 100, HEIGHT = 36;
    private static final int INPUT_X = 14, OUTPUT_X = 68, SLOT_Y = 2, ARROW_X = 38, ARROW_TIME = 100;
    private static final ResourceLocation FURNACE = new ResourceLocation("textures/gui/container/furnace.png");

    private final String name;
    private final IDrawable background, icon, slot, arrow;
    private final IDrawableAnimated progress;

    MachineCategory(String name, RecipesList machine, IGuiHelper gui) {
        this.name = name;
        this.background = gui.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = gui.createDrawableIngredient(machine.getMachines().get(0));
        this.slot = gui.getSlotDrawable();
        this.arrow = gui.createDrawable(FURNACE, 79, 34, 24, 17);
        this.progress = gui.drawableBuilder(FURNACE, 176, 14, 24, 17).buildAnimated(ARROW_TIME, IDrawableAnimated.StartDirection.LEFT, false);
    }

    static String uid(String name) {
        return Eln.MODID + "." + name.toLowerCase().replace(' ', '_');
    }

    @Override
    public String getUid() {
        return uid(name);
    }

    @Override
    public String getTitle() {
        return name;
    }

    @Override
    public String getModName() {
        return Eln.NAME;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void drawExtras(Minecraft minecraft) {
        slot.draw(minecraft, INPUT_X, SLOT_Y);
        slot.draw(minecraft, OUTPUT_X, SLOT_Y);
        arrow.draw(minecraft, ARROW_X, SLOT_Y);
        progress.draw(minecraft, ARROW_X, SLOT_Y);
    }

    @Override
    public void setRecipe(IRecipeLayout layout, MachinePage page, IIngredients ingredients) {
        layout.getItemStacks().init(0, true, INPUT_X, SLOT_Y);
        layout.getItemStacks().init(1, false, OUTPUT_X, SLOT_Y);
        layout.getItemStacks().set(ingredients);
    }
}
