package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import java.util.Arrays;
import java.util.List;

import appeng.api.inventories.InternalInventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * By Deepseek V4.1 Flash 1017
 * Splits the required ingredients of a transform recipe across the chamber's input slots.
 * <p>
 * A simple greedy assignment is not sufficient: two ingredients can both accept the same tagged
 * stack, and a single stack can contain enough items for several ingredients. This allocator
 * solves the small bipartite matching problem with max-flow, so overlapping tags and repeated
 * ingredients are handled correctly.
 */
final class BlastingIngredientAllocator {

    record Allocation(int[] consumedPerSlot, int[] sourceSlotPerIngredient) {
    }

    static Allocation allocate(List<Ingredient> ingredients, InternalInventory input, int slotCount) {
        int ingredientCount = ingredients.size();
        if (ingredientCount == 0 || ingredientCount > slotCount) {
            return null;
        }

        int source = 0;
        int slotBase = 1;
        int ingredientBase = slotBase + slotCount;
        int sink = ingredientBase + ingredientCount;
        int nodeCount = sink + 1;

        int[][] capacity = new int[nodeCount][nodeCount];
        // Each ingredient needs exactly one item, so an edge can carry at most one unit.
        boolean[][] canSupply = new boolean[slotCount][ingredientCount];

        for (int slot = 0; slot < slotCount; slot++) {
            ItemStack stack = input.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }

            capacity[source][slotBase + slot] = stack.getCount();
            for (int ingredient = 0; ingredient < ingredientCount; ingredient++) {
                if (ingredients.get(ingredient).test(stack)) {
                    capacity[slotBase + slot][ingredientBase + ingredient] = 1;
                    canSupply[slot][ingredient] = true;
                }
            }
        }

        for (int ingredient = 0; ingredient < ingredientCount; ingredient++) {
            capacity[ingredientBase + ingredient][sink] = 1;
        }

        if (!maxFlow(capacity, source, sink, ingredientCount)) {
            return null;
        }

        int[] consumedPerSlot = new int[slotCount];
        int[] sourceSlotPerIngredient = new int[ingredientCount];
        Arrays.fill(sourceSlotPerIngredient, -1);

        for (int ingredient = 0; ingredient < ingredientCount; ingredient++) {
            for (int slot = 0; slot < slotCount; slot++) {
                // The edge was usable and its residual capacity is now used up: this slot was
                // selected by the matching.
                if (canSupply[slot][ingredient]
                        && capacity[slotBase + slot][ingredientBase + ingredient] == 0) {
                    sourceSlotPerIngredient[ingredient] = slot;
                    consumedPerSlot[slot]++;
                    break;
                }
            }

            if (sourceSlotPerIngredient[ingredient] < 0) {
                // Should be unreachable after a successful max-flow, but never consume inputs
                // based on an incomplete allocation.
                return null;
            }
        }

        return new Allocation(consumedPerSlot, sourceSlotPerIngredient);
    }

    private static boolean maxFlow(int[][] capacity, int source, int sink, int requiredFlow) {
        int flow = 0;
        int nodeCount = capacity.length;
        int[] parent = new int[nodeCount];
        int[] queue = new int[nodeCount];

        while (flow < requiredFlow) {
            Arrays.fill(parent, -1);
            parent[source] = source;
            int head = 0;
            int tail = 0;
            queue[tail++] = source;

            while (head < tail && parent[sink] < 0) {
                int current = queue[head++];
                for (int next = 0; next < nodeCount; next++) {
                    if (parent[next] < 0 && capacity[current][next] > 0) {
                        parent[next] = current;
                        queue[tail++] = next;
                    }
                }
            }

            if (parent[sink] < 0) {
                return false;
            }

            int amount = requiredFlow - flow;
            for (int node = sink; node != source; node = parent[node]) {
                amount = Math.min(amount, capacity[parent[node]][node]);
            }
            for (int node = sink; node != source; node = parent[node]) {
                capacity[parent[node]][node] -= amount;
                capacity[node][parent[node]] += amount;
            }
            flow += amount;
        }

        return true;
    }

    private BlastingIngredientAllocator() {
    }
}
