package dev.hail.ae_crystal_industries.blocks.container;

import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.style.ScreenStyle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * By Deepseek V4.1 flash
 * Reuses AE2's terminal renderer for the container storage view.
 */
public class ContainerAccessScreen extends MEStorageScreen<ContainerAccessMenu> {

    public ContainerAccessScreen(ContainerAccessMenu menu, Inventory playerInventory, Component title,
            ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }
}
