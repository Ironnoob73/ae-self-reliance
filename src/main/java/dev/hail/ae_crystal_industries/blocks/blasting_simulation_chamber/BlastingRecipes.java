package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import appeng.recipes.AERecipeTypes;
import appeng.recipes.transform.TransformRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

/**
 * By Deepseek V4.1 Flash 1017
 * Cached, world-interaction recipe snapshot for the blasting simulation chamber.
 * <p>
 * AE2's {@code ae2:transform} recipes are the world-interaction recipes used by this mod. The
 * recipe manager is replaced when a datapack is reloaded, so using it as the cache key is enough
 * to invalidate this cache after {@code /reload}. The cache only lives as long as the recipe
 * manager (weak keys), which prevents leaking an old server instance.
 */
final class BlastingRecipes {
    private static final Map<RecipeManager, BlastingRecipes> CACHE = new WeakHashMap<>();

    private final List<RecipeHolder<TransformRecipe>> explosionRecipes;
    private final List<RecipeHolder<TransformRecipe>> fluidRecipes;
    private final List<Ingredient> explosionIngredients;

    static BlastingRecipes get(Level level) {
        RecipeManager recipeManager = level.getRecipeManager();
        synchronized (CACHE) {
            return CACHE.computeIfAbsent(recipeManager, BlastingRecipes::new);
        }
    }

    private BlastingRecipes(RecipeManager recipeManager) {
        List<RecipeHolder<TransformRecipe>> explosion = new ArrayList<>();
        List<RecipeHolder<TransformRecipe>> fluid = new ArrayList<>();
        List<Ingredient> ingredients = new ArrayList<>();

        for (RecipeHolder<TransformRecipe> holder : recipeManager.getAllRecipesFor(AERecipeTypes.TRANSFORM)) {
            TransformRecipe recipe = holder.value();
            if (recipe.getCircumstance().isExplosion()) {
                explosion.add(holder);
                ingredients.addAll(recipe.getIngredients());
            } else if (recipe.getCircumstance().isFluid()) {
                fluid.add(holder);
            }
        }

        // Make recipe selection deterministic, independent of datapack load order.
        Comparator<RecipeHolder<TransformRecipe>> byId = Comparator.comparing(holder -> holder.id().toString());
        explosion.sort(byId);
        fluid.sort(byId);

        this.explosionRecipes = List.copyOf(explosion);
        this.fluidRecipes = List.copyOf(fluid);
        this.explosionIngredients = List.copyOf(ingredients);
    }

    List<RecipeHolder<TransformRecipe>> explosionRecipes() {
        return explosionRecipes;
    }

    List<RecipeHolder<TransformRecipe>> fluidRecipes() {
        return fluidRecipes;
    }

    /**
     * @return whether the given stack is an ingredient of <em>any</em> explosion world-interaction
     *         recipe. These are the only items that survive the destructive cleanup after a blast.
     */
    boolean isExplosionIngredient(ItemStack stack) {
        for (Ingredient ingredient : explosionIngredients) {
            if (ingredient.test(stack)) {
                return true;
            }
        }
        return false;
    }
}
