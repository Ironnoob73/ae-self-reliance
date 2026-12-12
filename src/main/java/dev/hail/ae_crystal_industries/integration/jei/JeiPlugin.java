package dev.hail.ae_crystal_industries.integration.jei;

import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@mezz.jei.api.JeiPlugin
public class JeiPlugin implements IModPlugin {
    private static IJeiRuntime runtime;
    public JeiPlugin() {
    }

    public @NotNull ResourceLocation getPluginUid() {
        return AeCrystalIndustriesMod.resourceLocation("jei_plugin");
    }

    public static void showRecipes(RecipeType<?> category) {
        runtime.getGuiRuntime().getRecipesGui().showTypes(List.of(category));
    }
}
