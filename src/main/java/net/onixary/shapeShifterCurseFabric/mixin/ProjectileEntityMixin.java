package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.util.modifier.Modifier;
import io.github.apace100.apoli.util.modifier.ModifierUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.onixary.shapeShifterCurseFabric.additional_power.ProjectileDivergenceModifyPower;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ProjectileEntity.class)
public abstract class ProjectileEntityMixin {
    @Shadow
    public abstract @Nullable Entity getOwner();

    @Unique
    public Entity tempOwner;

    // @ModifyVariable(method = "setVelocity(Lnet/minecraft/entity/Entity;FFFFF)V", at = @At("HEAD"), ordinal = 4, argsOnly = true)
    // private float setVelocityA(float divergence, @Local(argsOnly = true) Entity owner) {
    //     List<ProjectileDivergenceModifyPower> powers = PowerHolderComponent.getPowers(owner, ProjectileDivergenceModifyPower.class);
    //     List<Modifier> modifiers = powers.stream()
    //             .flatMap(p -> p.getModifiers().stream())
    //             .toList();
    //     return (float) ModifierUtil.applyModifiers(owner, modifiers, divergence);
    // }

    @Inject(method = "setVelocity(Lnet/minecraft/entity/Entity;FFFFF)V", at = @At("HEAD"))
    private void setVelocityA(Entity shooter, float pitch, float yaw, float roll, float speed, float divergence, CallbackInfo ci) {
        tempOwner = shooter;
    }

    @ModifyVariable(method = "setVelocity(DDDFF)V", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float setVelocityB(float divergence) {
        Entity owner = this.getOwner();
        if (tempOwner != null) owner = tempOwner;
        if (owner == null) return divergence;
        List<ProjectileDivergenceModifyPower> powers = PowerHolderComponent.getPowers(owner, ProjectileDivergenceModifyPower.class);
        List<Modifier> modifiers = powers.stream()
                .flatMap(p -> p.getModifiers().stream())
                .toList();
        return (float) ModifierUtil.applyModifiers(owner, modifiers, divergence);
    }
}
