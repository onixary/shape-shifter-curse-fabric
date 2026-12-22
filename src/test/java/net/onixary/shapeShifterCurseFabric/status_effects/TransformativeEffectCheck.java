package net.onixary.shapeShifterCurseFabric.status_effects;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.world.GameMode;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;

public class TransformativeEffectCheck {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void milkPreservesVanillaTransformativeInstance(TestContext context) {
        var player = context.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        FormUtils.setForm(player, RegPlayerForms.ORIGINAL_SHIFTER);

        // Vanilla sources such as /effect give use a plain StatusEffectInstance.
        var curse = new StatusEffectInstance(RegTStatusEffect.TO_BAT_0_EFFECT, 600);
        context.assertTrue(player.addStatusEffect(curse), "Transformation effect applied");
        context.assertTrue(player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600)), "Speed applied");

        new ItemStack(Items.MILK_BUCKET).finishUsing(context.getWorld(), player);
        context.assertTrue(player.getStatusEffect(curse.getEffectType()) == curse, "Milk preserves the original transformation instance");
        context.assertTrue(!player.hasStatusEffect(StatusEffects.SPEED), "Milk still clears ordinary effects");

        new ItemStack(Items.GOLDEN_APPLE).finishUsing(context.getWorld(), player);
        context.assertTrue(!player.hasStatusEffect(curse.getEffectType()), "A golden apple still cures the transformation");
        player.discard();
        context.complete();
    }
}
