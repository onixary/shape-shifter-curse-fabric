package net.onixary.shapeShifterCurseFabric.mixin.mob;

import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.additional_power.HostileWolfPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RevengeGoal.class)
public abstract class RevengeGoalMixin extends TrackTargetGoal {
    protected RevengeGoalMixin(MobEntity mob, boolean checkVisibility) {
        super(mob, checkVisibility);
    }

    @Inject(method = "setMobEntityTarget", at = @At("HEAD"), cancellable = true)
    private void keepPetsOutOfWildPack(MobEntity ally, LivingEntity target, CallbackInfo ci) {
        // Vanilla compares resolved owners: both a wild wolf and an offline owner's dog return null.
        if (mob instanceof WolfEntity wolf && !wolf.isTamed() && ally instanceof WolfEntity pet && pet.isTamed()
                && target instanceof PlayerEntity && PowerHolderComponent.hasPower(target, HostileWolfPower.class)) {
            ci.cancel();
        }
    }
}
