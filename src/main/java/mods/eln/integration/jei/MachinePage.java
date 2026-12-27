package mods.eln.integration.jei;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import mods.eln.misc.Recipe;
import mods.eln.misc.Utils;
import net.minecraft.client.Minecraft;

/** One recipe, with the energy it takes. */
class MachinePage implements IRecipeWrapper {

    private static final int TEXT_Y = 26, TEXT_COLOUR = 0x505050;

    private final Recipe recipe;

    MachinePage(Recipe recipe) {
        this.recipe = recipe;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInput(VanillaTypes.ITEM, recipe.input);
        ingredients.setOutput(VanillaTypes.ITEM, recipe.output[0]);
    }

    @Override
    public void drawInfo(Minecraft minecraft, int width, int height, int mouseX, int mouseY) {
        String energy = Utils.plotEnergy("", recipe.energy).trim();
        minecraft.fontRenderer.drawString(energy, (width - minecraft.fontRenderer.getStringWidth(energy)) / 2, TEXT_Y, TEXT_COLOUR);
    }
}
