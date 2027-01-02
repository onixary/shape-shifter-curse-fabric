package net.onixary.shapeShifterCurseFabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.onixary.shapeShifterCurseFabric.util.CustomEdibleUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public abstract class CustomEdibleBlockItemMixin {
    @ModifyReturnValue(method = "useOnBlock", at = @At("RETURN"))
    private ActionResult ssc$eatAfterFailedPlacement(ActionResult original, ItemUsageContext context) {
        var stack = context.getStack();
        var player = context.getPlayer();
        if (original != ActionResult.FAIL || player == null || stack.isFood()
                || CustomEdibleUtils.getPowerFoodComponent(player, stack) == null) {
            return original;
        }
        // 走 ItemStack.use，保留低勇气等禁止使用物品的能力。和原版可食用方块一样，吃完才记一次统计。
        var result = stack.use(context.getWorld(), player, context.getHand()).getResult();
        return result == ActionResult.CONSUME ? ActionResult.CONSUME_PARTIAL : result;
    }
}
