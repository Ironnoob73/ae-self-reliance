package dev.hail.ae_crystal_industries.datagen;

import appeng.datagen.providers.tags.BlockTagsProvider;
import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ACIBlockTagsProvider extends BlockTagsProvider {
    public ACIBlockTagsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper) {
        super(packOutput, registries, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ACIBlocks.INTACT_BUDDING_QUARTZ.get())
                .add(ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR.get())
                .add(ACIBlocks.ENERGY_INTERFACE.get())
                .add(ACIBlocks.BLASTING_SIMULATION_CHAMBER.get())
                .add(ACIBlocks.CONTAINER_UNIT.get())
                .add(ACIBlocks.CONTAINER_STORAGE_1K.get())
                .add(ACIBlocks.CONTAINER_STORAGE_4K.get())
                .add(ACIBlocks.CONTAINER_STORAGE_16K.get())
                .add(ACIBlocks.CONTAINER_STORAGE_64K.get())
                .add(ACIBlocks.CONTAINER_STORAGE_256K.get())
                .add(ACIBlocks.CONTAINER_ACCESS.get())
                .add(ACIBlocks.CONTAINER_INTERFACE.get());
    }
}
