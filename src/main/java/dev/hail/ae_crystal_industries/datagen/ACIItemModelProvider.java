package dev.hail.ae_crystal_industries.datagen;

import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import dev.hail.ae_crystal_industries.inits.ACIItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ACIItemModelProvider extends ItemModelProvider {

    public ACIItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AeCrystalIndustriesMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ACIItems.TACTICAL_PANCAKE.get());
        basicItem(ACIItems.AMETHYST_FIBER.get());
        basicItem(ACIItems.INTEGRATED_PROCESSOR_PRESS.get());
        basicItem(ACIItems.INDUSTRY_PROCESSOR_PRESS.get());
        basicItem(ACIItems.PRINTED_INTEGRATED_PROCESSOR.get());
        basicItem(ACIItems.PRINTED_INDUSTRY_PROCESSOR.get());
        basicItem(ACIItems.INTEGRATED_PROCESSOR.get());
        basicItem(ACIItems.INDUSTRY_PROCESSOR.get());
        basicItem(ACIItems.INGREDIENT_CARD.get());
        basicItem(ACIItems.WATER_INGREDIENT_CARD.get());
        basicItem(ACIItems.PHYSICAL_CELL_COMPONENT_1K.get());
        basicItem(ACIItems.PHYSICAL_CELL_COMPONENT_4K.get());
        basicItem(ACIItems.PHYSICAL_CELL_COMPONENT_16K.get());
        basicItem(ACIItems.PHYSICAL_CELL_COMPONENT_64K.get());
        basicItem(ACIItems.PHYSICAL_CELL_COMPONENT_256K.get());
    }
}
