package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.NightVisionPower;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtElement;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

/** Sample conditions on server ticks, not on each lightmap render. */
public final class DelayedNightVisionPower extends NightVisionPower {
    private final int delay;
    private boolean active;
    // Like DelayAttributePower, apply the initial surroundings immediately.
    private int remainingTicks;

    private DelayedNightVisionPower(PowerType<?> type, LivingEntity entity, float strength, int delay) {
        super(type, entity, strength);
        this.delay = delay;
        setTicking(true);
    }

    @Override
    public void tick() {
        boolean desired = super.isActive();
        if (desired == active) {
            remainingTicks = delay;
        } else if (--remainingTicks <= 0) {
            active = desired;
            remainingTicks = delay;
            PowerHolderComponent.syncPower(entity, type);
        }
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public NbtElement toTag() {
        return NbtByte.of(active);
    }

    @Override
    public void fromTag(NbtElement tag) {
        // The original apoli:night_vision power saved an empty compound.
        active = tag instanceof NbtByte value && value.byteValue() != 0;
        remainingTicks = 0;
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(ShapeShifterCurseFabric.identifier("delayed_night_vision"),
                new SerializableData()
                        .add("strength", SerializableDataTypes.FLOAT, 1.0F)
                        .add("delay", SerializableDataTypes.INT, 0),
                data -> (type, entity) -> new DelayedNightVisionPower(type, entity,
                        data.getFloat("strength"), data.getInt("delay"))).allowCondition();
    }
}
