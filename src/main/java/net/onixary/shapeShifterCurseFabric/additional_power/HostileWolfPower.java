package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.LivingEntity;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

public class HostileWolfPower extends Power {
    public final double range;

    public HostileWolfPower(PowerType<?> type, LivingEntity entity, double range) {
        super(type, entity);
        this.range = range;
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(
                ShapeShifterCurseFabric.identifier("hostile_wolf"),
                new SerializableData()
                        .add("range", SerializableDataTypes.DOUBLE, 8.0d),
                data -> (type, entity) -> new HostileWolfPower(type, entity, data.getDouble("range"))
        ).allowCondition();
    }
}
