package net.onixary.shapeShifterCurseFabric.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.additional_power.NoStepSoundPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class CancelEntityStepSoundMixin {
    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void shapeShifter$playerStepSound(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity player) {
            var power = NoStepSoundPower.getActive(player);
            if (power != null) {
                power.playReplacement();
                ci.cancel();
            }
        }
    }

    // PlayerEntity bypasses playStepSound for layered surfaces. Replace both layers with one step.
    @Inject(method = "playCombinationStepSounds", at = @At("HEAD"), cancellable = true)
    private void shapeShifter$combinedStepSound(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity player) {
            var power = NoStepSoundPower.getActive(player);
            if (power != null && power.playReplacement()) ci.cancel();
        }
    }
}
