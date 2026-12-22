package net.onixary.shapeShifterCurseFabric.integration.rei;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.onixary.shapeShifterCurseFabric.custom_ui.AltarCraftUIHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 在副本上完整模拟左、右键操作。缺料或物品放不回背包时不返回任何点击。 */
record AltarTransferPlan(List<Click> clicks, List<Integer> missing, boolean inventoryFull) {
    private static final int CATALYST = 9;
    private static final int PLAYER_START = 12; // 10 = fuel, 11 = output

    static AltarTransferPlan create(AltarCraftUIHandler menu, List<Ingredient> inputs, boolean stacked) {
        Planner planner = new Planner(menu, inputs);
        if (!planner.match(1)) return new AltarTransferPlan(List.of(), List.copyOf(planner.missing), false);
        if (stacked) planner.maximize();
        if (!planner.prepare()) return new AltarTransferPlan(List.of(), List.of(), true);
        return new AltarTransferPlan(List.copyOf(planner.clicks), List.of(), false);
    }

    record Click(int slot, int button) {}

    private static final class Planner {
        private final List<Ingredient> inputs;
        private final ItemStack[] slots = new ItemStack[PLAYER_START + PlayerInventory.MAIN_SIZE];
        private final List<ItemStack> stock = new ArrayList<>();
        private final int[] preferred = new int[CATALYST + 1];
        private final ItemStack[] chosen = new ItemStack[CATALYST + 1];
        private final List<Integer> missing = new ArrayList<>();
        private final List<Click> clicks = new ArrayList<>();
        private int batches;

        Planner(AltarCraftUIHandler menu, List<Ingredient> inputs) {
            this.inputs = inputs;
            for (int i = 0; i < slots.length; i++) {
                if (i > CATALYST && i < PLAYER_START) continue;
                ItemStack stack = slots[i] = menu.getSlot(i).getStack().copy();
                if (stack.isEmpty()) continue;
                // One target slot must hold a single stackable variant, even for a tag ingredient.
                int variant = 0;
                while (variant < stock.size() && !ItemStack.canCombine(stock.get(variant), stack)) variant++;
                if (variant == stock.size()) stock.add(stack.copy());
                else stock.get(variant).increment(stack.getCount());
                if (i <= CATALYST) preferred[i] = variant;
            }
        }

        void maximize() {
            int low = 1, high = 64;
            while (low < high) {
                int mid = (low + high + 1) / 2;
                if (match(mid)) low = mid;
                else high = mid - 1;
            }
            if (batches != low) match(low);
        }

        boolean match(int batches) {
            this.batches = batches;
            missing.clear();
            Arrays.fill(chosen, null);
            // Assign the reusable catalyst last: it needs one item, not one per craft.
            for (int i = 0; i <= CATALYST; i++) {
                if (!inputs.get(i).isEmpty() && !assign(i, new boolean[stock.size()])) missing.add(i);
            }
            return missing.isEmpty();
        }

        private int required(int slot) {
            return slot == CATALYST ? 1 : batches;
        }

        // If a stricter ingredient needs a variant already reserved by a tag, reassign the tag.
        private boolean assign(int slot, boolean[] seen) {
            int need = required(slot);
            for (int offset = 0; offset < stock.size(); offset++) {
                // Keep the player's existing choice of tag member or NBT when possible.
                int j = (preferred[slot] + offset) % stock.size();
                ItemStack stack = stock.get(j);
                // A variant visited while moving a whole batch can still have one spare catalyst.
                if (seen[j] && slot != CATALYST) continue;
                if (stack.getMaxCount() < need || stack.getCount() < need || !inputs.get(slot).test(stack)) continue;
                seen[j] = true;
                int remaining = stack.getCount();
                for (int i = 0; i < CATALYST; i++) {
                    if (chosen[i] == stack) remaining -= batches;
                }
                if (remaining < need) {
                    boolean freed = false;
                    for (int i = 0; i < CATALYST && !freed; i++) {
                        if (chosen[i] == stack) freed = assign(i, seen);
                    }
                    if (!freed) continue;
                }
                chosen[slot] = stack;
                return true;
            }
            return false;
        }

        boolean prepare() {
            // Reuse items already on the altar and free inventory space before returning leftovers.
            fill();
            for (int i = 0; i <= CATALYST; i++) {
                ItemStack stack = slots[i];
                if (stack.isEmpty() || matches(i)) continue;
                for (int j = PLAYER_START; j < slots.length && !stack.isEmpty(); j++) {
                    if (ItemStack.canCombine(stack, slots[j])) {
                        move(i, j, Math.min(stack.getCount(), stack.getMaxCount() - slots[j].getCount()));
                    }
                }
                for (int j = PLAYER_START; j < slots.length && !stack.isEmpty(); j++) {
                    if (slots[j].isEmpty()) move(i, j, stack.getCount());
                }
                if (!stack.isEmpty()) return false;
            }
            fill();
            return true;
        }

        private boolean matches(int slot) {
            return chosen[slot] != null && ItemStack.canCombine(slots[slot], chosen[slot]);
        }

        private void fill() {
            for (int i = 0; i <= CATALYST; i++) {
                if (chosen[i] == null || (!slots[i].isEmpty() && !matches(i))) continue;
                for (int j = 0; j < slots.length && slots[i].getCount() < required(i); j++) {
                    if (j == i || slots[j] == null || !ItemStack.canCombine(slots[j], chosen[i])) continue;
                    int reserve = j <= CATALYST && matches(j) ? required(j) : 0;
                    move(j, i, Math.min(slots[j].getCount() - reserve, required(i) - slots[i].getCount()));
                }
            }
        }

        private void move(int from, int to, int count) {
            if (count <= 0) return;
            ItemStack stack = slots[from];
            int available = stack.getCount();
            int space = stack.getMaxCount() - slots[to].getCount();
            if (count == available || count == space) {
                clicks.add(new Click(from, 0));
                clicks.add(new Click(to, 0));
                if (count < available) clicks.add(new Click(from, 0));
            } else {
                // Right-click takes half. Distribute the smaller of the requested amount and the excess.
                int half = (available + 1) / 2;
                int picked = count <= half ? half : available;
                clicks.add(new Click(from, count <= half ? 1 : 0));
                int excess = picked - count;
                for (int i = 0; i < Math.min(count, excess); i++) {
                    clicks.add(new Click(count < excess ? to : from, 1));
                }
                clicks.add(new Click(count < excess ? from : to, 0));
            }
            if (slots[to].isEmpty()) slots[to] = stack.copyWithCount(count);
            else slots[to].increment(count);
            stack.decrement(count);
        }
    }
}
