package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.onixary.shapeShifterCurseFabric.additional_power.FovConditionedAttributePower;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(AbstractClientPlayerEntity.class)
public abstract class PlayerEntitySpeedFOVMixin {

    @Unique private static final float MIN_WALK_SPEED_FACTOR = 0.95F * 2 - 1.0F;
    @Unique private static final float MAX_WALK_SPEED_FACTOR = 2.5F * 2 - 1.0F;

    // 只替换原版 FOV 公式中的移动速度；飞行、拉弓、望远镜和视野效果滑块仍由原版处理。
    @ModifyExpressionValue(method = "getFovMultiplier", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;getAttributeValue(Lnet/minecraft/entity/attribute/EntityAttribute;)D"))
    private double ssc$movementSpeedForFov(double original, @Share("fovSpeed") LocalFloatRef speed) {
        double filtered = FovConditionedAttributePower.movementSpeedForFov((AbstractClientPlayerEntity) (Object) this, original);
        speed.set((float) filtered);
        return filtered;
    }

    // 原有的形态视野限幅也必须使用同一份速度，否则被排除的修正仍会通过分母影响视野。
    @ModifyExpressionValue(method = "getFovMultiplier", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerAbilities;getWalkSpeed()F"))
    private float ssc$modifyWalkSpeed(float original, @Share("fovSpeed") LocalFloatRef speed) {
        var self = (AbstractClientPlayerEntity) (Object) this;
        if (RegPlayerForms.ORIGINAL_BEFORE_ENABLE.isPlayerForm(self)) {
            return original;
        }
        return Math.min(MAX_WALK_SPEED_FACTOR * speed.get(), Math.max(MIN_WALK_SPEED_FACTOR * speed.get(), original));
    }

}
