package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.onixary.shapeShifterCurseFabric.additional_power.NoSaddleRidingPower;
import net.onixary.shapeShifterCurseFabric.additional_power.VirtualShieldPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow public ClientPlayerEntity player;

    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void ssc$preventGuardedAttack(CallbackInfoReturnable<Boolean> cir) {
        if (VirtualShieldPower.blocksInteractions(player)) cir.setReturnValue(false);
    }

    @Inject(method = {"doItemUse", "doItemPick"}, at = @At("HEAD"), cancellable = true)
    private void ssc$preventGuardedUse(CallbackInfo ci) {
        if (VirtualShieldPower.blocksInteractions(player)) ci.cancel();
    }

    @WrapOperation(method = "doItemUse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"))
    private ActionResult ssc$skipBlockedMountSwing(ClientPlayerInteractionManager manager, PlayerEntity player,
                                                    Entity target, Hand hand, Operation<ActionResult> original) {
        boolean blockedMount = NoSaddleRidingPower.shouldSuppressMountSwing(player, target, hand);
        ActionResult result = original.call(manager, player, target, hand);
        // 保留原版交互结果的消耗语义，避免继续使用手中物品或触发副手。
        return blockedMount && result.shouldSwingHand() ? ActionResult.CONSUME : result;
    }

    @ModifyVariable(method = "handleBlockBreaking", at = @At("HEAD"), argsOnly = true)
    private boolean ssc$stopGuardedMining(boolean breaking) {
        // Treat raising the guard like releasing attack so vanilla cancels mining in progress.
        return breaking && !VirtualShieldPower.blocksInteractions(player);
    }
}
