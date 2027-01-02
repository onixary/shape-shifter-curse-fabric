package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.particle.CrackParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.ColorHelper.Argb;
import net.onixary.shapeShifterCurseFabric.client.CustomEdibleParticleEffect;
import net.onixary.shapeShifterCurseFabric.util.CustomEdibleUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class CustomEdibleParticleMixin {
    @Mixin(LivingEntity.class)
    public abstract static class Eating {
        @Inject(method = "spawnItemParticles", at = @At("HEAD"))
        private void ssc$getFoodTint(ItemStack stack, int count, CallbackInfo ci,
                                     @Share("food") LocalRef<CustomEdibleParticleEffect> food) {
            // 装备损坏也会调用此方法。只为正在吃的自定义食物取色，每口取一次。
            if (!((Object) this instanceof PlayerEntity player) || !player.getWorld().isClient
                    || player.getActiveItem() != stack || CustomEdibleUtils.getPowerFoodComponent(player, stack) == null) return;
            var provider = ColorProviderRegistry.ITEM.get(stack.getItem());
            if (provider == null) return;
            int tint = provider.getColor(stack, 0);
            if (tint != -1) food.set(new CustomEdibleParticleEffect(stack, tint));
        }

        @ModifyArg(method = "spawnItemParticles", at = @At(value = "INVOKE",
                target = "Lnet/minecraft/world/World;addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"), index = 0)
        private ParticleEffect ssc$foodParticle(ParticleEffect original,
                                               @Share("food") LocalRef<CustomEdibleParticleEffect> food) {
            return food.get() != null ? food.get() : original;
        }
    }

    @Mixin(CrackParticle.ItemFactory.class)
    public abstract static class Factory {
        @ModifyReturnValue(method = "createParticle(Lnet/minecraft/particle/ItemStackParticleEffect;Lnet/minecraft/client/world/ClientWorld;DDDDDD)Lnet/minecraft/client/particle/Particle;",
                at = @At("RETURN"))
        private Particle ssc$tintFood(Particle particle, ItemStackParticleEffect effect) {
            if (effect instanceof CustomEdibleParticleEffect food) {
                particle.setColor(Argb.getRed(food.tint) / 255f, Argb.getGreen(food.tint) / 255f, Argb.getBlue(food.tint) / 255f);
            }
            return particle;
        }
    }
}
