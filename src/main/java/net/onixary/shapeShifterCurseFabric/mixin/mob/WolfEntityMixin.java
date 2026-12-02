package net.onixary.shapeShifterCurseFabric.mixin.mob;

import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.UntamedActiveTargetGoal;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.additional_power.AdditionalPowers;
import net.onixary.shapeShifterCurseFabric.additional_power.HostileWolfPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(WolfEntity.class)
public abstract class WolfEntityMixin extends TameableEntity implements Angerable {
    protected WolfEntityMixin(EntityType<? extends TameableEntity> entityType, World world) {
        super(entityType, world);
    }

    @Unique
    private boolean canAttack(LivingEntity entity) {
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
