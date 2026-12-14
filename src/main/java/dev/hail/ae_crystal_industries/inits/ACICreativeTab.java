package dev.hail.ae_crystal_industries.inits;

import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ACICreativeTab {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, AeCrystalIndustriesMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("tab.ae_crystal_industries"))
                    .icon(() -> ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR.get().asItem().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ACIItems.TACTICAL_PANCAKE.get());
                        output.accept(ACIItems.AMETHYST_FIBER.get());
                        output.accept(ACIItems.INTEGRATED_PROCESSOR_PRESS.get());
                        output.accept(ACIItems.INDUSTRY_PROCESSOR_PRESS.get());
                        output.accept(ACIItems.PRINTED_INTEGRATED_PROCESSOR.get());
                        output.accept(ACIItems.PRINTED_INDUSTRY_PROCESSOR.get());
                        output.accept(ACIItems.INTEGRATED_PROCESSOR.get());
                        output.accept(ACIItems.INDUSTRY_PROCESSOR.get());
                        output.accept(ACIItems.INGREDIENT_CARD.get());
                        output.accept(ACIItems.WATER_INGREDIENT_CARD.get());
                        output.accept(ACIItems.PHYSICAL_CELL_COMPONENT_1K.get());
                        output.accept(ACIItems.PHYSICAL_CELL_COMPONENT_4K.get());
                        output.accept(ACIItems.PHYSICAL_CELL_COMPONENT_16K.get());
                        output.accept(ACIItems.PHYSICAL_CELL_COMPONENT_64K.get());
                        output.accept(ACIItems.PHYSICAL_CELL_COMPONENT_256K.get());
                        output.accept(ACIBlocks.INTACT_BUDDING_QUARTZ.get());
                        output.accept(ACIBlocks.BLASTING_SIMULATION_CHAMBER.get());
                        output.accept(ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR.get());
                        output.accept(ACIBlocks.ENERGY_INTERFACE.get());
                        output.accept(ACIItems.ENERGY_INTERFACE_PART.get());
                        output.accept(ACIBlocks.CONTAINER_UNIT.get());
                        output.accept(ACIBlocks.CONTAINER_STORAGE_1K.get());
                        output.accept(ACIBlocks.CONTAINER_STORAGE_4K.get());
                        output.accept(ACIBlocks.CONTAINER_STORAGE_16K.get());
                        output.accept(ACIBlocks.CONTAINER_STORAGE_64K.get());
                        output.accept(ACIBlocks.CONTAINER_STORAGE_256K.get());
                        output.accept(ACIBlocks.CONTAINER_ACCESS.get());
                        output.accept(ACIBlocks.CONTAINER_INTERFACE.get());
                    })
                    .build());

    private ACICreativeTab() {
    }

    public static void init() {
    }
}
