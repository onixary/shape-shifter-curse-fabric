package net.onixary.shapeShifterCurseFabric.mixin.mob;

import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.UntamedActiveTargetGoal;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.additional_power.HostileWolfPower;
import net.onixary.shapeShifterCurseFabric.additional_power.SpawnHostileMobNearbyAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(WolfEntity.class)
public abstract class WolfEntityMixin extends TameableEntity implements Angerable {
    protected WolfEntityMixin(EntityType<? extends TameableEntity> entityType, World world) {
        super(entityType, world);
    }

    @Unique
    private boolean isAmbushWolf() {
        return !isTamed() && getCommandTags().contains(SpawnHostileMobNearbyAction.AMBUSH_WOLF_TAG);
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return isAmbushWolf() || super.canImmediatelyDespawn(distanceSquared);
    }

    @Inject(method = "interactMob", at = @At("HEAD"), cancellable = true)
    private void preventAmbusherTaming(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (isAmbushWolf() && player.getStackInHand(hand).isOf(Items.BONE)) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void clearInvalidPetAnger(CallbackInfo ci) {
        if (getWorld().isClient || getType() != EntityType.WOLF || !isTamed()) return;
        // Anger never counts down while targeting a player, even an owner the dog cannot attack.
        var owner = getOwnerUuid();
        var target = getTarget();
        if (owner != null && owner.equals(target == null ? getAngryAt() : target.getUuid())
                || target instanceof WolfEntity wolf && !wolf.isAlive()) {
            stopAnger();
        }
    }

    @Unique
    private boolean canAttack(LivingEntity entity) {
        // UntamedActiveTargetGoal only checks taming on start, not while pursuing a target.
        if (isTamed()) return false;
        List<HostileWolfPower> hostileWolfPower = PowerHolderComponent.getPowers(entity, HostileWolfPower.class);
        if (!hostileWolfPower.isEmpty()) {
            double maxRange = hostileWolfPower.stream().mapToDouble(p -> p.range).max().getAsDouble();
            return this.squaredDistanceTo(entity) <= maxRange * maxRange;
        }
        return false;
    }

    @Inject(method = "initGoals", at = @At("RETURN"))
    private void initGoals(CallbackInfo ci) {
        WolfEntity realThis = (WolfEntity) (Object) this;
        this.targetSelector.add(5, new UntamedActiveTargetGoal<PlayerEntity>(realThis, PlayerEntity.class, false, this::canAttack));
    }
}
