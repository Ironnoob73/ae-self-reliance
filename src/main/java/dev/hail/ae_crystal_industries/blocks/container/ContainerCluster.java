package dev.hail.ae_crystal_industries.blocks.container;

import appeng.me.cluster.IAECluster;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * By Deepseek V4.1 flash
 * Represents one formed container. Item data lives in the individual storage units, while this cluster only groups
 * them and provides the aggregate storage view used by the access blocks.
 */
public final class ContainerCluster implements IAECluster {

    private final BlockPos boundsMin;
    private final BlockPos boundsMax;
    private final List<ContainerBlockEntity> blockEntities = new ArrayList<>();
    private final List<ContainerStorageUnitBlockEntity> storageUnits = new ArrayList<>();
    private final List<ContainerInterfaceBlockEntity> interfaceUnits = new ArrayList<>();
    private final ContainerItemStorage storage = new ContainerItemStorage(this);
    private boolean destroyed;
    private long totalCapacity;

    public ContainerCluster(BlockPos boundsMin, BlockPos boundsMax) {
        this.boundsMin = boundsMin.immutable();
        this.boundsMax = boundsMax.immutable();
    }

    void addBlockEntity(ContainerBlockEntity blockEntity) {
        if (destroyed) {
            return;
        }

        blockEntities.add(blockEntity);
        if (blockEntity instanceof ContainerStorageUnitBlockEntity storageUnit) {
            storageUnits.add(storageUnit);
            totalCapacity += storageUnit.getCapacity();
        }
        if (blockEntity instanceof ContainerInterfaceBlockEntity interfaceUnit) {
            interfaceUnits.add(interfaceUnit);
        }
    }

    @Override
    public void updateStatus(boolean updateGrid) {
        if (destroyed) {
            return;
        }

        for (ContainerBlockEntity blockEntity : blockEntities) {
            blockEntity.updateStatus(this);
        }
    }

    @Override
    public void destroy() {
        if (destroyed) {
            return;
        }

        destroyed = true;
        for (ContainerBlockEntity blockEntity : blockEntities) {
            blockEntity.updateStatus(null);
        }

        blockEntities.clear();
        storageUnits.clear();
        interfaceUnits.clear();
        totalCapacity = 0;
    }

    @Override
    public BlockPos getBoundsMin() {
        return boundsMin;
    }

    @Override
    public BlockPos getBoundsMax() {
        return boundsMax;
    }

    @Override
    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public Iterator<ContainerBlockEntity> getBlockEntities() {
        return blockEntities.iterator();
    }

    public int getBlockCount() {
        return blockEntities.size();
    }

    public long getTotalCapacity() {
        return totalCapacity;
    }

    public List<ContainerStorageUnitBlockEntity> getStorageUnits() {
        return Collections.unmodifiableList(storageUnits);
    }

    public List<ContainerInterfaceBlockEntity> getInterfaceUnits() {
        return Collections.unmodifiableList(interfaceUnits);
    }

    public ContainerItemStorage getStorage() {
        return storage;
    }
}
