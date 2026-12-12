package dev.hail.ae_crystal_industries.inits;

import com.mojang.serialization.Codec;
import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * Data-pack driven values attached to registry objects.
 */
public final class ACIDataMaps {
    /**
     * Number of gunpowder charges an item adds to the blasting simulation chamber's internal cache
     * when it is consumed as fuel.
     * <p>
     * The values are read from {@code data/<namespace>/data_maps/item/blasting_fuel.json}, so a data
     * pack can add or change fuel items without code changes. The mod ships the vanilla defaults:
     * TNT adds 10 charges and AE2's Tiny TNT adds 4 charges. Data map tags are supported as well,
     * which allows adding every item of a tag at once.
     */
    public static final DataMapType<Item, Integer> BLASTING_FUEL = DataMapType.builder(
            AeCrystalIndustriesMod.resourceLocation("blasting_fuel"),
            Registries.ITEM,
            Codec.INT)
            .build();

    private ACIDataMaps() {
    }

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(BLASTING_FUEL);
    }
}
