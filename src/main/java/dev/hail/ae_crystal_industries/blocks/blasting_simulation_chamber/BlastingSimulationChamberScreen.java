package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.interfaces.IProgressProvider;
import appeng.recipes.AERecipeTypes;
import dev.hail.ae_crystal_industries.gui.IFormattedTextScreen;
import dev.hail.ae_crystal_industries.integration.ACIShwoRecipes;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// By Deepseek V4.1 Flash 1017
public class BlastingSimulationChamberScreen extends UpgradeableScreen<BlastingSimulationChamberMenu>
        implements IFormattedTextScreen {
    private final AdvancedProgressBar cooldown;
    private final Blitter error = style.getImage("error");

    public BlastingSimulationChamberScreen(BlastingSimulationChamberMenu menu, Inventory playerInventory,
            Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        cooldown = new AdvancedProgressBar(new IProgressProvider() {
            public int getCurrentProgress() {
                return BlastingSimulationChamberScreen.this.getMenu().cooldown;
            }

            public int getMaxProgress() {
                return BlastingSimulationChamberScreen.this.getMenu().maxCooldown;
            }
        }, style.getImage("cooldown"), AdvancedProgressBar.FillMode.BOTTOM_TO_TOP, Component.translatable("gui.ae_crystal_industries.blasting_simulation_chamber.cooldown"));
        // Clicking the cooldown opens the world-interaction recipe page of the installed recipe viewer.
        this.cooldown.onClick(() -> ACIShwoRecipes.show(AERecipeTypes.TRANSFORM));
        this.widgets.add("cooldown", cooldown);

        AdvancedProgressBar gunpowderCache = new AdvancedProgressBar(new IProgressProvider() {
            public int getCurrentProgress() {
                return (BlastingSimulationChamberScreen.this.getMenu()).gunpowder;
            }

            public int getMaxProgress() {
                return (BlastingSimulationChamberScreen.this.getMenu()).maxGunpowder;
            }
        }, style.getImage("gunpowderCache"), AdvancedProgressBar.FillMode.BOTTOM_TO_TOP, Component.translatable("gui.ae_crystal_industries.blasting_simulation_chamber.gunpowder"));
        this.widgets.add("gunpowderCache", gunpowderCache);
    }


    @Override
    public void drawFG(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {

        super.drawFG(guiGraphics, offsetX, offsetY, mouseX, mouseY);
        BlastingSimulationChamberBlockEntity.Status status = menu.getStatus();
        cooldown.setTooltip(Tooltip.create(getStatusText(status)));
        error.copy().src(208, 0, 18, 19 * (isError(status) ? 1 : 0)).dest(79, 29).blit(guiGraphics);
    }

    private static boolean isError(BlastingSimulationChamberBlockEntity.Status status) {
        return status == BlastingSimulationChamberBlockEntity.Status.OUTPUT_BLOCKED
                || status == BlastingSimulationChamberBlockEntity.Status.NO_GUNPOWDER
                || status == BlastingSimulationChamberBlockEntity.Status.NO_POWER;
    }

    private static Component getStatusText(BlastingSimulationChamberBlockEntity.Status status) {
        String key = switch (status) {
            case IDLE -> "gui.ae_crystal_industries.blasting_simulation_chamber.status.idle";
            case PROCESSED -> "gui.ae_crystal_industries.blasting_simulation_chamber.status.processed";
            case OUTPUT_BLOCKED -> "gui.ae_crystal_industries.blasting_simulation_chamber.status.output_blocked";
            case NO_GUNPOWDER -> "gui.ae_crystal_industries.blasting_simulation_chamber.status.no_gunpowder";
            case NO_POWER -> "gui.ae_crystal_industries.blasting_simulation_chamber.status.no_power";
        };
        return Component.translatable(key);
    }
}
