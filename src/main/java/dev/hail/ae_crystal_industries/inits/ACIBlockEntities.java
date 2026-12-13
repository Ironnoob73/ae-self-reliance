package dev.hail.ae_crystal_industries.inits;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber.BlastingSimulationChamberBlockEntity;
import dev.hail.ae_crystal_industries.blocks.container.ContainerAccessUnitBlockEntity;
import dev.hail.ae_crystal_industries.blocks.container.ContainerBlockEntity;
import dev.hail.ae_crystal_industries.blocks.container.ContainerInterfaceBlockEntity;
import dev.hail.ae_crystal_industries.blocks.container.ContainerStorageUnitBlockEntity;
import dev.hail.ae_crystal_industries.blocks.energy_interface.EnergyInterfaceBlockEntity;
import dev.hail.ae_crystal_industries.blocks.sunlight_resonance_generator.SunlightResonanceGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

@SuppressWarnings("unused")
public final class ACIBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister
            .create(Registries.BLOCK_ENTITY_TYPE, AeCrystalIndustriesMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastingSimulationChamberBlockEntity>> BLASTING_SIMULATION_CHAMBER = create(
            "blasting_simulation_chamber_entity",
            BlastingSimulationChamberBlockEntity.class,
            BlastingSimulationChamberBlockEntity::new,
            ACIBlocks.BLASTING_SIMULATION_CHAMBER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SunlightResonanceGeneratorBlockEntity>> SUNLIGHT_RESONANCE_GENERATOR = create(
            "sunlight_resonance_generator_entity",
            SunlightResonanceGeneratorBlockEntity.class,
            SunlightResonanceGeneratorBlockEntity::new,
            ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyInterfaceBlockEntity>> ENERGY_INTERFACE = create(
            "energy_interface_entity",
            EnergyInterfaceBlockEntity.class,
            EnergyInterfaceBlockEntity::new,
            ACIBlocks.ENERGY_INTERFACE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContainerBlockEntity>> CONTAINER_UNIT = create(
            "container_unit_entity",
            ContainerBlockEntity.class,
            ContainerBlockEntity::new,
            ACIBlocks.CONTAINER_UNIT);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContainerStorageUnitBlockEntity>> CONTAINER_STORAGE = create(
            "container_storage_entity",
            ContainerStorageUnitBlockEntity.class,
            ContainerStorageUnitBlockEntity::new,
            ACIBlocks.CONTAINER_STORAGE_1K,
            ACIBlocks.CONTAINER_STORAGE_4K,
            ACIBlocks.CONTAINER_STORAGE_16K,
            ACIBlocks.CONTAINER_STORAGE_64K,
            ACIBlocks.CONTAINER_STORAGE_256K);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContainerAccessUnitBlockEntity>> CONTAINER_ACCESS = create(
            "container_access_entity",
            ContainerAccessUnitBlockEntity.class,
            ContainerAccessUnitBlockEntity::new,
            ACIBlocks.CONTAINER_ACCESS);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContainerInterfaceBlockEntity>> CONTAINER_INTERFACE = create(
            "container_interface_entity",
            ContainerInterfaceBlockEntity.class,
            ContainerInterfaceBlockEntity::new,
            ACIBlocks.CONTAINER_INTERFACE);

    private ACIBlockEntities() {
    }

    public static void init() {
    }

    @FunctionalInterface
    private interface BlockEntityFactory<T extends AEBaseBlockEntity> {
        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }

    @SafeVarargs
    private static <T extends AEBaseBlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> create(
            String id,
            Class<T> entityClass,
            BlockEntityFactory<T> factory,
            DeferredBlock<?>... blocks) {
        return BLOCK_ENTITY_TYPES.register(id, () -> {
            AtomicReference<BlockEntityType<T>> typeHolder = new AtomicReference<>();
            Block[] registeredBlocks = Arrays.stream(blocks).map(DeferredBlock::get).toArray(Block[]::new);

            BlockEntityType<T> type = BlockEntityType.Builder.of(
                    (pos, state) -> factory.create(typeHolder.get(), pos, state),
                    registeredBlocks).build(null);
            typeHolder.set(type);

            AEBaseBlockEntity.registerBlockEntityItem(type, registeredBlocks[0].asItem());

            for (Block block : registeredBlocks) {
                @SuppressWarnings("unchecked")
                AEBaseEntityBlock<T> baseBlock = (AEBaseEntityBlock<T>) block;
                baseBlock.setBlockEntity(entityClass, type, null, null);
            }

            return type;
        });
    }
}
