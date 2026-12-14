package dev.hail.ae_crystal_industries.datagen;

import appeng.datagen.providers.tags.BlockTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

// Init by Deepseek V4.1 flash
public final class ACIDataGenerators {

    private ACIDataGenerators() {
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        generator.addProvider(event.includeClient(),
                new ACIBlockStateProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(),
                new ACIItemModelProvider(output, existingFileHelper));
        generator.addProvider(event.includeServer(),
                new ACIRecipeProvider(output, registries));
        generator.addProvider(event.includeServer(),
                new LootTableProvider(output, Set.of(), List.of(
                        new LootTableProvider.SubProviderEntry(ACIBlockLoot::new, LootContextParamSets.BLOCK)),
                        registries));
        var blockTagsProvider = generator.addProvider(event.includeServer(),
                new ACIBlockTagsProvider(output, registries, existingFileHelper));
        generator.addProvider(event.includeServer(),
                new ACIItemTagsProvider(output, registries, blockTagsProvider.contentsGetter()));
    }
}
