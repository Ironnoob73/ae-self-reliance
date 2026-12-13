package dev.hail.ae_crystal_industries.blocks.container;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

/**
 * Exposes the container storage through a regular {@link IItemHandler}, so hoppers and item pipes can insert and
 * extract items. All operations go through the interface's filtered storage handler, so the configured filter is
 * applied to automation as well.
 * <p>
 * The handler is a dynamic view: each stored item type occupies one slot. Slot assignments are kept stable while the
 * type remains in storage, which makes repeated extraction by pipes reliable.
 */
public class ContainerInterfaceItemHandler implements IItemHandler {

    /**
     * One slot per stored item type. The cap is intentionally generous so that normal containers do not run out of
     * pipe-accessible slots.
     */
    private static final int SLOT_COUNT = 256;

    private final ContainerInterfaceBlockEntity host;
    private final List<AEItemKey> slotKeys = new ArrayList<>(Collections.nCopies(SLOT_COUNT, null));
    private final long[] slotAmounts = new long[SLOT_COUNT];
    private final Object2IntOpenHashMap<AEItemKey> keyToSlot = new Object2IntOpenHashMap<>();

    private boolean dirty = true;
    private long lastRefreshTick = Long.MIN_VALUE;
    private int lastFilterVersion = -1;

    public ContainerInterfaceItemHandler(ContainerInterfaceBlockEntity host) {
        this.host = host;
        this.keyToSlot.defaultReturnValue(-1);
    }

    public void invalidate() {
        this.dirty = true;
    }

    @Override
    public int getSlots() {
        return SLOT_COUNT;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (!this.host.isFormed()) {
            return ItemStack.EMPTY;
        }

        this.refresh();

        if (slot < 0 || slot >= SLOT_COUNT) {
            return ItemStack.EMPTY;
        }

        AEItemKey key = this.slotKeys.get(slot);
        if (key == null || this.slotAmounts[slot] <= 0) {
            return ItemStack.EMPTY;
        }

        return key.toStack((int) Math.min(this.slotAmounts[slot], key.getMaxStackSize()));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !this.host.isFormed() || slot < 0 || slot >= SLOT_COUNT) {
            return stack;
        }

        AEItemKey key = AEItemKey.of(stack);
        if (key == null) {
            return stack;
        }

        this.refresh();

        AEItemKey slotKey = this.slotKeys.get(slot);
        if (slotKey != null && !slotKey.equals(key)) {
            return stack;
        }

        Actionable mode = simulate ? Actionable.SIMULATE : Actionable.MODULATE;
        long inserted = this.host.getFilteredStorage().insert(key, stack.getCount(), mode,
                this.host.getActionSource());

        ItemStack remainder = stack.copy();
        if (inserted > 0) {
            remainder.shrink((int) inserted);
            if (!simulate) {
                this.dirty = true;
            }
        }
        return remainder;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0 || !this.host.isFormed() || slot < 0 || slot >= SLOT_COUNT) {
            return ItemStack.EMPTY;
        }

        this.refresh();

        AEItemKey key = this.slotKeys.get(slot);
        if (key == null) {
            return ItemStack.EMPTY;
        }

        // Never extract more than can be returned in one ItemStack, otherwise the remainder would be deleted.
        int toExtract = Math.min(amount, key.getMaxStackSize());
        Actionable mode = simulate ? Actionable.SIMULATE : Actionable.MODULATE;
        long extracted = this.host.getFilteredStorage().extract(key, toExtract, mode,
                this.host.getActionSource());

        if (extracted <= 0) {
            return ItemStack.EMPTY;
        }

        this.dirty = true;
        return key.toStack((int) extracted);
    }

    @Override
    public int getSlotLimit(int slot) {
        this.refresh();

        if (slot >= 0 && slot < SLOT_COUNT) {
            AEItemKey key = this.slotKeys.get(slot);
            if (key != null) {
                return key.getMaxStackSize();
            }
        }
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (stack.isEmpty() || !this.host.isFormed() || slot < 0 || slot >= SLOT_COUNT) {
            return false;
        }

        AEItemKey key = AEItemKey.of(stack);
        if (key == null) {
            return false;
        }

        this.refresh();

        AEItemKey slotKey = this.slotKeys.get(slot);
        if (slotKey != null && !slotKey.equals(key)) {
            return false;
        }

        return this.host.getFilteredStorage().insert(key, 1, Actionable.SIMULATE,
                this.host.getActionSource()) > 0;
    }

    private void refresh() {
        long now = this.host.getLevel() != null ? this.host.getLevel().getGameTime() : -1;
        int filterVersion = this.host.getFilterVersion();

        if (!this.dirty && now == this.lastRefreshTick && filterVersion == this.lastFilterVersion) {
            return;
        }

        this.lastRefreshTick = now;
        this.lastFilterVersion = filterVersion;
        this.dirty = false;

        KeyCounter available = this.host.getFilteredStorage().getAvailableStacks();

        // Remove assignments for keys that are no longer present and update the remaining amounts.
        for (var it = this.keyToSlot.object2IntEntrySet().iterator(); it.hasNext();) {
            var entry = it.next();
            long amount = available.get(entry.getKey());
            int slot = entry.getIntValue();
            if (amount <= 0) {
                this.slotKeys.set(slot, null);
                this.slotAmounts[slot] = 0;
                it.remove();
            } else {
                this.slotAmounts[slot] = amount;
            }
        }

        // Assign free slots to newly stored keys.
        for (var entry : available) {
            if (!(entry.getKey() instanceof AEItemKey key) || entry.getLongValue() <= 0) {
                continue;
            }

            if (this.keyToSlot.containsKey(key)) {
                continue;
            }

            int freeSlot = this.slotKeys.indexOf(null);
            if (freeSlot < 0) {
                break;
            }

            this.slotKeys.set(freeSlot, key);
            this.slotAmounts[freeSlot] = entry.getLongValue();
            this.keyToSlot.put(key, freeSlot);
        }
    }
}
