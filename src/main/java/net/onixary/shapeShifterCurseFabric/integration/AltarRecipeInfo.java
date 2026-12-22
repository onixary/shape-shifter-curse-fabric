package net.onixary.shapeShifterCurseFabric.integration;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.blocks.block_entity.AltarBlockEntity;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** JEI 与 REI 共用的祭坛配方说明，不依赖任一查看器。 */
public final class AltarRecipeInfo {
    private AltarRecipeInfo() {}

    public static List<ItemStack> catalystCores() {
        return List.of(
                new ItemStack(RegCustomItem.JUNGLE_CATALYST_CORE),
                new ItemStack(RegCustomItem.WEB_CATALYST_CORE),
                new ItemStack(RegCustomItem.FROST_CATALYST_CORE),
                new ItemStack(RegCustomItem.FOXFIRE_CATALYST_CORE),
                new ItemStack(RegCustomItem.SURGE_CATALYST_CORE),
                new ItemStack(RegCustomItem.DUNE_CATALYST_CORE),
                new ItemStack(RegCustomItem.NIGHT_CATALYST_CORE),
                new ItemStack(RegCustomItem.MORPHSCALE_CATALYST_CORE)
        );
    }

    private static double moondust(AltarRecipe recipe) {
        return (double) recipe.totalFuelUsage() / AltarBlockEntity.getFuelTime(new ItemStack(RegCustomItem.UNTREATED_MOONDUST));
    }

    public static ItemStack fuelStack(AltarRecipe recipe) {
        return new ItemStack(RegCustomItem.UNTREATED_MOONDUST, (int) Math.ceil(moondust(recipe)));
    }

    public static List<Text> processTooltip(AltarRecipe recipe, @Nullable Identifier advancement) {
        List<Text> lines = new ArrayList<>();
        lines.add(Text.translatable("gui.shape_shifter_curse.jei.altar.recipe_id", recipe.getId().toString()));
        lines.add(Text.translatable("gui.shape_shifter_curse.jei.altar.time", recipe.recipeTime() / 20.0));
        lines.add(Text.translatable("gui.shape_shifter_curse.jei.altar.moondust", moondust(recipe)));
        if (advancement != null) {
            lines.add(Text.translatable("gui.shape_shifter_curse.jei.altar.requires_advancement", advancementName(advancement)));
        }
        return lines;
    }

    private static Text advancementName(Identifier id) {
        var network = MinecraftClient.getInstance().getNetworkHandler();
        if (network != null) {
            var advancement = network.getAdvancementHandler().getManager().get(id);
            if (advancement != null && advancement.getDisplay() != null) {
                return advancement.getDisplay().getTitle();
            }
        }
        return Text.literal(id.toString());
    }
}
