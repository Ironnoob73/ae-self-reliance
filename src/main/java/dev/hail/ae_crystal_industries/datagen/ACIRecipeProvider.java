package dev.hail.ae_crystal_industries.datagen;

import appeng.core.AppEng;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.datagen.providers.tags.ConventionTags;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import dev.hail.ae_crystal_industries.inits.ACIItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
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
        InscriberRecipeBuilder.inscribe(Tags.Items.EGGS, ACIItems.TACTICAL_PANCAKE, 1)
                .setTop(Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "flours/wheat"))))
                .setBottom(Ingredient.of(Tags.Items.BUCKETS_MILK))
                .setMode(InscriberProcessType.PRESS)
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("inscriber/tactical_pancake"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIItems.INTEGRATED_PROCESSOR_PRESS)
                .requires(Tags.Items.STORAGE_BLOCKS_IRON)
                .requires(ConventionTags.QUARTZ_KNIFE)
                .unlockedBy("has_knife", has(ConventionTags.QUARTZ_KNIFE))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/integrated_processor_press"));

        InscriberRecipeBuilder.inscribe(Items.IRON_BLOCK, ACIItems.INTEGRATED_PROCESSOR_PRESS, 1)
                .setTop(Ingredient.of(ACIItems.INTEGRATED_PROCESSOR_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("inscriber/integrated_processor_press"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIItems.INDUSTRY_PROCESSOR_PRESS)
                .define('a', Tags.Items.INGOTS_IRON)
                .define('b', AEItems.ENGINEERING_PROCESSOR_PRESS)
                .pattern(" a ")
                .pattern("aba")
                .pattern(" a ")
                .unlockedBy("has_engineering_processor_press", has(AEItems.ENGINEERING_PROCESSOR_PRESS))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/industry_processor_press"));

        InscriberRecipeBuilder.inscribe(Items.IRON_BLOCK, ACIItems.INDUSTRY_PROCESSOR_PRESS, 1)
                .setTop(Ingredient.of(ACIItems.INDUSTRY_PROCESSOR_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("inscriber/industry_processor_press"));

        InscriberRecipeBuilder.inscribe(Tags.Items.GEMS_AMETHYST, ACIItems.PRINTED_INTEGRATED_PROCESSOR, 1)
                .setTop(Ingredient.of(ACIItems.INTEGRATED_PROCESSOR_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("inscriber/integrated_processor_print"));

        InscriberRecipeBuilder.inscribe(ConventionTags.FLUIX_CRYSTAL, ACIItems.PRINTED_INDUSTRY_PROCESSOR, 1)
                .setTop(Ingredient.of(ACIItems.INTEGRATED_PROCESSOR_PRESS))
                .setMode(InscriberProcessType.INSCRIBE)
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("inscriber/industry_processor_print"));

        InscriberRecipeBuilder.inscribe(Tags.Items.DUSTS_REDSTONE, ACIItems.INTEGRATED_PROCESSOR, 1)
                .setTop(Ingredient.of(ACIItems.PRINTED_INTEGRATED_PROCESSOR))
                .setBottom(Ingredient.of(AEItems.SILICON_PRINT))
                .setMode(InscriberProcessType.PRESS)
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("inscriber/integrated_processor"));

        InscriberRecipeBuilder.inscribe(Tags.Items.DUSTS_REDSTONE, ACIItems.INDUSTRY_PROCESSOR, 1)
                .setTop(Ingredient.of(ACIItems.PRINTED_INDUSTRY_PROCESSOR))
                .setBottom(Ingredient.of(AEItems.SILICON_PRINT))
                .setMode(InscriberProcessType.PRESS)
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("inscriber/industry_processor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIItems.INGREDIENT_CARD.get(), 2)
                .define('a', Tags.Items.GEMS_AMETHYST)
                .define('b', Tags.Items.INGOTS_IRON)
                .define('c', Tags.Items.DUSTS_REDSTONE)
                .define('d', ACIItems.INTEGRATED_PROCESSOR)
                .pattern("ab ")
                .pattern("cdb")
                .pattern("ab ")
                .unlockedBy("has_integrated_processor", has(ACIItems.INTEGRATED_PROCESSOR))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/ingredient_card"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIItems.WATER_INGREDIENT_CARD.get())
                .requires(ACIItems.INGREDIENT_CARD)
                .requires(Tags.Items.BUCKETS_WATER)
                .requires(Tags.Items.BUCKETS_WATER)
                .requires(AEItems.SPATIAL_2_CELL_COMPONENT)
                .unlockedBy("has_ingredient_card", has(ACIItems.INGREDIENT_CARD))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/water_ingredient_card"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIItems.PHYSICAL_CELL_COMPONENT_1K.get(), 4)
                .requires(CompoundIngredient.of(
                        Ingredient.of(Tags.Items.CHESTS),
                        Ingredient.of(Tags.Items.BARRELS)))
                .requires(ACIItems.INTEGRATED_PROCESSOR)
                .requires(Tags.Items.INGOTS_IRON)
                .unlockedBy("has_integrated_processor", has(ACIItems.INTEGRATED_PROCESSOR))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/physical_cell_component_1k"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIItems.PHYSICAL_CELL_COMPONENT_4K.get())
                .define('a', Tags.Items.NUGGETS_IRON)
                .define('b', ACIItems.INTEGRATED_PROCESSOR)
                .define('c', ACIItems.PHYSICAL_CELL_COMPONENT_1K)
                .define('d', CompoundIngredient.of(
                        Ingredient.of(Tags.Items.CHESTS),
                        Ingredient.of(Tags.Items.BARRELS)))
                .pattern("aba")
                .pattern("cdc")
                .pattern("aca")
                .unlockedBy("has_1k_physical_cell", has(ACIItems.PHYSICAL_CELL_COMPONENT_1K))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/physical_cell_component_4k"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIItems.PHYSICAL_CELL_COMPONENT_16K.get())
                .define('a', Tags.Items.NUGGETS_GOLD)
                .define('b', ACIItems.INTEGRATED_PROCESSOR)
                .define('c', ACIItems.PHYSICAL_CELL_COMPONENT_4K)
                .define('d', CompoundIngredient.of(
                        Ingredient.of(Tags.Items.CHESTS),
                        Ingredient.of(Tags.Items.BARRELS)))
                .pattern("aba")
                .pattern("cdc")
                .pattern("aca")
                .unlockedBy("has_4k_physical_cell", has(ACIItems.PHYSICAL_CELL_COMPONENT_4K))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/physical_cell_component_16k"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIItems.PHYSICAL_CELL_COMPONENT_64K.get())
                .define('a', Tags.Items.NUGGETS_GOLD)
                .define('b', ACIItems.INTEGRATED_PROCESSOR)
                .define('c', ACIItems.PHYSICAL_CELL_COMPONENT_16K)
                .define('d', CompoundIngredient.of(
                        Ingredient.of(Tags.Items.CHESTS),
                        Ingredient.of(Tags.Items.BARRELS)))
                .pattern("aba")
                .pattern("cdc")
                .pattern("aca")
                .unlockedBy("has_16k_physical_cell", has(ACIItems.PHYSICAL_CELL_COMPONENT_16K))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/physical_cell_component_64k"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIItems.PHYSICAL_CELL_COMPONENT_256K.get())
                .define('a', AEItems.MATTER_BALL)
                .define('b', ACIItems.INTEGRATED_PROCESSOR)
                .define('c', ACIItems.PHYSICAL_CELL_COMPONENT_64K)
                .define('d', CompoundIngredient.of(
                        Ingredient.of(Tags.Items.CHESTS),
                        Ingredient.of(Tags.Items.BARRELS)))
                .pattern("aba")
                .pattern("cdc")
                .pattern("aca")
                .unlockedBy("has_64k_physical_cell", has(ACIItems.PHYSICAL_CELL_COMPONENT_64K))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("materials/physical_cell_component_256k"));


        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, AEItems.CERTUS_QUARTZ_CRYSTAL.get())
                .requires(ACIBlocks.INTACT_BUDDING_QUARTZ.get())
                .unlockedBy("has_intact_budding_quartz", has(ACIBlocks.INTACT_BUDDING_QUARTZ.get()))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("deco/deconstruction_intact_budding_quartz"));

        SingleItemRecipeBuilder.stonecutting(Ingredient.of(AEBlocks.QUARTZ_BLOCK), RecipeCategory.BUILDING_BLOCKS, ACIBlocks.INTACT_BUDDING_QUARTZ)
                .unlockedBy("has_certus_quartz_block", has(AEBlocks.QUARTZ_BLOCK))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("deco/intact_budding_quartz_from_stonecutting"));

        SingleItemRecipeBuilder.stonecutting(Ingredient.of(ACIBlocks.INTACT_BUDDING_QUARTZ), RecipeCategory.BUILDING_BLOCKS, AEBlocks.QUARTZ_BLOCK)
                .unlockedBy("has_intact_budding_quartz", has(ACIBlocks.INTACT_BUDDING_QUARTZ.get()))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("deco/certus_quartz_block_from_stonecutting"));


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR.get())
                .define('a', Tags.Items.INGOTS_IRON)
                .define('b', Blocks.DAYLIGHT_DETECTOR)
                .define('c', AEBlocks.ENERGY_ACCEPTOR)
                .define('d', Tags.Items.INGOTS_GOLD)
                .define('e', Tags.Items.STORAGE_BLOCKS_LAPIS)
                .pattern("ded")
                .pattern("aba")
                .pattern("aca")
                .unlockedBy("has_energy_acceptor", has(AEBlocks.ENERGY_ACCEPTOR))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/blocks/sunlight_resonance_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIBlocks.ENERGY_INTERFACE.get())
                .define('a', Tags.Items.INGOTS_IRON)
                .define('b', AEBlocks.QUARTZ_GLASS)
                .define('c', AEItems.FORMATION_CORE)
                .define('d', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .pattern("aba")
                .pattern("dcd")
                .pattern("aba")
                .unlockedBy("has_formation_core", has(AEItems.FORMATION_CORE))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/blocks/energy_interface"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIItems.ENERGY_INTERFACE_PART.get())
                .requires(ACIBlocks.ENERGY_INTERFACE.get())
                .unlockedBy("has_energy_interface", has(ACIBlocks.ENERGY_INTERFACE.get()))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/blocks/energy_interface_part"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIBlocks.ENERGY_INTERFACE.get())
                .requires(ACIItems.ENERGY_INTERFACE_PART.get())
                .unlockedBy("has_energy_interface_part", has(ACIItems.ENERGY_INTERFACE_PART.get()))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/blocks/energy_interface_alt"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIBlocks.BLASTING_SIMULATION_CHAMBER.get())
                .define('a', Tags.Items.INGOTS_IRON)
                .define('b', Tags.Items.OBSIDIANS)
                .define('c', ACIItems.INDUSTRY_PROCESSOR)
                .pattern("aba")
                .pattern("bcb")
                .pattern("aba")
                .unlockedBy("has_industry_processor", has(ACIItems.INDUSTRY_PROCESSOR))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/blocks/blasting_simulation_chamber"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ACIBlocks.CONTAINER_UNIT.get(), 4)
                .define('a', Tags.Items.INGOTS_IRON)
                .define('b', Tags.Items.GLASS_BLOCKS)
                .define('c', CompoundIngredient.of(
                        Ingredient.of(Tags.Items.CHESTS),
                        Ingredient.of(Tags.Items.BARRELS)))
                .define('d', ACIItems.INTEGRATED_PROCESSOR)
                .pattern("aba")
                .pattern("cdc")
                .pattern("aba")
                .unlockedBy("has_integrated_processor", has(ACIItems.INTEGRATED_PROCESSOR))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/container/container_unit"));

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
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/container/container_access"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ACIBlocks.CONTAINER_INTERFACE.get())
                .requires(ACIBlocks.CONTAINER_UNIT.get())
                .requires(AEParts.STORAGE_BUS)
                .unlockedBy("has_container_unit", has(ACIBlocks.CONTAINER_UNIT.get()))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/container/container_interface"));
    }

    private void storageRecipe(RecipeOutput recipeOutput, String id, ItemLike result, ItemLike component) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(ACIBlocks.CONTAINER_UNIT.get())
                .requires(component)
                .unlockedBy("has_container_unit", has(ACIBlocks.CONTAINER_UNIT.get()))
                .save(recipeOutput, AeCrystalIndustriesMod.resourceLocation("network/container/" + id));
    }
}
