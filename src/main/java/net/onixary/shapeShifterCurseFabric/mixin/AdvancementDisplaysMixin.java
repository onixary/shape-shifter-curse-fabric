package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementDisplays;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(AdvancementDisplays.class)
public abstract class AdvancementDisplaysMixin {
    // 原版会预览两层。只调整未达成分支的预览，不影响已解锁节点及其祖先的显示。
    @ModifyExpressionValue(
            method = "shouldDisplay(Lnet/minecraft/advancement/Advancement;Lit/unimi/dsi/fastutil/Stack;Ljava/util/function/Predicate;Lnet/minecraft/advancement/AdvancementDisplays$ResultConsumer;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/advancement/AdvancementDisplays;shouldDisplay(Lit/unimi/dsi/fastutil/Stack;)Z"))
    private static boolean ssc$preview(boolean vanilla, @Local(argsOnly = true) Advancement advancement,
                                       @Local(argsOnly = true) Predicate<Advancement> completed) {
        var id = advancement.getId();
        if (!ShapeShifterCurseFabric.MOD_ID.equals(id.getNamespace())) return vanilla;
        var parent = advancement.getParent();
        if (parent == null || advancement.getDisplay() == null || advancement.getDisplay().isHidden()) return vanilla;
        return switch (id.getPath()) {
            // 物质嬗变挂在阅读时间下，但开启未知的篇章即可看到；两项鹿形态也一同展示。
            case "on_get_altar", "on_transform_sika_deer_3" ->
                    parent.getParent() != null && completed.test(parent.getParent());
            case "on_transform_sika_deer_0", "on_get_form_attuner", "on_get_catalyst_core",
                    "on_get_ripple_mirror", "on_get_morphscale_catalyst_core" -> completed.test(parent);
            default -> vanilla;
        };
    }
}
