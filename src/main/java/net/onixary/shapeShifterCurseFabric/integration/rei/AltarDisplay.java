package net.onixary.shapeShifterCurseFabric.integration.rei;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.recipe.Ingredient;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.integration.AltarRecipeInfo;
import net.onixary.shapeShifterCurseFabric.integration.jei.AltarIngredientExamples;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarRecipe;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapedRecipe;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapelessRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

final class AltarDisplay extends BasicDisplay {
    private final AltarRecipe recipe;
    private final List<Ingredient> ingredients;
    final @Nullable Identifier requireAdvancement;

    AltarDisplay(AltarShapedRecipe recipe) {
        this(recipe, grid(recipe, recipe.width, recipe.catalyst), recipe.requireAdvancement);
    }

    AltarDisplay(AltarShapelessRecipe recipe) {
        this(recipe, grid(recipe, 3, recipe.catalyst), recipe.requireAdvancement);
    }

    private AltarDisplay(AltarRecipe recipe, List<Ingredient> ingredients, @Nullable Identifier advancement) {
        super(inputs(recipe, ingredients), List.of(EntryIngredients.of(recipe.getOutput(registryAccess()))),
                Optional.of(recipe.getId()));
        this.recipe = recipe;
        this.ingredients = ingredients;
        this.requireAdvancement = advancement;
    }

    // 与祭坛槽位号一致：0–8 为材料，9 为催化剂。燃料单独展示，不参与自动填充。
    private static List<Ingredient> grid(AltarRecipe recipe, int width, @Nullable Ingredient catalyst) {
        List<Ingredient> slots = new ArrayList<>(Collections.nCopies(10, Ingredient.EMPTY));
        var input = recipe.getIngredients();
        for (int i = 0; i < input.size(); i++) {
            slots.set(i / width * 3 + i % width, input.get(i));
        }
        if (catalyst != null) slots.set(9, catalyst);
        return List.copyOf(slots);
    }

    private static List<EntryIngredient> inputs(AltarRecipe recipe, List<Ingredient> ingredients) {
        List<EntryIngredient> entries = new ArrayList<>();
        for (int i = 0; i < ingredients.size(); i++) {
            var ingredient = ingredients.get(i);
            entries.add(ingredient.isEmpty() ? EntryIngredient.empty()
                    : EntryIngredients.ofItemStacks(AltarIngredientExamples.forSlot(ingredient, i)));
        }
        entries.add(recipe.totalFuelUsage() > 0 ? EntryIngredients.of(AltarRecipeInfo.fuelStack(recipe)) : EntryIngredient.empty());
        return entries;
    }

    AltarRecipe recipe() {
        return recipe;
    }

    List<Ingredient> ingredients() {
        return ingredients;
    }

    @Override
    public CategoryIdentifier<AltarDisplay> getCategoryIdentifier() {
        return recipe instanceof AltarShapedRecipe ? SSC_REI_Plugin.ALTAR_SHAPED : SSC_REI_Plugin.ALTAR_SHAPELESS;
    }
}
