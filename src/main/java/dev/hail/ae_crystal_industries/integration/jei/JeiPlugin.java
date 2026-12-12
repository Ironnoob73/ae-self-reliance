package dev.hail.ae_crystal_industries.integration.jei;

import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@mezz.jei.api.JeiPlugin
public class JeiPlugin implements IModPlugin {
    @Nullable
    private static IJeiRuntime runtime;

    public JeiPlugin() {
    }

    public @NotNull ResourceLocation getPluginUid() {
        return AeCrystalIndustriesMod.resourceLocation("jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /**
     * Opens the JEI recipe page of the given recipe type. This is a no-op while the JEI runtime is
     * not available (for example on the title screen or on a dedicated server).
     */
    public static void showRecipes(RecipeType<?> category) {
        IJeiRuntime jeiRuntime = runtime;
        if (jeiRuntime != null) {
            jeiRuntime.getGuiRuntime().getRecipesGui().showTypes(List.of(category));
        }
    }
}
