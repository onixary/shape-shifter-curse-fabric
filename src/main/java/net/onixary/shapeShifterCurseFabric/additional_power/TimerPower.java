package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.apoli.power.factory.action.ActionFactory;
import io.github.apace100.apoli.power.factory.condition.ConditionFactory;
import io.github.apace100.apoli.util.Comparison;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class TimerPower extends Power {
    public final @Nullable Identifier timerID;
    public final int defaultTime;
    public final int timeAddPerTick;
    public final int maxTime;
    public final @Nullable ConditionFactory<Entity>.Instance tickCondition;
    public final @Nullable ConditionFactory<Entity>.Instance resetCondition;

    public int time = 0;

    public TimerPower(PowerType<?> type, LivingEntity entity, @Nullable Identifier timerID, int defaultTime, int timeAddPerTick, int maxTime, @Nullable ConditionFactory<Entity>.Instance tickCondition, @Nullable ConditionFactory<Entity>.Instance resetCondition) {
        super(type, entity);
        this.timerID = timerID;
        this.defaultTime = defaultTime;
        this.timeAddPerTick = timeAddPerTick;
        this.maxTime = maxTime;
        this.tickCondition = tickCondition;
        this.resetCondition = resetCondition;
        this.setTime(defaultTime);
        this.setTicking(true);
    }

    @Override
    public void tick() {
        if (entity.getWorld().isClient()) return;
        boolean tickNow = tickCondition == null || tickCondition.test(entity);
        boolean shouldReset;
        if (resetCondition != null) {
            shouldReset = resetCondition.test(entity);
        } else {
            shouldReset = !tickNow;
        }
        if (shouldReset) {
            resetTime();
            return;
        }
        if (tickNow) {
            setTime(time + timeAddPerTick);
        }
    }

    public int getTime() {
        return time;
    }

    public void setTime(int value) {
        if (value < 0) value = 0;
        if (maxTime > 0 && value > maxTime) value = maxTime;
        this.time = value;
    }

    public void resetTime() {
        setTime(defaultTime);
    }

    @Override
    public NbtElement toTag() {
        NbtCompound tag = new NbtCompound();
        tag.putInt("Time", time);
        return tag;
    }

    @Override
    public void fromTag(NbtElement nbt) {
        if (nbt instanceof NbtCompound) {
            this.time = ((NbtCompound) nbt).getInt("Time");
        }
    }

    public static @Nullable TimerPower getTimerPower(LivingEntity entity, Identifier timerID) {
        if (timerID == null) return null;
        List<TimerPower> powers = PowerHolderComponent.getPowers(entity, TimerPower.class);
        for (TimerPower p : powers) {
            if (timerID.equals(p.timerID)) return p;
        }
        return null;
    }

    public static int getTime(LivingEntity entity, Identifier timerID) {
        TimerPower p = getTimerPower(entity, timerID);
        return p == null ? -1 : p.getTime();
    }

    public static @Nullable TimerPower getTimerPower(Entity entity, SerializableData.Instance data) {
        if (!(entity instanceof LivingEntity living)) return null;
        PowerType<?> power = data.get("power");
        if (power != null) {
            Power timerPower = power.get(living);
            if (timerPower instanceof TimerPower timer) return timer;
            return null;
        }
        return getTimerPower(living, data.getId("timer_id"));
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(
                ShapeShifterCurseFabric.identifier("timer"),
                new SerializableData()
                        .add("timer_id", SerializableDataTypes.IDENTIFIER, null)
                        .add("default_time", SerializableDataTypes.INT, 0)
                        .add("time_add_per_tick", SerializableDataTypes.INT, 1)
                        .add("max_time", SerializableDataTypes.INT, 100)
                        .add("tick_condition", ApoliDataTypes.ENTITY_CONDITION, null)
                        .add("reset_condition", ApoliDataTypes.ENTITY_CONDITION, null),
                data -> (type, entity) -> new TimerPower(
                        type,
                        entity,
                        data.getId("timer_id"),
                        data.getInt("default_time"),
                        data.getInt("time_add_per_tick"),
                        data.getInt("max_time"),
                        data.get("tick_condition"),
                        data.get("reset_condition")
                )
        ).allowCondition();
    }

    public static void registerConditions(Consumer<ConditionFactory<Entity>> ConditionRegister) {
        ConditionRegister.accept(
                new ConditionFactory<>(
                        ShapeShifterCurseFabric.identifier("timer_comparison"),
                        new SerializableData()
                                .add("timer_id", SerializableDataTypes.IDENTIFIER, null)
                                .add("power", ApoliDataTypes.POWER_TYPE, null)
                                .add("comparison", ApoliDataTypes.COMPARISON, null)
                                .add("compare_to", SerializableDataTypes.INT, 0),
                        (data, entity) -> {
                            Comparison comparison = data.get("comparison");
                            if (comparison == null) return false;
                            TimerPower p = getTimerPower(entity, data);
                            if (p == null) return false;
                            return comparison.compare(p.getTime(), data.getInt("compare_to"));
                        }
                )
        );
    }

    public static void registerActions(Consumer<ActionFactory<Entity>> ActionRegister) {
        ActionRegister.accept(
                new ActionFactory<>(
                        ShapeShifterCurseFabric.identifier("timer_reset"),
                        new SerializableData()
                                .add("timer_id", SerializableDataTypes.IDENTIFIER, null)
                                .add("power", ApoliDataTypes.POWER_TYPE, null),
                        (data, entity) -> {
                            TimerPower p = getTimerPower(entity, data);
                            if (p != null) p.resetTime();
                        }
                )
        );
        ActionRegister.accept(
                new ActionFactory<>(
                        ShapeShifterCurseFabric.identifier("timer_set"),
                        new SerializableData()
                                .add("timer_id", SerializableDataTypes.IDENTIFIER, null)
                                .add("power", ApoliDataTypes.POWER_TYPE, null)
                                .add("value", SerializableDataTypes.INT),
                        (data, entity) -> {
                            TimerPower p = getTimerPower(entity, data);
                            if (p != null) p.setTime(data.getInt("value"));
                        }
                )
        );
    }
}