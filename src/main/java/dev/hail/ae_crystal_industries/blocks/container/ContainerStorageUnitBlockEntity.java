package dev.hail.ae_crystal_industries.blocks.container;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;

import java.util.List;

/**
 * By Deepseek V4.1 flash
 * A storage unit of the container. It stores items directly in this block entity, up to its capacity, without any
 * type restrictions. Items are only dropped when this specific block is broken.
 */
public class ContainerStorageUnitBlockEntity extends ContainerBlockEntity {

    private static final String NBT_ITEMS = "items";

    private final long capacity;
    private final Object2LongOpenHashMap<AEItemKey> items = new Object2LongOpenHashMap<>();
    private long totalAmount;

    public ContainerStorageUnitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.capacity = blockState.getBlock() instanceof ContainerStorageUnitBlock storageUnit
                ? storageUnit.getCapacity()
                : 0;
        this.items.defaultReturnValue(0);
    }

    public long getCapacity() {
        return capacity;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public boolean hasItem(AEItemKey key) {
        return items.getLong(key) > 0;
    }

    public long insertItem(AEItemKey key, long amount, Actionable mode) {
        if (amount <= 0 || capacity <= 0) {
            return 0;
        }

        long free = capacity - totalAmount;
        long toInsert = Math.min(amount, free);
        if (toInsert <= 0) {
            return 0;
        }

        if (mode == Actionable.MODULATE) {
            items.addTo(key, toInsert);
            totalAmount += toInsert;
            saveChanges();
        }
        return toInsert;
    }

    public long extractItem(AEItemKey key, long amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }

        long toExtract = Math.min(amount, items.getLong(key));
        if (toExtract <= 0) {
            return 0;
        }

        if (mode == Actionable.MODULATE) {
            long remaining = items.getLong(key) - toExtract;
            if (remaining > 0) {
                items.put(key, remaining);
            } else {
                items.removeLong(key);
            }
            totalAmount -= toExtract;
            saveChanges();
        }
        return toExtract;
    }

    public void getAvailableStacks(KeyCounter out) {
        for (var entry : items.object2LongEntrySet()) {
            if (entry.getLongValue() > 0) {
                out.add(entry.getKey(), entry.getLongValue());
            }
        }
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (var entry : items.object2LongEntrySet()) {
            entry.getKey().addDrops(entry.getLongValue(), drops, level, pos);
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        items.clear();
        totalAmount = 0;
    }

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);

        ListTag itemList = new ListTag();
        for (var entry : items.object2LongEntrySet()) {
            itemList.add(GenericStack.writeTag(registries,
                    new GenericStack(entry.getKey(), entry.getLongValue())));
        }
        data.put(NBT_ITEMS, itemList);
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);

        items.clear();
        totalAmount = 0;

        ListTag itemList = data.getList(NBT_ITEMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < itemList.size(); i++) {
            GenericStack stack = GenericStack.readTag(registries, itemList.getCompound(i));
            if (stack == null || !(stack.what() instanceof AEItemKey key) || stack.amount() <= 0) {
                continue;
            }

            long toLoad = Math.min(stack.amount(), capacity - totalAmount);
            if (toLoad > 0) {
                items.addTo(key, toLoad);
                totalAmount += toLoad;
            }
        }
    }
}
