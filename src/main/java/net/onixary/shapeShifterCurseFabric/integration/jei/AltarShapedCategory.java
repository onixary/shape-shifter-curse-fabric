package net.onixary.shapeShifterCurseFabric.integration.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.blocks.RegCustomBlock;
import net.onixary.shapeShifterCurseFabric.integration.AltarRecipeInfo;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapedRecipe;
import org.jetbrains.annotations.NotNull;

public class AltarShapedCategory extends AbstractRecipeCategory<AltarShapedRecipe> {
    private static final Identifier TEXTURE = ShapeShifterCurseFabric.identifier("textures/gui/altar_craft_ui.png");

    private final IDrawable background;
    private final IDrawable arrow;

    public AltarShapedCategory(IGuiHelper guiHelper) {
        super(SSC_JEI_Plugin.ALTAR_SHAPED,
                Text.translatable("gui.shape_shifter_curse.category.altar_shaped"),
                guiHelper.createDrawableItemLike(RegCustomBlock.ALTAR_BLOCK),
                174, 79);
        this.background = guiHelper.createDrawable(TEXTURE, 0, 0, 174, 79);
        this.arrow = guiHelper.createDrawable(TEXTURE, 174, 0, 43, 9);
    }

    @Override
    public boolean needsRecipeBorder() {
        return false;
    }

    @Override
    public void draw(@NotNull AltarShapedRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull DrawContext drawContext, double mouseX, double mouseY) {
        background.draw(drawContext, 0, 0);
        arrow.draw(drawContext, 84, 39);
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull AltarShapedRecipe recipe, @NotNull IFocusGroup focuses) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int x = 26 + col * 18;
                int y = 17 + row * 18;
                if (row < recipe.height && col < recipe.width) {
                    int index = col + row * recipe.width;
                    Ingredient ing = recipe.input.get(index);
                    if (!ing.isEmpty()) {
                        builder.addInputSlot(x, y).addItemStacks(AltarIngredientExamples.forSlot(ing, index));
                        continue;
                    }
                }
                builder.addInputSlot(x, y);
            }
        }

        if (recipe.catalyst != null) {
            builder.addInputSlot(97, 22).addIngredients(recipe.catalyst);
        } else {
            builder.addInputSlot(97, 22);
        }

        if (recipe.totalFuelUsage() > 0) {
            builder.addInputSlot(84, 53).addItemStack(AltarRecipeInfo.fuelStack(recipe));
        } else {
            builder.addInputSlot(84, 53);
        }

        DynamicRegistryManager drm = MinecraftClient.getInstance().world != null
                ? MinecraftClient.getInstance().world.getRegistryManager()
                : DynamicRegistryManager.EMPTY;
        builder.addOutputSlot(134, 35).addItemStack(recipe.getOutput(drm));
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull AltarShapedRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= 84 && mouseX <= 127 && mouseY >= 39 && mouseY <= 48) {
            AltarRecipeInfo.processTooltip(recipe, recipe.requireAdvancement).forEach(tooltip::add);
        }
    }
}
