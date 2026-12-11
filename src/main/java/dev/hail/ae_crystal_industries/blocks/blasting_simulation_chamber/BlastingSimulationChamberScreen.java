package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import appeng.client.gui.Icon;
import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.SlotSemantics;
import dev.hail.ae_crystal_industries.gui.IFormattedTextScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

// By Deepseek V4.1 Flash 1017
public class BlastingSimulationChamberScreen extends UpgradeableScreen<BlastingSimulationChamberMenu>
        implements IFormattedTextScreen {

    public BlastingSimulationChamberScreen(BlastingSimulationChamberMenu menu, Inventory playerInventory,
            Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Override
    public void drawBG(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY,
            float partialTicks) {
        super.drawBG(guiGraphics, offsetX, offsetY, mouseX, mouseY, partialTicks);

        // The generated AE2 background does not contain slot bevels. Draw them for every slot that
        // is not part of the upgrade panel (that panel draws its own background).
        for (Slot slot : this.menu.slots) {
            var semantic = this.menu.getSlotSemantic(slot);
            if (semantic == SlotSemantics.UPGRADE || semantic == SlotSemantics.TOOLBOX) {
                continue;
            }
            Icon.SLOT_BACKGROUND.getBlitter()
                    .dest(offsetX + slot.x - 1, offsetY + slot.y - 1)
                    .blit(guiGraphics);
        }
    }

    @Override
    public void drawFG(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(guiGraphics, offsetX, offsetY, mouseX, mouseY);

        guiGraphics.drawString(font,
                Component.translatable("gui.ae_crystal_industries.blasting_simulation_chamber.gunpowder",
                        IFormattedTextScreen.format(menu.gunpowder),
                        IFormattedTextScreen.format(menu.maxGunpowder)),
                8, 92, plainTextColor, false);

        BlastingSimulationChamberBlockEntity.Status status = menu.getStatus();
        guiGraphics.drawString(font, getStatusText(status), 8, 104,
                isError(status) ? errorTextColor : plainTextColor, false);

        // Cooldown bar. It shows how many ticks are left before the next operation can start.
        int barX = 8;
        int barY = 116;
        int barWidth = 160;
        int barHeight = 4;
        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF1E1E1E);
        if (menu.maxCooldown > 0 && menu.cooldown > 0) {
            int filled = (int) Math.round((double) menu.cooldown / menu.maxCooldown * (barWidth - 2));
            filled = Math.clamp(filled, 0, barWidth - 2);
            if (filled > 0) {
                guiGraphics.fill(barX + 1, barY + 1, barX + 1 + filled, barY + barHeight - 1, 0xFF3A8ED8);
            }
        }

        // The input grid is on the left and the output grid on the right.
        guiGraphics.drawString(font, "->", 82, 52, plainTextColor, false);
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
