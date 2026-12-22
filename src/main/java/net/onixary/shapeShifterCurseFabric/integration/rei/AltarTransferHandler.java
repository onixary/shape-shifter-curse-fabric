package net.onixary.shapeShifterCurseFabric.integration.rei;

import me.shedaniel.rei.api.client.gui.widgets.Slot;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.onixary.shapeShifterCurseFabric.custom_ui.AltarCraftUIHandler;

import java.util.List;

final class AltarTransferHandler implements TransferHandler {
    @Override
    public ApplicabilityResult checkApplicable(Context context) {
        return context.getMenu() instanceof AltarCraftUIHandler && context.getDisplay() instanceof AltarDisplay
                ? ApplicabilityResult.createApplicable() : ApplicabilityResult.createNotApplicable();
    }

    @Override
    public Result handle(Context context) {
        if (!(context.getMenu() instanceof AltarCraftUIHandler menu)
                || !(context.getDisplay() instanceof AltarDisplay display)) {
            return Result.createNotApplicable();
        }
        var client = context.getMinecraft();
        if (client.player == null || client.interactionManager == null || client.player.currentScreenHandler != menu
                || !menu.getCursorStack().isEmpty()) {
            return Result.createFailed(Text.translatable("error.rei.not.supported.move.items"));
        }

        var plan = AltarTransferPlan.create(menu, display.ingredients(), context.isStackedCrafting());
        if (!plan.missing().isEmpty()) {
            return missingMaterials(display, plan.missing());
        }
        if (plan.inventoryFull()) {
            return Result.createFailed(Text.translatable("rei.rei.no.slot.in.inv"));
        }
        if (context.isActuallyCrafting()) {
            for (var click : plan.clicks()) {
                client.interactionManager.clickSlot(menu.syncId, click.slot(), click.button(), SlotActionType.PICKUP, client.player);
            }
        }
        return Result.createSuccessful().blocksFurtherHandling();
    }

    private static Result missingMaterials(AltarDisplay display, List<Integer> missing) {
        return Result.createFailed(Text.translatable("error.rei.not.enough.materials"))
                .tooltipMissing(missing.stream().map(display.getInputEntries()::get).toList())
                .renderer((graphics, mouseX, mouseY, delta, widgets, bounds, recipe) -> {
                    int index = 0;
                    for (var widget : widgets) {
                        if (widget instanceof Slot slot && slot.getNoticeMark() == Slot.INPUT && missing.contains(index++)) {
                            var box = slot.getInnerBounds();
                            graphics.fill(box.x, box.y, box.getMaxX(), box.getMaxY(), 50, 0x40ff0000);
                        }
                    }
                });
    }
}
