package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.ValueModifyingPower;
import io.github.apace100.apoli.power.factory.PowerFactory;
import net.minecraft.entity.LivingEntity;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

public class ProjectileDivergenceModifyPower extends ValueModifyingPower {
    public ProjectileDivergenceModifyPower(PowerType<?> type, LivingEntity entity) {
        super(type, entity);
    }

    public static PowerFactory<?> createFactory() {
        return ValueModifyingPower.createValueModifyingFactory(ProjectileDivergenceModifyPower::new, ShapeShifterCurseFabric.identifier("projectile_divergence_modify"));
    }
}
