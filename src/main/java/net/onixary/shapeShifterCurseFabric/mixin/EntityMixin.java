package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.onixary.shapeShifterCurseFabric.additional_power.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "bypassesSteppingEffects", at = @At("RETURN"), cancellable = true)
    private void bypassesSteppingEffects(CallbackInfoReturnable<Boolean> cir) {
        // 只有玩家需要这个Power 所以为了减少性能开销 所以做了个判断
        if ((Object)this instanceof PlayerEntity player && !cir.getReturnValueZ()) {
            int powerCount = PowerHolderComponent.getPowers(player, BypassesSteppingEffectsPower.class).size();
            if (powerCount > 0) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "bypassesLandingEffects", at = @At("RETURN"), cancellable = true)
    private void bypassesLandingEffects(CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof PlayerEntity player && !cir.getReturnValueZ()) {
            int powerCount = PowerHolderComponent.getPowers(player, BypassesLandingEffectsPower.class).size();
            if (powerCount > 0) {
                cir.setReturnValue(true);
            }
        }
    }

    // 原版用 canClimb 而非 isClimbing 计算垂直步距和空中脚步声，保留细雪的独立判定。
    @ModifyReturnValue(method = "canClimb", at = @At("RETURN"))
    private boolean shapeShifter$canClimbForSteps(boolean original, BlockState state) {
        if (original && (Object) this instanceof LivingEntity entity && state.isIn(BlockTags.CLIMBABLE)
                && AdditionalPowers.NO_CLIMB.isActive(entity)) {
            return false;
        }
        return original;
    }

    @ModifyReturnValue(method = "canStartRiding", at = @At("RETURN"))
    private boolean shapeShifter$canStartRiding(boolean original, Entity vehicle) {
        if (original && (Object) this instanceof PlayerEntity player && NoSaddleRidingPower.preventsRiding(player, vehicle)) {
            return false;
        }
        return original;
    }

    // 玩家可能在骑乘途中变身。
    @Inject(method = "tickRiding", at = @At("TAIL"))
    private void shapeShifter$dismountSaddleMount(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity player && !player.getWorld().isClient
                && NoSaddleRidingPower.preventsRiding(player, player.getVehicle())) {
            player.stopRiding();
        }
    }

    @Unique
    private boolean shapeShifter$longStepInterval;

    @Inject(method = "calculateNextStepSoundDistance", at = @At("RETURN"), cancellable = true)
    private void modifyFootstepSoundDistance(CallbackInfoReturnable<Float> cir) {
        if ((Object)this instanceof PlayerEntity player) {
            var powers = PowerHolderComponent.getPowers(player, ModifyFootstepSoundSpeedPower.class);
            if (!powers.isEmpty()) {
                var power = powers.get(0);
                if (player.isTouchingWater()) {
                    // This vanilla threshold also schedules swimming sounds; retain their uniform cadence.
                    shapeShifter$longStepInterval = false;
                    cir.setReturnValue(player.distanceTraveled + 1.0f / power.getSpeedMultiplierFor(player));
                } else {
                    cir.setReturnValue(player.distanceTraveled + power.getStepSoundDistance(player, 1.0f, shapeShifter$longStepInterval));
                    shapeShifter$longStepInterval = !shapeShifter$longStepInterval;
                }
            } else {
                shapeShifter$longStepInterval = false;
            }
        }
    }

    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void canFreeze(CallbackInfoReturnable<Boolean> cir) {
        if (PowerHolderComponent.hasPower((Entity) (Object) this, ImmuneFreezePower.class)) {
            cir.setReturnValue(false);
        }
    }

    private boolean lastIsSwimming = false;

    @Inject(method = "updateSwimming", at = @At("HEAD"))
    private void updateSwimmingH(CallbackInfo ci) {
        lastIsSwimming = ((Entity) (Object) this).isSwimming();
    }

    @Inject(method = "updateSwimming", at = @At("TAIL"))
    private void updateSwimmingT(CallbackInfo ci) {
        if (((Entity) (Object) this).isSwimming()) {
            return;
        }
        if ((Object) this instanceof PlayerEntity player && PowerHolderComponent.hasPower(player, AlwaysSprintSwimmingPower.class)) {
            if (lastIsSwimming) {
                player.setSwimming(player.isTouchingWater() && !player.hasVehicle());
            } else {
                player.setSwimming(player.isSubmergedInWater() && !player.hasVehicle() && player.getWorld().getFluidState(player.getBlockPos()).isIn(FluidTags.WATER));
            }
        }
    }
}
