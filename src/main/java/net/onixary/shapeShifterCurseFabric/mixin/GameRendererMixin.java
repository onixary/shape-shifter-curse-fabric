package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.apace100.apoli.component.PowerHolderComponent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.onixary.shapeShifterCurseFabric.features.CustomFeralItemRenderer;
import net.onixary.shapeShifterCurseFabric.screen_effect.EntityMarkers;
import net.onixary.shapeShifterCurseFabric.screen_effect.WorldDepthPulse;
import net.minecraft.client.util.math.MatrixStack;
import net.onixary.shapeShifterCurseFabric.additional_power.DisableHurtCameraPower;
import net.onixary.shapeShifterCurseFabric.screen_effect.TransformOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique private static final boolean SSC_HAS_FIRST_PERSON = FabricLoader.getInstance().isModLoaded("firstperson");

    // 低头时也由原版持续更新装备进度，避免 FPM 动态手部让进食动画从屏幕外开始。
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;updateHeldItems()V"))
    private void ssc$updateHeldItems(HeldItemRenderer renderer, Operation<Void> original) {
        if (SSC_HAS_FIRST_PERSON && CustomFeralItemRenderer.usesFirstPersonItemLayer(MinecraftClient.getInstance().player)) {
            CustomFeralItemRenderer.withVanillaItemPass(() -> original.call(renderer));
        } else {
            original.call(renderer);
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/GameRenderer;renderWorld(FJLnet/minecraft/client/util/math/MatrixStack;)V",
            shift = At.Shift.AFTER))
    private void ssc$renderDepthPulse(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
        WorldDepthPulse.render(tickDelta);
        EntityMarkers.render(tickDelta);
    }

    // This point is after vanilla's death tilt and before the hurt camera rotations.
    @Inject(method = "tiltViewWhenHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;getDamageTiltYaw()F"), cancellable = true)
    private void shape_shifter_curse$disableHurtCamera(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (PowerHolderComponent.hasPower(MinecraftClient.getInstance().getCameraEntity(), DisableHurtCameraPower.class)) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;pop()V", ordinal = 0))
    private void shape_shifter_curse$renderOverlayAboveHud(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
        TransformOverlay.INSTANCE.render();
    }
}
