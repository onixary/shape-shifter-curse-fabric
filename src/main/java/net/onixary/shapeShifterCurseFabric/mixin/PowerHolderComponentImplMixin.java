package net.onixary.shapeShifterCurseFabric.mixin;

import io.github.apace100.apoli.component.PowerHolderComponentImpl;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.util.util.Clearable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = PowerHolderComponentImpl.class, remap = false)
public class PowerHolderComponentImplMixin implements Clearable {
    @Shadow
    @Final
    private ConcurrentHashMap<PowerType<?>, Power> powers;

    @Shadow
    @Final
    private ConcurrentHashMap<PowerType<?>, List<Identifier>> powerSources;

    @Override
    public void shape_shifter_curse_fabric$clear() {
        this.powers.clear();
        this.powerSources.clear();
    }
}
