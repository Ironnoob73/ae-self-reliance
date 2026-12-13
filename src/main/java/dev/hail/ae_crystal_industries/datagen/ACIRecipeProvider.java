package dev.hail.ae_crystal_industries.datagen;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import dev.hail.ae_crystal_industries.inits.ACIItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

// Init by Deepseek V4.1 flash
public class ACIRecipeProvider extends RecipeProvider {

    public ACIRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput recipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIBlocks.CONTAINER_UNIT.get(), 4)
                .define('a', Tags.Items.INGOTS_IRON)
                .define('b', Tags.Items.GLASS_BLOCKS)
                .define('c', CompoundIngredient.of(
                        Ingredient.of(Tags.Items.CHESTS_WOODEN),
                        Ingredient.of(Tags.Items.BARRELS_WOODEN)))
                .define('d', ACIItems.INTEGRATED_PROCESSOR)
                .pattern("aba")
                .pattern("cdc")
                .pattern("aba")
                .unlockedBy("has_integrated_processor", has(ACIItems.INTEGRATED_PROCESSOR))
                .save(recipeOutput, modLoc("network/container/container_unit"));

        storageRecipe(recipeOutput, "container_storage_1k", ACIBlocks.CONTAINER_STORAGE_1K.get(),
                ACIItems.PHYSICAL_CELL_COMPONENT_1K);
        storageRecipe(recipeOutput, "container_storage_4k", ACIBlocks.CONTAINER_STORAGE_4K.get(),
                ACIItems.PHYSICAL_CELL_COMPONENT_4K);
        storageRecipe(recipeOutput, "container_storage_16k", ACIBlocks.CONTAINER_STORAGE_16K.get(),
                ACIItems.PHYSICAL_CELL_COMPONENT_16K);
        storageRecipe(recipeOutput, "container_storage_64k", ACIBlocks.CONTAINER_STORAGE_64K.get(),
                ACIItems.PHYSICAL_CELL_COMPONENT_64K);
        storageRecipe(recipeOutput, "container_storage_256k", ACIBlocks.CONTAINER_STORAGE_256K.get(),
                ACIItems.PHYSICAL_CELL_COMPONENT_256K);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIBlocks.CONTAINER_ACCESS.get())
                .requires(ACIBlocks.CONTAINER_UNIT.get())
                .requires(AEBlocks.CRYSTAL_RESONANCE_GENERATOR)
                .unlockedBy("has_container_unit", has(ACIBlocks.CONTAINER_UNIT.get()))
                .save(recipeOutput, modLoc("network/container/container_access"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIBlocks.CONTAINER_INTERFACE.get())
                .requires(ACIBlocks.CONTAINER_UNIT.get())
                .requires(AEParts.STORAGE_BUS)
                .unlockedBy("has_container_unit", has(ACIBlocks.CONTAINER_UNIT.get()))
                .save(recipeOutput, modLoc("network/container/container_interface"));
    }

    private void storageRecipe(RecipeOutput recipeOutput, String id, ItemLike result, ItemLike component) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(ACIBlocks.CONTAINER_UNIT.get())
                .requires(component)
                .unlockedBy("has_container_unit", has(ACIBlocks.CONTAINER_UNIT.get()))
                .save(recipeOutput, modLoc("network/container/" + id));
    }

    private static ResourceLocation modLoc(String path) {
        return ResourceLocation.fromNamespaceAndPath(AeCrystalIndustriesMod.MOD_ID, path);
    }
}
