package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.apoli.power.factory.action.ActionFactory;
import io.github.apace100.apoli.power.factory.condition.ConditionFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Pair;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class SelfTargetScanPower extends Power {
    public final ConditionFactory<LivingEntity>.Instance entityPredicate;
    public final int scanInterval;
    public final int scanRange;
    public final ActionFactory<Pair<Entity, Entity>>.Instance ifIsTarget;

    private int tickCounter = 0;

    public SelfTargetScanPower(PowerType<?> type, LivingEntity entity, ConditionFactory<LivingEntity>.Instance entityPredicate, int scanInterval, int scanRange, ActionFactory<Pair<Entity, Entity>>.Instance ifIsTarget) {
        super(type, entity);
        this.entityPredicate = entityPredicate;
        this.scanInterval = scanInterval;
        this.scanRange = scanRange;
        this.ifIsTarget = ifIsTarget;
        this.setTicking(false);
    }

    @Override
    public void tick() {
        if (entity.getWorld().isClient()) return;
        if (!entity.isAlive()) return;
        if (++tickCounter < scanInterval) return;
        tickCounter = 0;
        World world = entity.getWorld();
        Box box = entity.getBoundingBox().expand(scanRange);
        List<MobEntity> entities = world.getEntitiesByClass(MobEntity.class, box, e -> entityPredicate == null || entityPredicate.test(e));
        for (MobEntity areaEntity : entities) {
            if (ifIsTarget != null && areaEntity.getTarget() == entity) {
                ifIsTarget.accept(new Pair<>(entity, areaEntity));
            }
        }
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(
                ShapeShifterCurseFabric.identifier("self_target_scan"),
                new SerializableData()
                        .add("entity_predicate", ApoliDataTypes.ENTITY_CONDITION, null)
                        .add("scan_interval", SerializableDataTypes.INT, 20)
                        .add("scan_range", SerializableDataTypes.INT, 8)
                        .add("if_is_target", ApoliDataTypes.BIENTITY_ACTION, null),
                data -> (powerType, livingEntity) -> new SelfTargetScanPower(
                        powerType,
                        livingEntity,
                        data.get("entity_predicate"),
                        data.getInt("scan_interval"),
                        data.getInt("scan_range"),
                        data.get("if_is_target")
                )
        ).allowCondition();
    }
}