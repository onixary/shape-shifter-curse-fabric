package net.onixary.shapeShifterCurseFabric.mixin.integration;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.tr7zw.firstperson.versionless.FirstPersonBase;
import net.onixary.shapeShifterCurseFabric.features.CustomFeralItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = FirstPersonBase.class, remap = false)
public abstract class FirstPersonItemMixin {
    // 仅让原版手持物品层通过 FPM 的取消检查，身体和第三人称渲染仍由 FPM 管理。
    @ModifyReturnValue(method = "isEnabled", at = @At("RETURN"))
    private boolean ssc$allowVanillaItems(boolean enabled) {
        return enabled && !CustomFeralItemRenderer.isVanillaItemPass();
    }
}
