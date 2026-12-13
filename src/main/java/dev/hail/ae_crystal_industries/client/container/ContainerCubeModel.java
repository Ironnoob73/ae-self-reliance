package dev.hail.ae_crystal_industries.client.container;

import appeng.client.render.BasicUnbakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * By Deepseek V4.1 flash
 * Unbaked model that creates a {@link ContainerCubeBakedModel} with the sprites supplied by the model loader.
 */
public class ContainerCubeModel implements BasicUnbakedModel {

    private final ModelFactory factory;

    public ContainerCubeModel(ModelFactory factory) {
        this.factory = factory;
    }

    @Nullable
    @Override
    public BakedModel bake(ModelBaker loader, Function<Material, TextureAtlasSprite> spriteGetter,
            ModelState modelState) {
        return this.factory.create(spriteGetter);
    }

    @FunctionalInterface
    public interface ModelFactory {
        BakedModel create(Function<Material, TextureAtlasSprite> spriteGetter);
    }
}
