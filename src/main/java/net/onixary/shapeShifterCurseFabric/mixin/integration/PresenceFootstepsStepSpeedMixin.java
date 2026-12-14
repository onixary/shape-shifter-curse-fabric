package net.onixary.shapeShifterCurseFabric.mixin.integration;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import eu.ha3.presencefootsteps.world.Association;
import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.additional_power.ModifyFootstepSoundSpeedPower;
import net.onixary.shapeShifterCurseFabric.additional_power.NoStepSoundPower;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// Presence Footsteps 自带步频判定(TerrestrialStepSoundGenerator.simulateFootsteps)，
// 不经过原版 calculateNextStepSoundDistance，因此需要单独调整步距和相位。
@Mixin(targets = "eu.ha3.presencefootsteps.sound.generator.TerrestrialStepSoundGenerator", remap = false)
public abstract class PresenceFootstepsStepSpeedMixin {
    @Final
    @Shadow(remap = false)
    protected LivingEntity entity;

    @Shadow(remap = false)
    protected boolean isRightFoot;

    @Shadow(remap = false)
    protected abstract boolean hasStoppingConditions();

    // Only the ground step uses this overload. Keep PF's foot alternation, swimming and landings.
    @ModifyExpressionValue(
        method = "produceStep(Leu/ha3/presencefootsteps/sound/State;D)V",
        at = @At(value = "INVOKE",
            target = "Leu/ha3/presencefootsteps/world/AssociationPool;findAssociation(DZ)Leu/ha3/presencefootsteps/world/Association;",
            remap = false),
        remap = false)
    private Association shapeShifter$replaceStepSound(Association original) {
        if (!original.isSilent() && entity instanceof PlayerEntity player && !player.isTouchingWater()) {
            var power = NoStepSoundPower.getActive(player);
            if (power != null && power.playReplacement()) return Association.NOT_EMITTER;
        }
        return original;
    }

    @ModifyExpressionValue(
        method = "simulateFootsteps",
        at = @At(value = "INVOKE",
            target = "Leu/ha3/presencefootsteps/sound/generator/Modifier;reevaluateDistance(Leu/ha3/presencefootsteps/sound/State;F)F",
            remap = false),
        remap = false)
    private float shapeShifter$modifyStepDistance(float original) {
        if (entity instanceof PlayerEntity player) {
            var powers = PowerHolderComponent.getPowers(player, ModifyFootstepSoundSpeedPower.class);
            if (!powers.isEmpty()) {
                var power = powers.get(0);
                if (hasStoppingConditions()) {
                    return original / power.getSpeedMultiplierFor(player);
                }
                // PF checks this threshold every frame, but switches feet only when producing a step.
                return power.getStepSoundDistance(player, original, !isRightFoot);
            }
        }
        return original;
    }
}
