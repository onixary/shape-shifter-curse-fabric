package net.onixary.shapeShifterCurseFabric.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.onixary.shapeShifterCurseFabric.features.CustomFeralItemRenderer;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.util.CustomEdibleUtils;
import net.onixary.shapeShifterCurseFabric.util.FeralRenderUtils;
import net.onixary.shapeShifterCurseFabric.util.FormTextureUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HeldItemRenderer.class)
public abstract class FeralHeldItemRendererMixin {
    @Shadow @Final private MinecraftClient client;

    @Shadow protected abstract void renderMapInBothHands(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                                         float pitch, float equipProgress, float swingProgress);
    @Shadow protected abstract void renderMapInOneHand(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                                       float equipProgress, Arm arm, float swingProgress, ItemStack item);
    @Shadow protected abstract void applyBrushTransformation(MatrixStack matrices, float tickDelta, Arm arm, ItemStack item, float equipProgress);
    @Shadow protected abstract void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress);
    @Shadow protected abstract void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress);

    // FirstPerson 可能在 renderFirstPersonItem 入口取消手部渲染，因此只在上层接管主手调用。
    @WrapOperation(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void ssc$renderMouthItem(HeldItemRenderer renderer, AbstractClientPlayerEntity player, float tickDelta,
                                     float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                     MatrixStack matrices, VertexConsumerProvider consumers, int light, Operation<Void> original) {
        if (player != client.player || !client.options.getPerspective().isFirstPerson() || item.isEmpty()
                || FormTextureUtils.getPlayerForm_Render(player).getBodyType() != PlayerFormBodyType.FERAL
                || FeralRenderUtils.useVanillaHands(player) || FeralRenderUtils.isFeralMouthItemBlackListed(item)) {
            original.call(renderer, player, tickDelta, pitch, hand, swingProgress, item, equipProgress, matrices, consumers, light);
            return;
        }

        if (player.isUsingSpyglass()) return;

        Arm arm = player.getMainArm();
        matrices.push();
        if (item.isOf(Items.FILLED_MAP)) {
            if (player.getOffHandStack().isEmpty()) {
                renderMapInBothHands(matrices, consumers, light, pitch, 0.0F, swingProgress);
            } else {
                renderMapInOneHand(matrices, consumers, light, 0.0F, arm, swingProgress, item);
            }
        } else {
            ssc$applyItemPose(matrices, player, arm, item, tickDelta, swingProgress);
            boolean left = arm == Arm.LEFT;
            ModelTransformationMode mode = left ? ModelTransformationMode.FIRST_PERSON_LEFT_HAND : ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;
            renderer.renderItem(player, item, mode, left, matrices, consumers, light);
        }
        matrices.pop();
    }

    @Unique
    private void ssc$applyItemPose(MatrixStack matrices, AbstractClientPlayerEntity player, Arm arm, ItemStack item,
                                   float tickDelta, float swingProgress) {
        if (player.isUsingItem() && player.getItemUseTimeLeft() > 0 && player.getActiveHand() == Hand.MAIN_HAND) {
            UseAction action = CustomEdibleUtils.getPowerFoodComponent(player, item) != null ? UseAction.EAT : item.getUseAction();
            float remaining = player.getItemUseTimeLeft() - tickDelta + 1.0F;
            switch (action) {
                case EAT, DRINK -> {
                    CustomFeralItemRenderer.applyBiteOffset(matrices, remaining);
                    ssc$applyMouthPose(matrices, arm, item, 0.0F);
                }
                case BLOCK -> applyEquipOffset(matrices, arm, 0.0F);
                case BRUSH -> applyBrushTransformation(matrices, tickDelta, arm, item, 0.0F);
                case BOW, CROSSBOW, SPEAR -> {
                    applyEquipOffset(matrices, arm, 0.0F);
                    CustomFeralItemRenderer.applyDrawPose(matrices, arm, item, action, item.getMaxUseTime() - remaining);
                }
                default -> ssc$applyMouthPose(matrices, arm, item, 0.0F);
            }
        } else if (player.isUsingRiptide()) {
            applyEquipOffset(matrices, arm, 0.0F);
            CustomFeralItemRenderer.applyRiptidePose(matrices, arm);
        } else {
            ssc$applyMouthPose(matrices, arm, item, swingProgress);
        }
    }

    @Unique
    private void ssc$applyMouthPose(MatrixStack matrices, Arm arm, ItemStack item, float swingProgress) {
        CustomFeralItemRenderer.applyMouthPosition(matrices, arm, item, swingProgress);
        // 先绕嘴部做原版挥动，再横放物品，避免把挥动轴也一起转横。
        if (swingProgress != 0.0F) applySwingOffset(matrices, arm, swingProgress);
        CustomFeralItemRenderer.applyMouthOrientation(matrices, arm, item);
    }
}
