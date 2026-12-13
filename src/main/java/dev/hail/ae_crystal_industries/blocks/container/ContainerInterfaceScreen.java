package dev.hail.ae_crystal_industries.blocks.container;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Storage-bus-style filter grid. The priority entry is placed at the top-right by the screen style.
 */
public class ContainerInterfaceScreen extends UpgradeableScreen<ContainerInterfaceMenu> {

    public ContainerInterfaceScreen(ContainerInterfaceMenu menu, Inventory playerInventory, Component title,
            ScreenStyle style) {
        super(menu, playerInventory, title, style);
        widgets.addOpenPriorityButton();
    }
}
