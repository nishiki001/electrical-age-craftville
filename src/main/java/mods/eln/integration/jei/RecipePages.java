package mods.eln.integration.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mezz.jei.api.ingredients.VanillaTypes;
import mods.eln.Eln;
import mods.eln.generic.GenericItemBlockUsingDamage;
import mods.eln.generic.GenericItemUsingDamage;
import mods.eln.init.Descriptors;
import mods.eln.integration.Guide;
import mods.eln.misc.RecipesList;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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

    /** The English name, whatever the language, as the guide knows it. */
    private static String name(ItemStack stack) {
        return stack.getItem() instanceof GenericItemUsingDamage
            ? ((GenericItemUsingDamage<?>) stack.getItem()).getDescriptor(stack).name
            : ((GenericItemBlockUsingDamage<?>) stack.getItem()).getDescriptor(stack).name;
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
        Map<Guide.Page, List<ItemStack>> parts = new LinkedHashMap<>();
        for (Item item : new Item[]{Eln.sixNodeItem, Eln.transparentNodeItem, Eln.sharedItem, Eln.sharedItemStackOne}) {
            NonNullList<ItemStack> stacks = NonNullList.create();
            item.getSubItems(CreativeTabs.SEARCH, stacks);
            for (ItemStack stack : stacks) {
                Guide.Page page = Guide.about(name(stack));
                if (page != null) {
                    parts.computeIfAbsent(page, about -> new ArrayList<>()).add(stack);
                }
            }
        }
        parts.forEach((page, stacks) -> registry.addIngredientInfo(stacks, VanillaTypes.ITEM, "\u00a7l" + page.title + "\u00a7r\n\n" + page.text));
    }
}
