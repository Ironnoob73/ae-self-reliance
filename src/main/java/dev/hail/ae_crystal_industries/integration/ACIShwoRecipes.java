package dev.hail.ae_crystal_industries.integration;

import appeng.recipes.AERecipeTypes;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.hail.ae_crystal_industries.integration.jei.JeiPlugin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.fml.ModList;

/**
 * Opens the recipe viewer page that belongs to one of the recipes processed by this mod's machines.
 * <p>
 * EMI and JEI are both optional, so every reference to their APIs is guarded by a mod-loaded check.
 * EMI is preferred when both mods are installed, because EMI hides JEI while it is active.
 */
public final class ACIShwoRecipes {
    private static final String EMI_MOD_ID = "emi";
    private static final String JEI_MOD_ID = "jei";

    /**
     * Category id of AE2's built-in EMI integration for in-world transformation recipes.
     * AE2's {@code EmiTransformRecipe} class is package-private, so the category is looked up by id.
     */
    private static final ResourceLocation EMI_TRANSFORM_CATEGORY = ResourceLocation.fromNamespaceAndPath("ae2",
            "item_transformation");

    private ACIShwoRecipes() {
    }

    /**
     * Shows the recipe category of the given recipe type in the installed recipe viewer.
     * <p>
     * Currently only AE2's in-world transformation recipes (explosion and fluid circumstances) are
     * supported, as those are the recipes processed by the blasting simulation chamber.
     */
    public static void show(RecipeType<?> recipeType) {
        if (!AERecipeTypes.TRANSFORM.equals(recipeType)) {
            return;
        }

        if (ModList.get().isLoaded(EMI_MOD_ID)) {
            showTransformInEmi();
        } else if (ModList.get().isLoaded(JEI_MOD_ID)) {
            showTransformInJei();
        }
    }

    private static void showTransformInEmi() {
        for (EmiRecipeCategory category : EmiApi.getRecipeManager().getCategories()) {
            if (EMI_TRANSFORM_CATEGORY.equals(category.getId())) {
                EmiApi.displayRecipeCategory(category);
                return;
            }
        }
    }

    private static void showTransformInJei() {
        // This is the same JEI recipe type that AE2's JEI integration registers for the category,
        // so it works without a hard dependency on the integration mod's classes.
        JeiPlugin.showRecipes(mezz.jei.api.recipe.RecipeType.createFromVanilla(AERecipeTypes.TRANSFORM));
    }
}
