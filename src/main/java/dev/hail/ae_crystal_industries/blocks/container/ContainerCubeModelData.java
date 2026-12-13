package dev.hail.ae_crystal_industries.blocks.container;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

import java.util.EnumSet;

/**
 * Model data used by the connected container cube model. It contains the sides of the block that touch another
 * container block, which is used to draw the same ring frame that AE2's crafting CPU uses.
 */
public final class ContainerCubeModelData {

    public static final ModelProperty<EnumSet<Direction>> CONNECTIONS = new ModelProperty<>();

    private ContainerCubeModelData() {
    }

    public static ModelData create(EnumSet<Direction> connections) {
        return ModelData.builder()
                .with(CONNECTIONS, connections)
                .build();
    }
}
