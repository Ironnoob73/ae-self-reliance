package dev.hail.ae_crystal_industries.blocks.container;

import appeng.me.cluster.MBCalculator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * By Deepseek V4.1 flash
 * Detects container multiblocks. The rules mirror AE2's crafting CPU calculator:
 * <ul>
 *     <li>all blocks inside the cuboid must be container blocks,</li>
 *     <li>each dimension may span at most 17 blocks (difference between min and max of at most 16),</li>
 *     <li>at least one storage unit must be present.</li>
 * </ul>
 */
public class ContainerClusterCalculator extends MBCalculator<ContainerBlockEntity, ContainerCluster> {

    public ContainerClusterCalculator(ContainerBlockEntity target) {
        super(target);
    }

    @Override
    public boolean checkMultiblockScale(BlockPos min, BlockPos max) {
        return max.getX() - min.getX() <= 16
                && max.getY() - min.getY() <= 16
                && max.getZ() - min.getZ() <= 16;
    }

    @Override
    public ContainerCluster createCluster(ServerLevel level, BlockPos min, BlockPos max) {
        return new ContainerCluster(min, max);
    }

    @Override
    public boolean verifyInternalStructure(ServerLevel level, BlockPos min, BlockPos max) {
        boolean hasStorage = false;

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (!(level.getBlockEntity(pos) instanceof ContainerBlockEntity blockEntity)) {
                return false;
            }

            hasStorage |= blockEntity instanceof ContainerStorageUnitBlockEntity;
        }

        return hasStorage;
    }

    @Override
    public void updateBlockEntities(ContainerCluster cluster, ServerLevel level, BlockPos min, BlockPos max) {
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockEntity(pos) instanceof ContainerBlockEntity blockEntity) {
                cluster.addBlockEntity(blockEntity);
            }
        }
    }

    @Override
    public boolean isValidBlockEntity(BlockEntity blockEntity) {
        return blockEntity instanceof ContainerBlockEntity;
    }
}
