package net.onixary.shapeShifterCurseFabric.integration.rei;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandlerRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.text.Text;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.blocks.RegCustomBlock;
import net.onixary.shapeShifterCurseFabric.custom_ui.AltarCraftUI;
import net.onixary.shapeShifterCurseFabric.integration.AltarRecipeInfo;
import net.onixary.shapeShifterCurseFabric.recipes.RecipeUtils;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapedRecipe;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapelessRecipe;

public final class SSC_REI_Plugin implements REIClientPlugin {
    static final CategoryIdentifier<AltarDisplay> ALTAR_SHAPED =
            CategoryIdentifier.of(ShapeShifterCurseFabric.MOD_ID, "altar_shaped");
    static final CategoryIdentifier<AltarDisplay> ALTAR_SHAPELESS =
            CategoryIdentifier.of(ShapeShifterCurseFabric.MOD_ID, "altar_shapeless");

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new AltarCategory(ALTAR_SHAPED));
        registry.add(new AltarCategory(ALTAR_SHAPELESS));
        registry.addWorkstations(ALTAR_SHAPED, EntryStacks.of(RegCustomBlock.ALTAR_BLOCK));
        registry.addWorkstations(ALTAR_SHAPELESS, EntryStacks.of(RegCustomBlock.ALTAR_BLOCK));
        WebComposterCategory.registerCategories(registry);
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        registry.registerRecipeFiller(AltarShapedRecipe.class, RecipeUtils.ALTAR_RECIPE, AltarDisplay::new);
        registry.registerRecipeFiller(AltarShapelessRecipe.class, RecipeUtils.ALTAR_RECIPE, AltarDisplay::new);
        for (var core : AltarRecipeInfo.catalystCores()) {
            registry.add(DefaultInformationDisplay.createFromEntry(EntryStacks.of(core), core.getName())
                    .line(Text.translatable("jei.shape-shifter-curse.catalyst_core.info")));
        }
        WebComposterCategory.registerDisplays(registry);
    }

    @Override
    public void registerScreens(ScreenRegistry registry) {
        registry.registerContainerClickArea(AltarCategory.processBar(0, 0), AltarCraftUI.class, ALTAR_SHAPED, ALTAR_SHAPELESS);
    }

    @Override
    public void registerTransferHandlers(TransferHandlerRegistry registry) {
        registry.register(new AltarTransferHandler());
    }
}
