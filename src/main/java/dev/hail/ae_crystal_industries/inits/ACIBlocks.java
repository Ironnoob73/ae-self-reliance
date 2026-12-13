package dev.hail.ae_crystal_industries.inits;

import appeng.block.AEBaseBlockItem;
import appeng.decorative.AEDecorativeBlock;
import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber.BlastingSimulationChamberBlock;
import dev.hail.ae_crystal_industries.blocks.container.ContainerAccessUnitBlock;
import dev.hail.ae_crystal_industries.blocks.container.ContainerInterfaceBlock;
import dev.hail.ae_crystal_industries.blocks.container.ContainerStorageUnitBlock;
import dev.hail.ae_crystal_industries.blocks.container.ContainerUnitBlock;
import dev.hail.ae_crystal_industries.blocks.energy_interface.EnergyInterfaceBlock;
import dev.hail.ae_crystal_industries.blocks.sunlight_resonance_generator.SunlightResonanceGeneratorBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.BiFunction;
import java.util.function.Supplier;

import static appeng.block.AEBaseBlock.stoneProps;

public final class ACIBlocks {

    private static final BlockBehaviour.Properties QUARTZ_PROPERTIES = stoneProps().mapColor(MapColor.COLOR_CYAN)
            .strength(3, 5).requiresCorrectToolForDrops();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AeCrystalIndustriesMod.MOD_ID);

    public static final DeferredBlock<Block> INTACT_BUDDING_QUARTZ = registerBlock(
            "intact_budding_quartz",
            () -> new AEDecorativeBlock(QUARTZ_PROPERTIES),
            AEBaseBlockItem::new);

    public static final DeferredBlock<BlastingSimulationChamberBlock> BLASTING_SIMULATION_CHAMBER = registerBlock(
            "blasting_simulation_chamber",
            BlastingSimulationChamberBlock::new,
            AEBaseBlockItem::new);

    public static final DeferredBlock<SunlightResonanceGeneratorBlock> SUNLIGHT_RESONANCE_GENERATOR = registerBlock(
            "sunlight_resonance_generator",
            SunlightResonanceGeneratorBlock::new,
            AEBaseBlockItem::new);

    public static final DeferredBlock<EnergyInterfaceBlock> ENERGY_INTERFACE = registerBlock(
            "energy_interface",
            EnergyInterfaceBlock::new,
            AEBaseBlockItem::new);

    // Container blocks. 1k stores 1024 items, 4k stores 4096 items, and so on.
    public static final DeferredBlock<ContainerUnitBlock> CONTAINER_UNIT = registerBlock(
            "container_unit",
            ContainerUnitBlock::new,
            AEBaseBlockItem::new);

    public static final DeferredBlock<ContainerStorageUnitBlock> CONTAINER_STORAGE_1K = registerContainerStorage(
            "container_storage_1k", 1024);
    public static final DeferredBlock<ContainerStorageUnitBlock> CONTAINER_STORAGE_4K = registerContainerStorage(
            "container_storage_4k", 4096);
    public static final DeferredBlock<ContainerStorageUnitBlock> CONTAINER_STORAGE_16K = registerContainerStorage(
            "container_storage_16k", 16384);
    public static final DeferredBlock<ContainerStorageUnitBlock> CONTAINER_STORAGE_64K = registerContainerStorage(
            "container_storage_64k", 65536);
    public static final DeferredBlock<ContainerStorageUnitBlock> CONTAINER_STORAGE_256K = registerContainerStorage(
            "container_storage_256k", 262144);

    public static final DeferredBlock<ContainerAccessUnitBlock> CONTAINER_ACCESS = registerBlock(
            "container_access",
            ContainerAccessUnitBlock::new,
            AEBaseBlockItem::new);

    public static final DeferredBlock<ContainerInterfaceBlock> CONTAINER_INTERFACE = registerBlock(
            "container_interface",
            ContainerInterfaceBlock::new,
            AEBaseBlockItem::new);

    private ACIBlocks() {
    }

    private static DeferredBlock<ContainerStorageUnitBlock> registerContainerStorage(String id, long capacity) {
        return registerBlock(id, () -> new ContainerStorageUnitBlock(capacity), AEBaseBlockItem::new);
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(
            String id,
            Supplier<T> blockSupplier,
            BiFunction<Block, Item.Properties, BlockItem> itemFactory) {
        DeferredBlock<T> block = BLOCKS.register(id, blockSupplier);
        ACIItems.ITEMS.register(id, () -> itemFactory.apply(block.get(), new Item.Properties()));
        return block;
    }

    public static void init() {
    }
}
