package dev.hail.ae_crystal_industries.blocks.container;

import appeng.menu.me.common.MEStorageMenu;
import dev.hail.ae_crystal_industries.inits.ACIMenus;
import net.minecraft.world.entity.player.Inventory;

/**
 * By Deepseek V4.1 flash
 * Uses AE2's regular storage terminal UI to show the container's contents.
 */
public class ContainerAccessMenu extends MEStorageMenu {

    public ContainerAccessMenu(int id, Inventory playerInventory, ContainerAccessUnitBlockEntity host) {
        super(ACIMenus.CONTAINER_ACCESS_MENU, id, playerInventory, host);
    }

    @Override
    protected boolean hideViewCells() {
        return true;
    }

    @Override
    public boolean canConfigureTypeFilter() {
        return false;
    }

    @Override
    protected boolean showsCraftables() {
        return false;
    }
}
