package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;

/**
 * By Deepseek V4.1 Flash 1017
 * Addon-specific slot semantics. They are registered before the screen style is loaded (the menu
 * constructor references them), and the screen style uses the same ids to position the slots.
 */
public final class BlastingSimulationChamberSlots {

    public static final SlotSemantic INPUT = SlotSemantics.register(
            "ae_crystal_industries.blasting_input", false, 10);
    public static final SlotSemantic OUTPUT = SlotSemantics.register(
            "ae_crystal_industries.blasting_output", false);

    private BlastingSimulationChamberSlots() {
    }
}
