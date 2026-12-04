package net.onixary.shapeShifterCurseFabric.mixin.mob;

import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PolarBearEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.additional_power.AdditionalPowers;
import net.onixary.shapeShifterCurseFabric.additional_power.HostilePolarBearPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PolarBearEntity.class)
public abstract class PolarBearEntityMixin extends AnimalEntity implements Angerable {
    protected PolarBearEntityMixin(EntityType<? extends AnimalEntity> entityType, World world) {
        super(entityType, world);
    }

    @Unique
    private boolean canAttack(LivingEntity entity) {
        List<HostilePolarBearPower> hostilePolarBearPower = PowerHolderComponent.getPowers(entity, HostilePolarBearPower.class);
        if (!hostilePolarBearPower.isEmpty()) {
            double maxRange = hostilePolarBearPower.stream().mapToDouble(p -> p.range).max().getAsDouble();
            return this.squaredDistanceTo(entity) <= maxRange * maxRange;
        }
        return false;
    }

    @Inject(method = "initGoals", at = @At("RETURN"))
    private void initGoals(CallbackInfo ci) {
        PolarBearEntity realThis = (PolarBearEntity) (Object) this;
        this.targetSelector.add(4, new ActiveTargetGoal<>(realThis, PlayerEntity.class, false, this::canAttack));
    }
}
