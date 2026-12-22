package net.onixary.shapeShifterCurseFabric.integration.rei;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.collection.DefaultedList;
import net.onixary.shapeShifterCurseFabric.custom_ui.AltarCraftUIHandler;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;

public final class AltarTransferCheck {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void maximumBatchesReserveTheCatalyst(TestContext context) {
        var player = context.createMockSurvivalPlayer();
        var menu = AltarCraftUIHandler.createMenu(1, player.getInventory());
        var ingredients = DefaultedList.ofSize(10, Ingredient.EMPTY);
        ingredients.set(0, Ingredient.ofItems(Items.COPPER_INGOT, Items.IRON_INGOT));
        ingredients.set(3, Ingredient.ofItems(Items.COPPER_INGOT));
        ingredients.set(9, Ingredient.ofItems(Items.IRON_INGOT));
        menu.getSlot(10).setStack(new ItemStack(RegCustomItem.UNTREATED_MOONDUST, 5));
        menu.getSlot(11).setStack(new ItemStack(Items.IRON_INGOT, 12));
        menu.getSlot(12).setStack(new ItemStack(Items.COPPER_INGOT, 3));
        menu.getSlot(13).setStack(new ItemStack(Items.IRON_INGOT, 4));

        var plan = AltarTransferPlan.create(menu, ingredients, true);
        context.assertTrue(!plan.clicks().isEmpty() && menu.getSlot(0).getStack().isEmpty(), "Preview must not move items");
        for (var click : plan.clicks()) {
            menu.onSlotClick(click.slot(), click.button(), SlotActionType.PICKUP, player);
        }
        for (int slot : new int[]{0, 3, 9}) {
            var stack = menu.getSlot(slot).getStack();
            context.assertTrue(ingredients.get(slot).test(stack) && stack.getCount() == (slot == 9 ? 1 : 3),
                    "Expected three crafts sharing a single catalyst, slot " + slot);
        }
        context.assertTrue(menu.getSlot(10).getStack().getCount() == 5 && menu.getSlot(11).getStack().getCount() == 12
                && menu.getCursorStack().isEmpty(), "Fuel, output and cursor must be untouched");
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void failedTransfersNeverClick(TestContext context) {
        var menu = AltarCraftUIHandler.createMenu(1, context.createMockSurvivalPlayer().getInventory());
        var ingredients = DefaultedList.ofSize(10, Ingredient.EMPTY);
        ingredients.set(0, Ingredient.ofItems(Items.STICK));
        ingredients.set(1, Ingredient.ofItems(Items.STICK));
        menu.getSlot(12).setStack(new ItemStack(Items.STICK));
        var missing = AltarTransferPlan.create(menu, ingredients, false);
        context.assertTrue(missing.clicks().isEmpty() && missing.missing().size() == 1, "One stick cannot fill two slots");

        menu.getSlot(2).setStack(new ItemStack(Items.DIAMOND));
        menu.getSlot(12).setStack(new ItemStack(Items.STICK, 3));
        for (int i = 13; i < 48; i++) {
            menu.getSlot(i).setStack(new ItemStack(Items.STONE, 64));
        }
        var full = AltarTransferPlan.create(menu, ingredients, false);
        context.assertTrue(full.inventoryFull() && full.clicks().isEmpty(), "Do not drop displaced items or partially fill the altar");
        context.complete();
    }
}
