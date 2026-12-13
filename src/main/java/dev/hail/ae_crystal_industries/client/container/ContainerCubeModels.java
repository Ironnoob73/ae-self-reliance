package dev.hail.ae_crystal_industries.client.container;

import appeng.hooks.BuiltInModelHooks;
import dev.hail.ae_crystal_industries.AeCrystalIndustriesMod;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * By Deepseek V4.1 flash
 * Registers the connected formed models for the container blocks. The model IDs intentionally use AE2's namespace
 * because AE2's built-in model hook only resolves models from that namespace.
 */
public final class ContainerCubeModels {

    private static final Material RING_CORNER = material("ring_corner");
    private static final Material RING_HOR = material("ring_side_hor");
    private static final Material RING_VER = material("ring_side_ver");

    private ContainerCubeModels() {
    }

    public static void init() {
        register("unit", "inner_unit", null);

        register("storage_1k", "inner_storage", "light_1k");
        register("storage_4k", "inner_storage", "light_4k");
        register("storage_16k", "inner_storage", "light_16k");
        register("storage_64k", "inner_storage", "light_64k");
        register("storage_256k", "inner_storage", "light_256k");

        register("access", "inner_access", "light_access");
        register("interface", "inner_interface", "light_interface");
    }

    private static void register(String blockPath, String baseTexture, @Nullable String lightTexture) {
        ResourceLocation modelId = ResourceLocation.fromNamespaceAndPath("ae2",
                "block/container/" + blockPath + "_formed");
        Material base = material(baseTexture);
        Material light = lightTexture != null ? material(lightTexture) : null;

        BuiltInModelHooks.addBuiltInModel(modelId, new ContainerCubeModel(spriteGetter ->
                new ContainerCubeBakedModel(
                        spriteGetter.apply(RING_CORNER),
                        spriteGetter.apply(RING_HOR),
                        spriteGetter.apply(RING_VER),
                        spriteGetter.apply(base),
                        light != null ? spriteGetter.apply(light) : null)));
    }

    private static Material material(String name) {
        return new Material(TextureAtlas.LOCATION_BLOCKS,
                AeCrystalIndustriesMod.resourceLocation("block/container/" + name));
    }
}
