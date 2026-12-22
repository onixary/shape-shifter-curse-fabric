package net.onixary.shapeShifterCurseFabric.integration.rei;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.EntryRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.blocks.RegCustomBlock;
import net.onixary.shapeShifterCurseFabric.blocks.WebComposterBlock;

import java.util.Comparator;
import java.util.List;

final class WebComposterCategory implements DisplayCategory<WebComposterCategory.DigestionDisplay> {
    private static final CategoryIdentifier<DigestionDisplay> ID =
            CategoryIdentifier.of(ShapeShifterCurseFabric.MOD_ID, "web_compostable");

    static void registerCategories(CategoryRegistry registry) {
        registry.add(new WebComposterCategory(), category -> {
            category.addWorkstations(EntryStacks.of(RegCustomBlock.WEB_COMPOSTER));
            category.setQuickCraftingEnabledByDefault(false);
        });
    }

    static void registerDisplays(DisplayRegistry registry) {
        EntryRegistry.getInstance().getEntryStacks()
                .filter(entry -> entry.getType() == VanillaEntryTypes.ITEM)
                .map(entry -> (ItemStack) entry.getValue())
                .filter(WebComposterBlock::canIncrease)
                .map(DigestionDisplay::new)
                .sorted(Comparator.comparingInt(display -> display.chancePercent))
                .forEach(registry::add);
    }

    @Override
    public CategoryIdentifier<DigestionDisplay> getCategoryIdentifier() {
        return ID;
    }

    @Override
    public Text getTitle() {
        return Text.translatable("gui.shape_shifter_curse.category.web_compostable");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(RegCustomBlock.WEB_COMPOSTER);
    }

    @Override
    public int getDisplayHeight() {
        return 38;
    }

    @Override
    public List<Widget> setupDisplay(DigestionDisplay display, Rectangle bounds) {
        int x = bounds.getCenterX();
        int y = bounds.getCenterY();
        Point output = new Point(x + 43, y - 8);
        return List.of(
                Widgets.createRecipeBase(bounds),
                Widgets.createSlot(new Point(x - 63, y - 8)).entries(display.getInputEntries().get(0)).markInput(),
                // An empty cocoon always gains its first level; only later levels roll the chance.
                chanceLabel(x - 16, y - 9, "1", 100),
                chanceLabel(x - 16, y + 1, "2–" + WebComposterBlock.MAX_LEVEL, display.chancePercent),
                Widgets.createArrow(new Point(x + 12, y - 9)),
                Widgets.createResultSlotBackground(output),
                Widgets.createSlot(output).entries(display.getOutputEntries().get(0)).disableBackground().markOutput()
        );
    }

    private static Widget chanceLabel(int x, int y, String levels, int percent) {
        return Widgets.createLabel(new Point(x, y), Text.literal(levels + ": " + percent + "%"))
                .centered().noShadow().color(0xFF404040, 0xFFE0E0E0)
                .tooltip(Text.translatable("text.rei.composting.chance", percent));
    }

    static final class DigestionDisplay extends BasicDisplay {
        private final int chancePercent;

        DigestionDisplay(ItemStack input) {
            super(List.of(EntryIngredients.of(input)), List.of(EntryIngredients.of(WebComposterBlock.ResultItem)));
            chancePercent = Math.round(WebComposterBlock.getIncreaseChance(input) * 100);
        }

        @Override
        public CategoryIdentifier<DigestionDisplay> getCategoryIdentifier() {
            return ID;
        }
    }
}
