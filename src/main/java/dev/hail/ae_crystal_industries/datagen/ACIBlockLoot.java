package dev.hail.ae_crystal_industries.datagen;

import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

// Init by Deepseek V4.1 flash
public class ACIBlockLoot extends BlockLootSubProvider {

    public ACIBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.VANILLA_SET, registries);
    }

    @Override
    protected void generate() {
        dropSelf(ACIBlocks.INTACT_BUDDING_QUARTZ.get());
        dropSelf(ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR.get());
        dropSelf(ACIBlocks.ENERGY_INTERFACE.get());
        dropSelf(ACIBlocks.BLASTING_SIMULATION_CHAMBER.get());
        dropSelf(ACIBlocks.CONTAINER_UNIT.get());
        dropSelf(ACIBlocks.CONTAINER_STORAGE_1K.get());
        dropSelf(ACIBlocks.CONTAINER_STORAGE_4K.get());
        dropSelf(ACIBlocks.CONTAINER_STORAGE_16K.get());
        dropSelf(ACIBlocks.CONTAINER_STORAGE_64K.get());
        dropSelf(ACIBlocks.CONTAINER_STORAGE_256K.get());
        dropSelf(ACIBlocks.CONTAINER_ACCESS.get());
        dropSelf(ACIBlocks.CONTAINER_INTERFACE.get());
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return List.of(
                ACIBlocks.INTACT_BUDDING_QUARTZ.get(),
                ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR.get(),
                ACIBlocks.ENERGY_INTERFACE.get(),
                ACIBlocks.BLASTING_SIMULATION_CHAMBER.get(),
                ACIBlocks.CONTAINER_UNIT.get(),
                ACIBlocks.CONTAINER_STORAGE_1K.get(),
                ACIBlocks.CONTAINER_STORAGE_4K.get(),
                ACIBlocks.CONTAINER_STORAGE_16K.get(),
                ACIBlocks.CONTAINER_STORAGE_64K.get(),
                ACIBlocks.CONTAINER_STORAGE_256K.get(),
                ACIBlocks.CONTAINER_ACCESS.get(),
                ACIBlocks.CONTAINER_INTERFACE.get());
    }
}
