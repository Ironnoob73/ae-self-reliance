package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import appeng.api.inventories.InternalInventory;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.OutputSlot;
import dev.hail.ae_crystal_industries.inits.ACIMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

// By Deepseek V4.1 Flash 1017
public class BlastingSimulationChamberMenu extends UpgradeableMenu<BlastingSimulationChamberBlockEntity> {

    @GuiSync(10)
    public int gunpowder;
    @GuiSync(11)
    public int maxGunpowder = BlastingSimulationChamberBlockEntity.MAX_GUNPOWDER;
    @GuiSync(12)
    public int cooldown;
    @GuiSync(13)
    public int maxCooldown = BlastingSimulationChamberBlockEntity.BASE_COOLDOWN;
    @GuiSync(14)
    public int status = BlastingSimulationChamberBlockEntity.Status.IDLE.ordinal();

    public BlastingSimulationChamberMenu(int id, Inventory playerInventory,
            BlastingSimulationChamberBlockEntity host) {
        super(ACIMenus.BLASTING_SIMULATION_CHAMBER_MENU, id, playerInventory, host);

        if (isServerSide()) {
            this.gunpowder = host.getGunpowder();
            this.maxGunpowder = BlastingSimulationChamberBlockEntity.MAX_GUNPOWDER;
            this.cooldown = host.getCooldown();
            this.maxCooldown = host.getCooldownTicks();
            this.status = host.getStatus().ordinal();
        }
    }

    @Override
    protected void setupInventorySlots() {
        InternalInventory input = getHost().getInputInventory();
        for (int slot = 0; slot < BlastingSimulationChamberBlockEntity.INPUT_SLOTS; slot++) {
            addSlot(new InputSlot(input, slot), BlastingSimulationChamberSlots.INPUT);
        }

        InternalInventory output = getHost().getOutputInventory();
        for (int slot = 0; slot < BlastingSimulationChamberBlockEntity.OUTPUT_SLOTS; slot++) {
            addSlot(new OutputSlot(output, slot, null), BlastingSimulationChamberSlots.OUTPUT);
        }
    }

    @Override
    protected void standardDetectAndSendChanges() {
        if (isServerSide()) {
            this.gunpowder = getHost().getGunpowder();
            this.maxGunpowder = BlastingSimulationChamberBlockEntity.MAX_GUNPOWDER;
            this.cooldown = getHost().getCooldown();
            this.maxCooldown = getHost().getCooldownTicks();
            this.status = getHost().getStatus().ordinal();
        }
        super.standardDetectAndSendChanges();
    }

    public BlastingSimulationChamberBlockEntity.Status getStatus() {
        BlastingSimulationChamberBlockEntity.Status[] values = BlastingSimulationChamberBlockEntity.Status.values();
        if (this.status < 0 || this.status >= values.length) {
            return BlastingSimulationChamberBlockEntity.Status.IDLE;
        }
        return values[this.status];
    }

    /**
     * Prevents shift-clicking upgrade items (speed cards, fuzzy cards and fluid buckets) into the
     * ingredient slots. They belong into the upgrade slots.
     */
    private final class InputSlot extends AppEngSlot {
        private InputSlot(InternalInventory inventory, int slot) {
            super(inventory, slot);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return getUpgrades().getMaxInstalled(stack.getItem()) <= 0;
        }
    }
}
