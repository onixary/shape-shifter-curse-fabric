package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.factory.action.ActionFactory;
import io.github.apace100.apoli.power.factory.condition.ConditionFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataType;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.SpawnHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.identifier;

public final class SpawnHostileMobNearbyAction {
    public static final String AMBUSH_WOLF_TAG = "ssc_ambush_wolf";
    private static final TypeFilter<Entity, MobEntity> MOBS = TypeFilter.instanceOf(MobEntity.class);

    // Used as TimerPower.tick_condition: a failed check resets elapsed time, not just the next roll.
    public static ConditionFactory<Entity> createConditionFactory() {
        return new ConditionFactory<>(identifier("can_spawn_hostile_nearby"), new SerializableData()
                .add("blocking_tag", SerializableDataTypes.ENTITY_TAG)
                .add("radius", SerializableDataTypes.DOUBLE), (data, actor) -> {
            if (!(actor instanceof ServerPlayerEntity player) || !player.isAlive()
                    || player.isCreative() || player.isSpectator()) return false;
            ServerWorld world = player.getServerWorld();
            if (world.getDifficulty() == Difficulty.PEACEFUL
                    || !world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) return false;

            double radius = data.getDouble("radius");
            TagKey<EntityType<?>> tag = data.get("blocking_tag");
            var found = new ArrayList<MobEntity>(1);
            world.collectEntitiesByType(MOBS, player.getBoundingBox().expand(radius),
                    mob -> mob.isAlive() && mob.getType().isIn(tag)
                            && !(mob instanceof TameableEntity tameable && tameable.isTamed())
                            && mob.squaredDistanceTo(player) <= radius * radius, found, 1);
            return found.isEmpty();
        });
    }

    public static ActionFactory<Entity> createFactory() {
        return new ActionFactory<>(identifier("spawn_hostile_mob_nearby"), new SerializableData()
                .add("timer_id", SerializableDataTypes.IDENTIFIER)
                .add("step_ticks", SerializableDataTypes.INT)
                .add("chance_per_step", SerializableDataTypes.DOUBLE)
                .add("entity_types", SerializableDataType.list(SerializableDataTypes.ENTITY_TYPE))
                .add("status_effects", SerializableDataTypes.STATUS_EFFECT_INSTANCES, List.of())
                .add("min_distance", SerializableDataTypes.DOUBLE, 10.0)
                .add("max_distance", SerializableDataTypes.DOUBLE, 20.0)
                .add("min_count", SerializableDataTypes.INT, 1)
                .add("max_count", SerializableDataTypes.INT, 1)
                .add("target_actor", SerializableDataTypes.BOOLEAN, true)
                .add("success_action", ApoliDataTypes.ENTITY_ACTION, null),
                SpawnHostileMobNearbyAction::execute);
    }

    private static void execute(SerializableData.Instance data, Entity actor) {
        if (!(actor instanceof ServerPlayerEntity player)) return;
        TimerPower timer = TimerPower.getTimerPower(player, data.getId("timer_id"));
        int step = data.getInt("step_ticks");
        if (timer == null || step <= 0 || timer.getTime() < step) return;
        // TimerPower.max_time caps the number of completed steps.
        double chance = (timer.getTime() / step) * data.getDouble("chance_per_step");
        var random = player.getRandom();
        if (random.nextDouble() >= chance) return;
        // A mob may have arrived this tick before the timer ticks (including another player's pack).
        if (timer.tickCondition != null && !timer.tickCondition.test(player)) {
            timer.resetTime();
            return;
        }

        List<EntityType<?>> types = data.get("entity_types");
        List<StatusEffectInstance> effects = data.get("status_effects");
        int minCount = data.getInt("min_count"), maxCount = data.getInt("max_count");
        double min = data.getDouble("min_distance"), max = data.getDouble("max_distance");
        if (types.isEmpty() || minCount < 1 || maxCount < minCount || min < 0 || max < min) return;
        int count = random.nextBetween(minCount, maxCount);
        boolean spawned = false;
        for (int i = 0; i < count; i++) {
            var type = types.get(random.nextInt(types.size()));
            if (spawn(player, type, min, max, data.getBoolean("target_actor"), effects)) spawned = true;
        }
        if (spawned) {
            timer.resetTime();
            Consumer<Entity> success = data.get("success_action");
            if (success != null) success.accept(player);
        }
    }

    private static boolean spawn(ServerPlayerEntity player, EntityType<?> type, double min, double max,
                                 boolean targetActor, List<StatusEffectInstance> effects) {
        ServerWorld world = player.getServerWorld();
        if (!(type.create(world) instanceof MobEntity mob) || (targetActor && !mob.canTarget(player))) return false;
        var random = player.getRandom();
        // Search near the player's elevation rather than the heightmap, including inside caves.
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = min + random.nextDouble() * (max - min);
            BlockPos column = BlockPos.ofFloored(player.getX() + Math.cos(angle) * radius,
                    player.getY(), player.getZ() + Math.sin(angle) * radius);
            if (!world.isChunkLoaded(column)) continue;
            for (BlockPos pos : BlockPos.iterateOutwards(column, 0, 6, 0)) {
                Vec3d feet = Vec3d.ofBottomCenter(pos);
                double distance = player.squaredDistanceTo(feet);
                if (distance < min * min || distance > max * max || !world.isInBuildLimit(pos)) continue;
                BlockPos floor = pos.down();
                if (!world.getBlockState(floor).isSideSolidFullSquare(world, floor, Direction.UP)
                        || !SpawnHelper.canSpawn(SpawnRestriction.Location.ON_GROUND, world, pos, type)) continue;
                mob.refreshPositionAndAngles(feet.x, feet.y, feet.z, random.nextFloat() * 360, 0);
                if (!world.isSpaceEmpty(mob, mob.getBoundingBox()) || !mob.canSee(player)
                        || !world.getOtherEntities(mob, mob.getBoundingBox(), Entity::isAlive).isEmpty()) continue;

                mob.initialize(world, world.getLocalDifficulty(pos), SpawnReason.EVENT, null, null);
                // Vanilla saves command tags even after the target and the initial anger are gone.
                if (mob instanceof WolfEntity) mob.addCommandTag(AMBUSH_WOLF_TAG);
                for (StatusEffectInstance effect : effects) {
                    mob.addStatusEffect(new StatusEffectInstance(effect));
                }
                if (targetActor) {
                    mob.setTarget(player);
                    if (mob instanceof Angerable angry) {
                        angry.setAngryAt(player.getUuid());
                        angry.chooseRandomAngerTime();
                    }
                }
                return world.spawnEntity(mob);
            }
        }
        return false;
    }
}
