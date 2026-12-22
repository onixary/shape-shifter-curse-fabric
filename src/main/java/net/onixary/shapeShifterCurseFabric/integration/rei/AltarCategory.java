package net.onixary.shapeShifterCurseFabric.integration.rei;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.blocks.RegCustomBlock;
import net.onixary.shapeShifterCurseFabric.integration.AltarRecipeInfo;

import java.util.ArrayList;
import java.util.List;

final class AltarCategory implements DisplayCategory<AltarDisplay> {
    private static final Identifier TEXTURE = ShapeShifterCurseFabric.identifier("textures/gui/altar_craft_ui.png");
    private final CategoryIdentifier<AltarDisplay> id;

    AltarCategory(CategoryIdentifier<AltarDisplay> id) {
        this.id = id;
    }

    @Override
    public CategoryIdentifier<AltarDisplay> getCategoryIdentifier() {
        return id;
    }

    @Override
    public Text getTitle() {
        return Text.translatable("gui.shape_shifter_curse.category." + id.getIdentifier().getPath());
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(RegCustomBlock.ALTAR_BLOCK);
    }

    @Override
    public int getDisplayWidth(AltarDisplay display) {
        return 174;
    }

    @Override
    public int getDisplayHeight() {
        return 79;
    }

    static Rectangle processBar(int x, int y) {
        return new Rectangle(x + 84, y + 39, 43, 9);
    }

    @Override
    public List<Widget> setupDisplay(AltarDisplay display, Rectangle bounds) {
        int x = bounds.x;
        int y = bounds.y;
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createTexturedWidget(TEXTURE, bounds));
        if (id.equals(SSC_REI_Plugin.ALTAR_SHAPELESS)) {
            widgets.add(Widgets.createShapelessIcon(new Point(bounds.getMaxX() - 8, y + 7)));
        }
        Rectangle processBar = processBar(x, y);
        widgets.add(Widgets.createTexturedWidget(TEXTURE, processBar, 174, 0));
        widgets.add(Widgets.createTooltip(processBar, AltarRecipeInfo.processTooltip(display.recipe(), display.requireAdvancement)));

        var inputs = display.getInputEntries();
        for (int i = 0; i < 9; i++) {
            Point slot = new Point(x + 26 + i % 3 * 18, y + 17 + i / 3 * 18);
            widgets.add(Widgets.createSlot(slot).disableBackground().entries(inputs.get(i)).markInput());
        }
        widgets.add(Widgets.createSlot(new Point(x + 97, y + 22)).disableBackground().entries(inputs.get(9)).markInput());
        widgets.add(Widgets.createSlot(new Point(x + 84, y + 53)).disableBackground().entries(inputs.get(10)).markInput());
        widgets.add(Widgets.createSlot(new Point(x + 134, y + 35)).disableBackground().entries(display.getOutputEntries().get(0)).markOutput());
        return widgets;
    }
}
