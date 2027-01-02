package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.PowerTypeRegistry;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;

import static net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED;
import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.identifier;

public class FovConditionedAttributePowerCheck {
    private static final Identifier SOURCE = new Identifier("ssc-altar-checks", "fov_modifiers");

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void batFollowsAppliedModifierNotLocalCondition(TestContext context) {
        var player = context.createMockSurvivalPlayer();
        var holder = PowerHolderComponent.KEY.get(player);
        player.setSprinting(true);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200));
        holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_0_sprint_speed")), SOURCE);
        player.getAttributeInstance(GENERIC_MOVEMENT_SPEED).addTemporaryModifier(new EntityAttributeModifier(
                "Unrelated slowdown", -0.2, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
        double baseline = player.getAttributeValue(GENERIC_MOVEMENT_SPEED);

        var bat = PowerTypeRegistry.get(identifier("form_bat_3_ground_speed_down"));
        holder.addPower(bat, SOURCE);
        var power = holder.getPower(bat);
        player.setOnGround(true);
        player.age = 4;
        power.tick();
        checkSpeeds(context, player, baseline, baseline);
        player.age = 5;
        power.tick();
        checkSpeeds(context, player, baseline * 0.8, baseline);
        player.setOnGround(false);
        player.age = 6;
        power.tick();
        checkSpeeds(context, player, baseline * 0.8, baseline);
        player.age = 10;
        power.tick();
        checkSpeeds(context, player, baseline, baseline);
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void axolotlAndOcelotSneakingStayIndependent(TestContext context) {
        var player = context.createMockSurvivalPlayer();
        var holder = PowerHolderComponent.KEY.get(player);
        player.setSneaking(true);
        var ocelot = PowerTypeRegistry.get(identifier("sneaking_speed_up"));
        var axolotl = PowerTypeRegistry.get(identifier("form_axolotl_2_sneaking_speed"));
        double base = player.getAttributeValue(GENERIC_MOVEMENT_SPEED);
        holder.addPower(ocelot, SOURCE);
        holder.getPower(ocelot).tick();
        checkSpeeds(context, player, base + 0.35, base + 0.35);
        holder.removePower(ocelot, SOURCE);
        holder.addPower(axolotl, SOURCE);
        holder.getPower(axolotl).tick();
        checkSpeeds(context, player, base + 0.35, base);
        holder.addPower(PowerTypeRegistry.get(identifier("speed_down")), SOURCE);
        checkSpeeds(context, player, (base + 0.35) * 0.85, base);
        holder.removePower(axolotl, SOURCE);
        checkSpeeds(context, player, base * 0.85, base);
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void multipleModifiersAndDefaultVisibility(TestContext context) {
        var player = context.createMockSurvivalPlayer();
        var holder = PowerHolderComponent.KEY.get(player);
        double base = player.getAttributeValue(GENERIC_MOVEMENT_SPEED);
        var type = PowerTypeRegistry.get(SOURCE);
        holder.addPower(type, SOURCE);
        checkSpeeds(context, player, (base + 0.03) * 1.5 * 0.8 * 1.2, base * 1.2);
        holder.removePower(type, SOURCE);
        checkSpeeds(context, player, base, base);
        context.complete();
    }

    private static void checkSpeeds(TestContext context, PlayerEntity player, double expected, double expectedFov) {
        double speed = player.getAttributeValue(GENERIC_MOVEMENT_SPEED);
        double fov = FovConditionedAttributePower.movementSpeedForFov(player, speed);
        context.assertTrue(Math.abs(speed - expected) < 1e-6, "Movement speed: " + speed + " expected " + expected);
        context.assertTrue(Math.abs(fov - expectedFov) < 1e-6, "FOV speed: " + fov + " expected " + expectedFov);
        context.assertTrue(player.getAttributeValue(GENERIC_MOVEMENT_SPEED) == speed, "FOV must not change movement speed");
    }
}
