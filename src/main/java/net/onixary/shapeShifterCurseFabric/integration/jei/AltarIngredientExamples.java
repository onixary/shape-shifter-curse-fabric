package net.onixary.shapeShifterCurseFabric.integration.jei;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AltarIngredientExamples {
    private AltarIngredientExamples() {}

    public static List<ItemStack> forSlot(Ingredient ingredient, int index) {
        // 各格错开轮播，直观展示同一标签的物品可以混用，不修改配方缓存。
        var matches = List.of(ingredient.getMatchingStacks());
        if (matches.size() > 1) {
            var examples = new ArrayList<>(matches);
            Collections.rotate(examples, -index);
            return examples;
        }
        if (matches.isEmpty() || !matches.get(0).isOf(Items.ENCHANTED_BOOK)) return matches;

        // 未指定等级的附魔书只在展示时补全各等级，否则 JEI 会显示 0 级。
        var stored = EnchantedBookItem.getEnchantmentNbt(matches.get(0));
        if (stored.size() != 1 || stored.getCompound(0).contains("lvl")) return matches;
        var enchantment = Registries.ENCHANTMENT.get(EnchantmentHelper.getIdFromNbt(stored.getCompound(0)));
        if (enchantment == null) return matches;
        List<ItemStack> books = new ArrayList<>();
        for (int level = enchantment.getMinLevel(); level <= enchantment.getMaxLevel(); level++) {
            ItemStack book = matches.get(0).copy();
            EnchantmentHelper.writeLevelToNbt(EnchantedBookItem.getEnchantmentNbt(book).getCompound(0), level);
            if (ingredient.test(book)) books.add(book);
        }
        return books.isEmpty() ? matches : books;
    }
}
