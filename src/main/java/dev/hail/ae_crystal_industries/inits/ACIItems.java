package dev.hail.ae_crystal_industries.inits;

import appeng.api.parts.PartModels;
import appeng.items.materials.MaterialItem;
import appeng.items.materials.UpgradeCardItem;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import dev.hail.ae_crystal_industries.blocks.energy_interface.EnergyInterfacePart;
import dev.hail.ae_crystal_industries.items.TacticalPancakeItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item registry of this mod.
 */
public final class ACIItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AeCrystalIndustriesMod.MOD_ID);

    public static final DeferredItem<Item> TACTICAL_PANCAKE = ITEMS.register("tactical_pancake",
            () -> new TacticalPancakeItem(new Item.Properties().food((new FoodProperties.Builder()).nutrition(9).saturationModifier(0.75F)
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 36000, 1), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 36000, 1), 1.0F).build())));

    public static final DeferredItem<MaterialItem> AMETHYST_FIBER = simpleMaterialItem("amethyst_fiber");

    public static final DeferredItem<MaterialItem> INTEGRATED_PROCESSOR_PRESS = simpleMaterialItem("integrated_processor_press");

    public static final DeferredItem<MaterialItem> INDUSTRY_PROCESSOR_PRESS = simpleMaterialItem("industry_processor_press");

    public static final DeferredItem<MaterialItem> PRINTED_INTEGRATED_PROCESSOR = simpleMaterialItem("printed_integrated_processor");

    public static final DeferredItem<MaterialItem> PRINTED_INDUSTRY_PROCESSOR = simpleMaterialItem("printed_industry_processor");

    public static final DeferredItem<MaterialItem> INTEGRATED_PROCESSOR = simpleMaterialItem("integrated_processor");

    public static final DeferredItem<MaterialItem> INDUSTRY_PROCESSOR = simpleMaterialItem("industry_processor");

    public static final DeferredItem<MaterialItem> INGREDIENT_CARD = simpleMaterialItem("ingredient_card");

    public static final DeferredItem<UpgradeCardItem> WATER_INGREDIENT_CARD = ITEMS.register("water_ingredient_card",
            () ->  new UpgradeCardItem(new Item.Properties()));

    public static final DeferredItem<MaterialItem> PHYSICAL_CELL_COMPONENT_1K = simpleMaterialItem("physical_cell_component_1k");

    public static final DeferredItem<MaterialItem> PHYSICAL_CELL_COMPONENT_4K = simpleMaterialItem("physical_cell_component_4k");

    public static final DeferredItem<MaterialItem> PHYSICAL_CELL_COMPONENT_16K = simpleMaterialItem("physical_cell_component_16k");

    public static final DeferredItem<MaterialItem> PHYSICAL_CELL_COMPONENT_64K = simpleMaterialItem("physical_cell_component_64k");

    public static final DeferredItem<MaterialItem> PHYSICAL_CELL_COMPONENT_256K = simpleMaterialItem("physical_cell_component_256k");

    public static final DeferredItem<PartItem<EnergyInterfacePart>> ENERGY_INTERFACE_PART = ITEMS.register(
            "energy_interface_part",
            () -> new PartItem<>(new Item.Properties(), EnergyInterfacePart.class, EnergyInterfacePart::new));

    private ACIItems() {
    }

    private static DeferredItem<MaterialItem> simpleMaterialItem(String id){
        return ITEMS.register(id,() ->  new MaterialItem(new Item.Properties()));
    }

    /**
     * Called during mod construction, before item registration. Registers the cable part models early enough for AE2
     * (the model set is frozen when the client registers additional models).
     */
    public static void init() {
        PartModels.registerModels(PartModelsHelper.createModels(EnergyInterfacePart.class));
    }
}
