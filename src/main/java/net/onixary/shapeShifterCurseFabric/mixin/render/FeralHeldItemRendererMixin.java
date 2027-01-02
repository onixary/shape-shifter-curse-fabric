package net.onixary.shapeShifterCurseFabric.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.features.CustomFeralItemRenderer;
import net.onixary.shapeShifterCurseFabric.util.CustomEdibleUtils;
import net.onixary.shapeShifterCurseFabric.util.FeralRenderUtils;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HeldItemRenderer.class)
public abstract class FeralHeldItemRendererMixin {
    @Shadow protected abstract void renderMapInBothHands(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                                         float pitch, float equipProgress, float swingProgress);
    @Shadow protected abstract void renderMapInOneHand(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                                       float equipProgress, Arm arm, float swingProgress, ItemStack item);
    @Shadow protected abstract void applyBrushTransformation(MatrixStack matrices, float tickDelta, Arm arm, ItemStack item, float equipProgress);
    @Shadow protected abstract void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress);
    @Shadow protected abstract void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress);

    // 仍由原版决定本帧绘制哪只手（例如拉弓时只绘制持弓手）。
    @WrapOperation(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void ssc$renderFeralItem(HeldItemRenderer renderer, AbstractClientPlayerEntity player, float tickDelta,
                                     float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                     MatrixStack matrices, VertexConsumerProvider consumers, int light, Operation<Void> original) {
        if (item.isEmpty() || !CustomFeralItemRenderer.usesFirstPersonItemLayer(player)
                || (hand == Hand.MAIN_HAND && FeralRenderUtils.isFeralMouthItemBlackListed(item))) {
            original.call(renderer, player, tickDelta, pitch, hand, swingProgress, item, equipProgress, matrices, consumers, light);
            return;
        }

        boolean optimized = ShapeShifterCurseFabric.clientConfig.enableFeralFirstPersonItems;
        UseAction action = null;
        if (optimized && hand == Hand.MAIN_HAND && player.isUsingItem()
                && player.getActiveHand() == hand && player.getItemUseTimeLeft() > 0) {
            action = CustomEdibleUtils.getPowerFoodComponent(player, item) != null ? UseAction.EAT : item.getUseAction();
        }
        // 进食和饮用直接走原版手部动画，包括装备进度和 CustomEdible 的食用时长。
        if (!optimized || action == UseAction.EAT || action == UseAction.DRINK) {
            CustomFeralItemRenderer.withVanillaItemPass(() ->
                    original.call(renderer, player, tickDelta, pitch, hand, swingProgress, item, equipProgress, matrices, consumers, light));
            return;
        }

        if (player.isUsingSpyglass()) return;
        boolean offHand = hand == Hand.OFF_HAND;
        if (offHand && !ssc$isMap(item)) return;

        matrices.push();
        if (offHand) {
            // 副手地图固定使用右下角的单手姿势，不随惯用手或 FPM 模式改变。
            renderMapInOneHand(matrices, consumers, light, 0.0F, Arm.RIGHT, swingProgress, item);
        } else if (item.isOf(Items.FILLED_MAP)) {
            if (player.getOffHandStack().isEmpty()) {
                renderMapInBothHands(matrices, consumers, light, pitch, 0.0F, swingProgress);
            } else {
                Arm mapArm = ssc$isMap(player.getOffHandStack()) ? Arm.LEFT : player.getMainArm();
                renderMapInOneHand(matrices, consumers, light, 0.0F, mapArm, swingProgress, item);
            }
        } else {
            // 左撇子的口叼长物会横穿右侧地图，有地图时统一向左叼。
            Arm arm = ssc$isMap(player.getOffHandStack()) ? Arm.RIGHT : player.getMainArm();
            ssc$applyItemPose(matrices, player, arm, item, action, tickDelta, swingProgress);
            boolean left = arm == Arm.LEFT;
            ModelTransformationMode mode = left ? ModelTransformationMode.FIRST_PERSON_LEFT_HAND : ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;
            renderer.renderItem(player, item, mode, left, matrices, consumers, light);
        }
        matrices.pop();
    }

    @Unique
    private static boolean ssc$isMap(ItemStack item) {
        return item.isOf(Items.FILLED_MAP) || item.isOf(Items.MAP);
    }

    @Unique
    private void ssc$applyItemPose(MatrixStack matrices, AbstractClientPlayerEntity player, Arm arm, ItemStack item,
                                   @Nullable UseAction action, float tickDelta, float swingProgress) {
        if (action != null) {
            switch (action) {
                case BLOCK -> applyEquipOffset(matrices, arm, 0.0F);
                case BRUSH -> applyBrushTransformation(matrices, tickDelta, arm, item, 0.0F);
                case BOW, CROSSBOW, SPEAR -> {
                    applyEquipOffset(matrices, arm, 0.0F);
                    float remaining = player.getItemUseTimeLeft() - tickDelta + 1.0F;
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
