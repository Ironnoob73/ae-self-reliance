package dev.hail.ae_crystal_industries.datagen;

import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import dev.hail.ae_crystal_industries.blocks.container.AbstractContainerBlock;
import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

// Init by Deepseek V4.1 flash
public class ACIBlockStateProvider extends BlockStateProvider {

    public ACIBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AeCrystalIndustriesMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlockWithItem(ACIBlocks.INTACT_BUDDING_QUARTZ.get(), cubeAll(ACIBlocks.INTACT_BUDDING_QUARTZ.get()));
        simpleBlockWithItem(ACIBlocks.ENERGY_INTERFACE.get(), cubeAll(ACIBlocks.ENERGY_INTERFACE.get()));

        containerBlock(ACIBlocks.CONTAINER_UNIT.get(), "unit");
        containerBlock(ACIBlocks.CONTAINER_STORAGE_1K.get(), "storage_1k");
        containerBlock(ACIBlocks.CONTAINER_STORAGE_4K.get(), "storage_4k");
        containerBlock(ACIBlocks.CONTAINER_STORAGE_16K.get(), "storage_16k");
        containerBlock(ACIBlocks.CONTAINER_STORAGE_64K.get(), "storage_64k");
        containerBlock(ACIBlocks.CONTAINER_STORAGE_256K.get(), "storage_256k");
        containerBlock(ACIBlocks.CONTAINER_ACCESS.get(), "access");
        containerBlock(ACIBlocks.CONTAINER_INTERFACE.get(), "interface");
    }

    private void containerBlock(Block block, String alt_path) {
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile unformed = models().cubeAll(path, modLoc("block/container/" + alt_path));
        // The formed model is a client-side built-in model (see ContainerCubeModels). Its geometry depends on the
        // neighboring container blocks, so it cannot be represented by a normal cube_all JSON model.
        ModelFile formed = new ModelFile.UncheckedModelFile(
                ResourceLocation.fromNamespaceAndPath("ae2", "block/container/" + alt_path + "_formed"));

        getVariantBuilder(block)
                .partialState().with(AbstractContainerBlock.FORMED, false)
                .modelForState().modelFile(unformed).addModel()
                .partialState().with(AbstractContainerBlock.FORMED, true)
                .modelForState().modelFile(formed).addModel();

        itemModels().withExistingParent(path, modLoc("block/" + path));
    }
}
