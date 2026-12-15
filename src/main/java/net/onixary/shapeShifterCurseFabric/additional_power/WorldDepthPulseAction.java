package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.factory.action.ActionFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.networking.ModPackets;
import net.onixary.shapeShifterCurseFabric.screen_effect.WorldDepthPulse;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class WorldDepthPulseAction {
    private static final Map<ServerPlayerEntity, Sweep> sweeps = new HashMap<>();

    public static void register() {
        AdditionalEntityActions.registerAction(createFactory());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (sweeps.isEmpty()) return;
            // An action may start a new pulse, including one for the same caster.
            for (Sweep sweep : List.copyOf(sweeps.values())) {
                if (!sweep.tick()) sweeps.remove(sweep.owner, sweep);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> sweeps.clear());
    }

    public static ActionFactory<Entity> createFactory() {
        return new ActionFactory<>(ShapeShifterCurseFabric.identifier("world_depth_pulse"),
                new SerializableData().add("shader", SerializableDataTypes.IDENTIFIER)
                        .add("duration", SerializableDataTypes.INT)
                        .add("range", SerializableDataTypes.FLOAT)
                        .add("bientity_condition", ApoliDataTypes.BIENTITY_CONDITION, null)
                        .add("bientity_action", ApoliDataTypes.BIENTITY_ACTION, null),
                WorldDepthPulseAction::start);
    }

    private static void start(SerializableData.Instance data, Entity entity) {
        int ticks = data.getInt("duration");
        float range = data.getFloat("range");
        if (ticks <= 0 || range <= 0 || !Float.isFinite(range)) return;
        Identifier shader = data.getId("shader");
        Consumer<Pair<Entity, Entity>> action = data.get("bientity_action");
        // active_self runs on both sides. Visual-only pulses keep the original local path.
        if (entity.getWorld().isClient) {
            if (action == null) WorldDepthPulse.start(entity, shader, ticks, range);
            return;
        }
        if (!(entity instanceof ServerPlayerEntity owner)) return;
        sweeps.remove(owner);
        if (action == null) return;

        // Send the ring and its subsequent hits from the same side, with one fixed origin.
        Vec3d origin = owner.getPos();
        var buf = PacketByteBufs.create();
        buf.writeIdentifier(shader);
        buf.writeDouble(origin.x).writeDouble(origin.y).writeDouble(origin.z);
        buf.writeVarInt(ticks);
        buf.writeFloat(range);
        ServerPlayNetworking.send(owner, ModPackets.START_WORLD_DEPTH_PULSE, buf);

        ServerWorld world = owner.getServerWorld();
        long start = world.getTime();
        double speed = (double) range / ticks;
        Predicate<Pair<Entity, Entity>> condition = data.get("bientity_condition");
        var arrivals = new TreeMap<Long, List<UUID>>();
        // Snapshot distances once. Movement after casting must not change the reveal order.
        Box area = new Box(origin, origin).expand(range + 1.0e-6);
        for (Entity target : world.getOtherEntities(owner, area, e -> e.isAlive() && !e.isSpectator())) {
            double distance = origin.distanceTo(target.getPos());
            if (distance > range || (condition != null && !condition.test(new Pair<>(owner, target)))) continue;
            long delay = Math.min(ticks, (long) Math.ceil(distance / speed));
            arrivals.computeIfAbsent(start + delay, t -> new ArrayList<>()).add(target.getUuid());
        }
        if (!arrivals.isEmpty()) sweeps.put(owner, new Sweep(owner, world, arrivals, action));
    }

    private record Sweep(ServerPlayerEntity owner, ServerWorld world, NavigableMap<Long, List<UUID>> arrivals,
                         Consumer<Pair<Entity, Entity>> action) {
        boolean tick() {
            if (!active()) return false;
            while (!arrivals.isEmpty() && arrivals.firstKey() <= world.getTime()) {
                for (UUID id : arrivals.pollFirstEntry().getValue()) {
                    if (!active()) return false;
                    Entity target = world.getEntity(id);
                    if (target != null && target.isAlive() && !target.isSpectator()) {
                        action.accept(new Pair<>(owner, target));
                    }
                }
            }
            return !arrivals.isEmpty();
        }

        private boolean active() {
            return sweeps.get(owner) == this && owner.getWorld() == world && owner.isAlive() && !owner.isRemoved();
        }
    }
}
