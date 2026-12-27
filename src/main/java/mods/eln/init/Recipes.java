package mods.eln.init;

import mods.eln.misc.Recipe;
import mods.eln.misc.RecipesList;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;

import static mods.eln.init.CraftingRecipes.item;

/** What the machines make: the materials of this mod. Ores and plates of other metals are left to the machines of other mods. */
public final class Recipes {

    private Recipes() {
    }

    static void init() {
        RecipesList macerator = Descriptors.maceratorRecipes, compressor = Descriptors.compressorRecipes;
        RecipesList plates = Descriptors.plateMachineRecipes, magnetizer = Descriptors.magnetizerRecipes, arc = Descriptors.arcFurnaceRecipes;

        macerator.addRecipe(new Recipe(new ItemStack(ModBlock.getTungstenOreBlock()), item("Tungsten Dust", 2), 8000));
        macerator.addRecipe(new Recipe(new ItemStack(ModBlock.getCinnabarOreBlock()), item("Cinnabar Dust", 2), 8000));
        macerator.addRecipe(new Recipe(new ItemStack(Blocks.SAND), item("Silicon Dust"), 12000));
        macerator.addRecipe(new Recipe(item("Tungsten Ingot"), item("Tungsten Dust"), 2000));

        compressor.addRecipe(new Recipe(new ItemStack(Items.COAL, 4), item("Coal Plate"), 4000));
        compressor.addRecipe(new Recipe(new ItemStack(Blocks.SAND), item("Dielectric"), 2000));

        compressor.addRecipe(new Recipe(item("Coal Plate"), item("Graphite Rod"), 20000));
        compressor.addRecipe(new Recipe(item("4x Graphite Rods"), item("Synthetic Diamond"), 200000));

        // One more than the macerator gets out of the ores.
        arc.addRecipe(new Recipe(new ItemStack(ModBlock.getTungstenOreBlock()), item("Tungsten Ingot", 3), 60000));
        arc.addRecipe(new Recipe(new ItemStack(ModBlock.getCinnabarOreBlock()), item("Mercury", 3), 60000));
        arc.addRecipe(new Recipe(item("Alloy Dust"), item("Alloy Ingot"), 5000));
        arc.addRecipe(new Recipe(new ItemStack(Blocks.SAND, 2), item("Silicon Ingot", 3), 60000));

        plates.addRecipe(new Recipe(item("Silicon Ingot", 4), item("Silicon Plate"), 10000));
        plates.addRecipe(new Recipe(item("Alloy Ingot"), item("Alloy Plate"), 10000));

        magnetizer.addRecipe(new Recipe(new ItemStack(Items.IRON_INGOT, 2), item("Basic Magnet"), 5000));
        magnetizer.addRecipe(new Recipe(item("Alloy Ingot", 2), item("Advanced Magnet"), 15000));

        smelt(new ItemStack(ModBlock.getTungstenOreBlock()), item("Tungsten Ingot"));
        smelt(item("Tungsten Dust"), item("Tungsten Ingot"));
        smelt(item("Alloy Dust"), item("Alloy Ingot"));
        smelt(item("Silicon Dust"), item("Silicon Ingot"));
        smelt(item("Cinnabar Dust"), item("Mercury"));
    }

    private static void smelt(ItemStack input, ItemStack output) {
        GameRegistry.addSmelting(input, output, 0.3f);
    }
}
