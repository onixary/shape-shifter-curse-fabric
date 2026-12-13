package net.onixary.shapeShifterCurseFabric.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.blocks.RegCustomBlock;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;
import net.onixary.shapeShifterCurseFabric.recipes.RecipeUtils;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarRecipe;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapedRecipe;
import net.onixary.shapeShifterCurseFabric.recipes.altar.AltarShapelessRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SSC_JEI_Plugin implements IModPlugin {
    public static final RecipeType<WebComposterRecipe> WEB_COMPOSTING = RecipeType.create(ShapeShifterCurseFabric.MOD_ID, "web_compostable", WebComposterRecipe.class);
    public static final RecipeType<AltarShapedRecipe> ALTAR_SHAPED = RecipeType.create(ShapeShifterCurseFabric.MOD_ID, "altar_shaped", AltarShapedRecipe.class);
    public static final RecipeType<AltarShapelessRecipe> ALTAR_SHAPELESS = RecipeType.create(ShapeShifterCurseFabric.MOD_ID, "altar_shapeless", AltarShapelessRecipe.class);

    private static IJeiRuntime jeiRuntime;

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        SSC_JEI_Plugin.jeiRuntime = jeiRuntime;
    }

    public static IJeiRuntime getJeiRuntime() {
        return jeiRuntime;
    }

    @Override
    public @NotNull Identifier getPluginUid() {
        return ShapeShifterCurseFabric.identifier("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new WebComposterCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AltarShapedCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AltarShapelessCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(
                new ItemStack(RegCustomItem.JUNGLE_CATALYST_CORE),
                new ItemStack(RegCustomItem.WEB_CATALYST_CORE),
                new ItemStack(RegCustomItem.FROST_CATALYST_CORE),
                new ItemStack(RegCustomItem.FOXFIRE_CATALYST_CORE),
                new ItemStack(RegCustomItem.SURGE_CATALYST_CORE),
                new ItemStack(RegCustomItem.DUNE_CATALYST_CORE),
                new ItemStack(RegCustomItem.NIGHT_CATALYST_CORE),
                new ItemStack(RegCustomItem.MORPHSCALE_CATALYST_CORE)
        ), Text.translatable("jei.shape-shifter-curse.catalyst_core.info"));

        IIngredientManager ingredientManager = registration.getIngredientManager();
        registration.addRecipes(WEB_COMPOSTING, WebComposterRecipe.getRecipes(ingredientManager));

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.getNetworkHandler() == null) {
            return;
        }
        RecipeManager rm = client.getNetworkHandler().getRecipeManager();
        List<AltarRecipe> all = rm.listAllOfType(RecipeUtils.ALTAR_RECIPE);

        List<AltarShapedRecipe> shaped = all.stream()
                .filter(r -> r instanceof AltarShapedRecipe)
                .map(r -> (AltarShapedRecipe) r)
                .toList();
        List<AltarShapelessRecipe> shapeless = all.stream()
                .filter(r -> r instanceof AltarShapelessRecipe)
                .map(r -> (AltarShapelessRecipe) r)
                .toList();

        registration.addRecipes(ALTAR_SHAPED, shaped);
        registration.addRecipes(ALTAR_SHAPELESS, shapeless);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(RegCustomBlock.ALTAR_BLOCK), ALTAR_SHAPED, ALTAR_SHAPELESS);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new AltarShapedTransferHandler(registration.getTransferHelper()), ALTAR_SHAPED);
        registration.addRecipeTransferHandler(new AltarShapelessTransferHandler(registration.getTransferHelper()), ALTAR_SHAPELESS);
    }
}
