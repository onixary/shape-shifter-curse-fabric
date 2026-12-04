package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.LivingEntity;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

public class HostilePolarBearPower extends Power {
    public final double range;

    public HostilePolarBearPower(PowerType<?> type, LivingEntity entity, double range) {
        super(type, entity);
        this.range = range;
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(
                ShapeShifterCurseFabric.identifier("hostile_polar_bear"),
                new SerializableData()
                        .add("range", SerializableDataTypes.DOUBLE, 8.0d),
                data -> (type, entity) -> new HostilePolarBearPower(type, entity, data.getDouble("range"))
        ).allowCondition();
    }
}
