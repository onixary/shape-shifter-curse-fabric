package net.onixary.shapeShifterCurseFabric.advancement;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.advancement.AdvancementDisplays;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.blocks.RegCustomBlock;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AdvancementCheck {
    private static final List<String> ADVANCEMENTS = List.of(
            "on_transform_sika_deer_0", "on_transform_sika_deer_3", "on_get_altar", "on_get_form_attuner",
            "on_get_ripple_mirror", "on_get_catalyst_core", "on_get_morphscale_catalyst_core");

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void advancementPreviews(TestContext context) {
        var loader = context.getWorld().getServer().getAdvancementLoader();
        var root = loader.get(ShapeShifterCurseFabric.identifier("on_enable_mod"));
        var completed = new HashSet<String>();
        var shown = new HashSet<String>();
        Runnable refresh = () -> {
            shown.clear();
            AdvancementDisplays.calculateDisplay(root, a -> completed.contains(a.getId().getPath()), (a, visible) -> {
                if (visible && ADVANCEMENTS.contains(a.getId().getPath())) shown.add(a.getId().getPath());
            });
        };
        completed.add("on_enable_mod");
        completed.add("on_first_transform_enable_form_list");
        refresh.run();
        var initial = Set.of("on_get_altar", "on_transform_sika_deer_0", "on_transform_sika_deer_3");
        context.assertTrue(shown.equals(initial), "Expected the altar and both deer previews, got " + shown);
        completed.add("on_open_book_of_shape_shifter");
        refresh.run();
        context.assertTrue(shown.equals(initial), "Reading the book must not reveal altar products");
        completed.add("on_get_altar");
        refresh.run();
        context.assertTrue(shown.size() == 6 && !shown.contains("on_get_morphscale_catalyst_core"),
                "Only the rare core should still be hidden");
        completed.add("on_get_catalyst_core");
        refresh.run();
        context.assertTrue(shown.containsAll(ADVANCEMENTS), "A catalyst core reveals the rare core");
        context.assertTrue(loader.get(ShapeShifterCurseFabric.identifier("on_transform_sika_deer_0"))
                .getDisplay().getIcon().isOf(Items.GRASS), "Initial deer icon");
        context.assertTrue(loader.get(ShapeShifterCurseFabric.identifier("on_transform_sika_deer_3"))
                .getDisplay().getIcon().isOf(Items.OXEYE_DAISY), "Permanent deer icon");
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void transformationAndInventoryCriteria(TestContext context) {
        var player = context.createMockCreativeServerPlayerInWorld();
        try {
            transform(context, player, RegPlayerForms.BAT_0);
            transform(context, player, RegPlayerForms.BAT_3);
            transform(context, player, RegPlayerForms.SIKA_DEER_0, "on_transform_sika_deer_0");
            transform(context, player, RegPlayerForms.SIKA_DEER_1);
            transform(context, player, RegPlayerForms.SIKA_DEER_2);
            transform(context, player, RegPlayerForms.SIKA_DEER_3, "on_transform_sika_deer_3");

            obtain(context, player, RegCustomBlock.ALTAR_BLOCK, "on_get_altar");
            obtain(context, player, RegCustomBlock.FORM_ATTUNER_BLOCK, "on_get_form_attuner");
            obtain(context, player, RegCustomItem.RIPPLE_MIRROR, "on_get_ripple_mirror");
            obtain(context, player, RegCustomItem.MORPHSCALE_CORE);
            for (var core : List.of(RegCustomItem.JUNGLE_CATALYST_CORE, RegCustomItem.WEB_CATALYST_CORE,
                    RegCustomItem.FROST_CATALYST_CORE, RegCustomItem.FOXFIRE_CATALYST_CORE,
                    RegCustomItem.SURGE_CATALYST_CORE, RegCustomItem.DUNE_CATALYST_CORE, RegCustomItem.NIGHT_CATALYST_CORE)) {
                obtain(context, player, core, "on_get_catalyst_core");
            }
            obtain(context, player, RegCustomItem.MORPHSCALE_CATALYST_CORE,
                    "on_get_catalyst_core", "on_get_morphscale_catalyst_core");
        } finally {
            player.discard();
        }
        context.complete();
    }

    private static void transform(TestContext context, ServerPlayerEntity player, IForm form, String... expected) {
        ShapeShifterCurseFabric.ON_TRANSFORM_FORM.trigger(player, form);
        checkAwards(context, player, form.getFormID().toString(), expected);
    }

    private static void obtain(TestContext context, ServerPlayerEntity player, ItemConvertible item, String... expected) {
        player.getInventory().setStack(0, new ItemStack(item));
        player.playerScreenHandler.sendContentUpdates();
        checkAwards(context, player, item.asItem().toString(), expected);
    }

    private static void checkAwards(TestContext context, ServerPlayerEntity player, String source, String... expected) {
        var loader = context.getWorld().getServer().getAdvancementLoader();
        var tracker = player.getAdvancementTracker();
        var awarded = new HashSet<String>();
        for (String path : ADVANCEMENTS) {
            var advancement = loader.get(ShapeShifterCurseFabric.identifier(path));
            context.assertTrue(advancement != null, "Missing advancement: " + path);
            var progress = tracker.getProgress(advancement);
            if (progress.isDone()) awarded.add(path);
            // Each core must unlock its advancement on its own.
            progress.getObtainedCriteria().forEach(key -> tracker.revokeCriterion(advancement, key));
        }
        var wanted = Set.of(expected);
        context.assertTrue(awarded.equals(wanted), source + ": expected " + wanted + ", got " + awarded);
    }
}
