package net.onixary.shapeShifterCurseFabric.mixin;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.component.PowerHolderComponentImpl;
import net.minecraft.item.FoodComponent;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.additional_power.CustomEdiblePower;
import net.onixary.shapeShifterCurseFabric.util.CustomEdibleUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = PowerHolderComponentImpl.class, remap = false)
public abstract class CustomEdiblePowerHolderMixin implements CustomEdibleUtils.Cache {
    @Unique
    private Map<Identifier, FoodComponent> ssc$edibles;

    @Override
    public Map<Identifier, FoodComponent> ssc$customEdibles() {
        if (ssc$edibles == null) {
            ssc$edibles = new HashMap<>();
            for (var power : ((PowerHolderComponent) (Object) this).getPowers(CustomEdiblePower.class)) {
                for (var item : power.getItemIdList()) {
                    ssc$edibles.put(item, power.getFoodComponent());
                }
            }
        }
        return ssc$edibles;
    }

    @Override
    public void ssc$invalidateCustomEdibles() {
        ssc$edibles = null;
    }

    // Apoli 客户端整包同步会替换所有 power，但不调用 onAdded / onRemoved。
    @Inject(method = "fromTag", at = @At("RETURN"))
    private void ssc$onPowersLoaded(CallbackInfo ci) {
        ssc$invalidateCustomEdibles();
    }
}
