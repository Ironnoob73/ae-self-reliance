package dev.hail.ae_crystal_industries.blocks.container;

import appeng.core.definitions.AEItems;
import appeng.menu.implementations.UpgradeableMenu;
import dev.hail.ae_crystal_industries.inits.ACIMenus;
import net.minecraft.world.entity.player.Inventory;

/**
 * Item filter GUI of the container interface. The priority button is added by the screen at the top-right of the
 * filter grid.
 */
public class ContainerInterfaceMenu extends UpgradeableMenu<ContainerInterfaceBlockEntity> {

    public ContainerInterfaceMenu(int id, Inventory playerInventory, ContainerInterfaceBlockEntity host) {
        super(ACIMenus.CONTAINER_INTERFACE_MENU, id, playerInventory, host);
    }

    @Override
    protected void setupConfig() {
        addExpandableConfigSlots(getHost().getConfig(), 2, 9, 5);
    }

    @Override
    public boolean isSlotEnabled(int idx) {
        return getUpgrades().getInstalledUpgrades(AEItems.CAPACITY_CARD) > idx;
    }
}
