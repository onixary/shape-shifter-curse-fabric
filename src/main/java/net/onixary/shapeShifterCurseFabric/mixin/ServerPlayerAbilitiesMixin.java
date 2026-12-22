package net.onixary.shapeShifterCurseFabric.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerAbilitiesMixin {
    // 切换游戏模式等服务端操作不会触发客户端的 onUpdatePlayerAbilities。
    @Inject(method = "sendAbilitiesUpdate", at = @At("TAIL"))
    private void ssc$syncFlight(CallbackInfo ci) {
        PlayerFormComponent.COMPONENT.get((ServerPlayerEntity) (Object) this).checkFlyUpdate();
    }
}
