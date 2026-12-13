package dev.hail.ae_crystal_industries.blocks.container;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import net.minecraft.network.chat.Component;

/**
 * By Deepseek V4.1 flash
 * Aggregate view over all storage units of a formed container. Items are distributed across the individual units;
 * the total capacity is the sum of the capacities provided by every storage unit.
 */
public final class ContainerItemStorage implements MEStorage {

    private final ContainerCluster cluster;

    ContainerItemStorage(ContainerCluster cluster) {
        this.cluster = cluster;
    }

    @Override
    public boolean isPreferredStorageFor(AEKey what, IActionSource source) {
        if (!(what instanceof AEItemKey itemKey)) {
            return false;
        }

        for (ContainerStorageUnitBlockEntity unit : cluster.getStorageUnits()) {
            if (isAvailable(unit) && unit.hasItem(itemKey)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        MEStorage.checkPreconditions(what, amount, mode, source);
        if (!(what instanceof AEItemKey itemKey) || amount <= 0) {
            return 0;
        }

        long inserted = 0;
        for (ContainerStorageUnitBlockEntity unit : cluster.getStorageUnits()) {
            if (!isAvailable(unit)) {
                continue;
            }

            inserted += unit.insertItem(itemKey, amount - inserted, mode);
            if (inserted >= amount) {
                break;
            }
        }
        return inserted;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        MEStorage.checkPreconditions(what, amount, mode, source);
        if (!(what instanceof AEItemKey itemKey) || amount <= 0) {
            return 0;
        }

        long extracted = 0;
        for (ContainerStorageUnitBlockEntity unit : cluster.getStorageUnits()) {
            if (!isAvailable(unit)) {
                continue;
            }

            extracted += unit.extractItem(itemKey, amount - extracted, mode);
            if (extracted >= amount) {
                break;
            }
        }
        return extracted;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        for (ContainerStorageUnitBlockEntity unit : cluster.getStorageUnits()) {
            if (isAvailable(unit)) {
                unit.getAvailableStacks(out);
            }
        }
    }

    @Override
    public Component getDescription() {
        return Component.translatable("gui.ae_crystal_industries.container.storage");
    }

    private static boolean isAvailable(ContainerStorageUnitBlockEntity unit) {
        return !unit.isRemoved() && unit.getLevel() != null;
    }
}
