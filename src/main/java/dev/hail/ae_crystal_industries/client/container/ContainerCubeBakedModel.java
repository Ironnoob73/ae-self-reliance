package dev.hail.ae_crystal_industries.client.container;

import appeng.client.render.cablebus.CubeBuilder;
import appeng.util.Platform;
import dev.hail.ae_crystal_industries.blocks.container.ContainerCubeModelData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

/**
 * By Deepseek V4.1 flash
 * Connected cube model for formed container blocks. The ring geometry and connection handling are the same as AE2's
 * crafting CPU model; only the textures are the blue-dyed versions belonging to this mod.
 */
public class ContainerCubeBakedModel implements IDynamicBakedModel {

    private static final ChunkRenderTypeSet RENDER_TYPES = ChunkRenderTypeSet.of(RenderType.CUTOUT);

    private final TextureAtlasSprite ringCorner;
    private final TextureAtlasSprite ringHor;
    private final TextureAtlasSprite ringVer;
    private final TextureAtlasSprite baseTexture;
    @Nullable
    private final TextureAtlasSprite lightTexture;

    public ContainerCubeBakedModel(TextureAtlasSprite ringCorner, TextureAtlasSprite ringHor,
            TextureAtlasSprite ringVer, TextureAtlasSprite baseTexture,
            @Nullable TextureAtlasSprite lightTexture) {
        this.ringCorner = ringCorner;
        this.ringHor = ringHor;
        this.ringVer = ringVer;
        this.baseTexture = baseTexture;
        this.lightTexture = lightTexture;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
            ModelData extraData, RenderType renderType) {
        if (side == null) {
            return Collections.emptyList();
        }

        EnumSet<Direction> connections = getConnections(extraData);

        List<BakedQuad> quads = new ArrayList<>();
        CubeBuilder builder = new CubeBuilder(quads);

        builder.setDrawFaces(EnumSet.of(side));

        // Frame the outer edge of the multiblock.
        this.addRing(builder, side, connections);

        // The inner cube extends to the block edge on connected sides, leaving a 3px frame on free sides.
        float x2 = connections.contains(Direction.EAST) ? 16 : 13.01f;
        float x1 = connections.contains(Direction.WEST) ? 0 : 2.99f;

        float y2 = connections.contains(Direction.UP) ? 16 : 13.01f;
        float y1 = connections.contains(Direction.DOWN) ? 0 : 2.99f;

        float z2 = connections.contains(Direction.SOUTH) ? 16 : 13.01f;
        float z1 = connections.contains(Direction.NORTH) ? 0 : 2.99f;

        switch (side) {
            case DOWN, UP -> {
                y1 = 0;
                y2 = 16;
            }
            case NORTH, SOUTH -> {
                z1 = 0;
                z2 = 16;
            }
            case WEST, EAST -> {
                x1 = 0;
                x2 = 16;
            }
        }

        this.addInnerCube(builder, x1, y1, z1, x2, y2, z2);

        return quads;
    }

    private void addRing(CubeBuilder builder, Direction side, EnumSet<Direction> connections) {
        builder.setTexture(this.ringCorner);
        this.addCornerCap(builder, connections, side, Direction.UP, Direction.EAST, Direction.NORTH);
        this.addCornerCap(builder, connections, side, Direction.UP, Direction.EAST, Direction.SOUTH);
        this.addCornerCap(builder, connections, side, Direction.UP, Direction.WEST, Direction.NORTH);
        this.addCornerCap(builder, connections, side, Direction.UP, Direction.WEST, Direction.SOUTH);
        this.addCornerCap(builder, connections, side, Direction.DOWN, Direction.EAST, Direction.NORTH);
        this.addCornerCap(builder, connections, side, Direction.DOWN, Direction.EAST, Direction.SOUTH);
        this.addCornerCap(builder, connections, side, Direction.DOWN, Direction.WEST, Direction.NORTH);
        this.addCornerCap(builder, connections, side, Direction.DOWN, Direction.WEST, Direction.SOUTH);

        for (Direction a : Direction.values()) {
            if (a == side || a == side.getOpposite()) {
                continue;
            }

            if (side.getAxis() != Axis.Y
                    && (a == Direction.NORTH || a == Direction.EAST || a == Direction.WEST
                            || a == Direction.SOUTH)) {
                builder.setTexture(this.ringVer);
            } else if (side.getAxis() == Axis.Y && (a == Direction.EAST || a == Direction.WEST)) {
                builder.setTexture(this.ringVer);
            } else {
                builder.setTexture(this.ringHor);
            }

            if (!connections.contains(a)) {
                float x1 = 0, y1 = 0, z1 = 0, x2 = 16, y2 = 16, z2 = 16;

                switch (a) {
                    case DOWN -> {
                        y1 = 0;
                        y2 = 3;
                    }
                    case UP -> {
                        y1 = 13.0f;
                        y2 = 16;
                    }
                    case WEST -> {
                        x1 = 0;
                        x2 = 3;
                    }
                    case EAST -> {
                        x1 = 13;
                        x2 = 16;
                    }
                    case NORTH -> {
                        z1 = 0;
                        z2 = 3;
                    }
                    case SOUTH -> {
                        z1 = 13;
                        z2 = 16;
                    }
                }

                Direction perpendicular = Platform.rotateAround(a, side);
                for (Direction cornerCandidate : EnumSet.of(perpendicular, perpendicular.getOpposite())) {
                    if (!connections.contains(cornerCandidate)) {
                        switch (cornerCandidate) {
                            case DOWN -> y1 = 3;
                            case UP -> y2 = 13;
                            case NORTH -> z1 = 3;
                            case SOUTH -> z2 = 13;
                            case WEST -> x1 = 3;
                            case EAST -> x2 = 13;
                        }
                    }
                }

                builder.addCube(x1, y1, z1, x2, y2, z2);
            }
        }
    }

    private void addCornerCap(CubeBuilder builder, EnumSet<Direction> connections, Direction side, Direction down,
            Direction west, Direction north) {
        if (connections.contains(down) || connections.contains(west) || connections.contains(north)) {
            return;
        }

        if (side != down && side != west && side != north) {
            return;
        }

        float x1 = west == Direction.WEST ? 0 : 13;
        float y1 = down == Direction.DOWN ? 0 : 13;
        float z1 = north == Direction.NORTH ? 0 : 13;
        float x2 = west == Direction.WEST ? 3 : 16;
        float y2 = down == Direction.DOWN ? 3 : 16;
        float z2 = north == Direction.NORTH ? 3 : 16;
        builder.addCube(x1, y1, z1, x2, y2, z2);
    }

    private void addInnerCube(CubeBuilder builder, float x1, float y1, float z1, float x2, float y2, float z2) {
        builder.setTexture(this.baseTexture);
        builder.addCube(x1, y1, z1, x2, y2, z2);

        if (this.lightTexture != null) {
            builder.setEmissiveMaterial(true);
            builder.setTexture(this.lightTexture);
            builder.addCube(x1, y1, z1, x2, y2, z2);
            builder.setEmissiveMaterial(false);
        }
    }

    private static EnumSet<Direction> getConnections(ModelData modelData) {
        EnumSet<Direction> connections = modelData.get(ContainerCubeModelData.CONNECTIONS);
        if (connections == null) {
            return EnumSet.noneOf(Direction.class);
        }
        return connections;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return this.ringCorner;
    }

    @Override
    public boolean usesBlockLight() {
        return false;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return RENDER_TYPES;
    }
}
