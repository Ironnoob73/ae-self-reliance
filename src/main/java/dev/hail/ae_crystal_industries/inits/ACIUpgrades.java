package dev.hail.ae_crystal_industries.inits;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import net.minecraft.world.item.Items;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public class ACIUpgrades {
    public static void addUpgradesForBlocks(FMLCommonSetupEvent event){
        event.enqueueWork(() -> {
            // The blasting simulation chamber supports acceleration, and the fuzzy card acts as a
            // fallback for non-explosion world interaction recipes. A water bucket enables the
            // water-based recipes found in AE2 itself. The bucket is an upgrade, not a consumable.
            Upgrades.add(AEItems.SPEED_CARD, ACIBlocks.BLASTING_SIMULATION_CHAMBER.get(), 4);
            Upgrades.add(AEItems.FUZZY_CARD, ACIBlocks.BLASTING_SIMULATION_CHAMBER.get(), 1);
            Upgrades.add(Items.WATER_BUCKET, ACIBlocks.BLASTING_SIMULATION_CHAMBER.get(), 1);

            Upgrades.add(AEItems.ENERGY_CARD, ACIBlocks.SUNLIGHT_RESONANCE_GENERATOR.get(), 4);

            // Allow up to four AE2 Energy Cards in both forms. Each card reduces the AE cost per FE by one.
            Upgrades.add(AEItems.ENERGY_CARD, ACIBlocks.ENERGY_INTERFACE.get(), 3);
            Upgrades.add(AEItems.REDSTONE_CARD, ACIBlocks.ENERGY_INTERFACE.get(), 1);
            Upgrades.add(AEItems.ENERGY_CARD, ACIItems.ENERGY_INTERFACE_PART.get(), 3);
            Upgrades.add(AEItems.REDSTONE_CARD, ACIItems.ENERGY_INTERFACE_PART.get(), 1);
        });
    }
}
