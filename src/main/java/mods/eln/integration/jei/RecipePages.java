package mods.eln.integration.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mods.eln.init.Descriptors;
import mods.eln.misc.RecipesList;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Found by the recipe viewer: a page for each kind of machine. */
@JEIPlugin
public class RecipePages implements IModPlugin {

    private static Map<String, RecipesList> machines() {
        Map<String, RecipesList> machines = new LinkedHashMap<>();
        machines.put("Macerator", Descriptors.maceratorRecipes);
        machines.put("Compressor", Descriptors.compressorRecipes);
        machines.put("Plate Machine", Descriptors.plateMachineRecipes);
        machines.put("Magnetizer", Descriptors.magnetizerRecipes);
        machines.put("Arc Furnace", Descriptors.arcFurnaceRecipes);
        return machines;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        IGuiHelper gui = registry.getJeiHelpers().getGuiHelper();
        machines().forEach((name, machine) -> registry.addRecipeCategories(new MachineCategory(name, machine, gui)));
    }

    @Override
    public void register(IModRegistry registry) {
        machines().forEach((name, machine) -> {
            String uid = MachineCategory.uid(name);
            registry.addRecipes(machine.getRecipes().stream().map(MachinePage::new).collect(Collectors.toList()), uid);
            machine.getMachines().forEach(stack -> registry.addRecipeCatalyst(stack, uid));
        });
    }
}
