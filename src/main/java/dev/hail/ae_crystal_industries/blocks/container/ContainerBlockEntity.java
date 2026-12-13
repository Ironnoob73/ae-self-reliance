package dev.hail.ae_crystal_industries.blocks.container;

import appeng.api.orientation.BlockOrientation;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import appeng.me.cluster.IAEMultiBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.EnumSet;
import java.util.Set;

/**
 * By Deepseek V4.1 flash
 * Shared block entity of the container multiblock. It takes care of detecting the cuboid structure and propagating
 * the formed state to all blocks.
 */
public class ContainerBlockEntity extends AENetworkedBlockEntity implements IAEMultiBlock<ContainerCluster> {

    private final ContainerClusterCalculator calculator = new ContainerClusterCalculator(this);
    private ContainerCluster cluster;

    public ContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        // Only the ME access unit consumes power. All other nodes stay idle and are not exposed to the grid.
        getMainNode().setIdlePowerUsage(0.0);
    }

    @Override
    protected Item getItemFromBlockEntity() {
        return getBlockState().getBlock().asItem();
    }

    @Override
    public void onReady() {
        super.onReady();
        if (level instanceof ServerLevel serverLevel) {
            calculator.calculateMultiblock(serverLevel, worldPosition);
        }
    }

    public void updateMultiBlock(BlockPos changedPos) {
        if (level instanceof ServerLevel serverLevel) {
            calculator.updateMultiblockAfterNeighborUpdate(serverLevel, worldPosition, changedPos);
        }
    }

    /**
     * Updates the cluster reference and the formed block state. Called by the cluster for every block it contains.
     */
    public void updateStatus(ContainerCluster newCluster) {
        if (newCluster != null && cluster != null && cluster != newCluster) {
            cluster.destroy();
        }

        cluster = newCluster;
        updateSubType();
    }

    private void updateSubType() {
        if (level == null || notLoaded() || isRemoved()) {
            return;
        }

        BlockState current = level.getBlockState(worldPosition);
        if (current.getBlock() instanceof AbstractContainerBlock<?>) {
            BlockState newState = current.setValue(AbstractContainerBlock.FORMED, isFormed());
            if (current != newState) {
                // Update clients only. Sending a full block update here can cause recursive multiblock recalculation.
                level.setBlock(worldPosition, newState, Block.UPDATE_CLIENTS);
            }
        }

        requestModelDataUpdate();
        onGridConnectableSidesChanged();
    }

    public boolean isFormed() {
        return cluster != null && !cluster.isDestroyed();
    }

    public void breakCluster() {
        if (cluster != null) {
            cluster.destroy();
        }
    }

    @Override
    public void disconnect(boolean update) {
        if (cluster != null) {
            cluster.destroy();
            if (update) {
                updateSubType();
            }
        }
    }

    @Override
    public ContainerCluster getCluster() {
        return cluster;
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public ModelData getModelData() {
        return ContainerCubeModelData.create(getConnections());
    }

    private EnumSet<Direction> getConnections() {
        EnumSet<Direction> connections = EnumSet.noneOf(Direction.class);
        if (level == null) {
            return connections;
        }

        for (Direction direction : Direction.values()) {
            if (level.getBlockState(worldPosition.relative(direction)).getBlock() instanceof AbstractContainerBlock<?>) {
                connections.add(direction);
            }
        }
        return connections;
    }

    /**
     * The connected model depends on the formed state and on the neighboring blocks, so refresh its model data when
     * the block state changes as well as when neighbors change (see {@link AbstractContainerBlock#updateShape}).
     */
    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        requestModelDataUpdate();
    }

    /**
     * By default, a container block does not expose a grid node. Only {@link ContainerInterfaceBlockEntity}
     * overrides this.
     */
    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        return EnumSet.noneOf(Direction.class);
    }
}
