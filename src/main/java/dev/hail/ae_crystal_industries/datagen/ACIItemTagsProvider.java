package dev.hail.ae_crystal_industries.datagen;

import appeng.core.definitions.AEItems;
import appeng.datagen.providers.tags.ConventionTags;
import dev.hail.ae_crystal_industries.inits.ACIItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ACIItemTagsProvider extends ItemTagsProvider {
    public ACIItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags) {
        super(output, lookupProvider, blockTags);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        tag(ConventionTags.INSCRIBER_PRESSES)
                .add(ACIItems.INTEGRATED_PROCESSOR_PRESS.asItem())
                .add(ACIItems.INDUSTRY_PROCESSOR_PRESS.asItem());
    }
}
