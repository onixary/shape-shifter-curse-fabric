package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.power.factory.action.ActionFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.networking.ModPackets;

import java.util.List;

public final class EntityMarkerAction {
    public static final int MAX_SLOT = 16;

    public static ActionFactory<Entity> createFactory() {
        return new ActionFactory<>(ShapeShifterCurseFabric.identifier("show_entity_marker"),
                new SerializableData().add("slot", SerializableDataTypes.INT).add("ticks", SerializableDataTypes.INT),
                (data, entity) -> {
                    if (!(entity instanceof ServerPlayerEntity player)) return;
                    int slot = data.getInt("slot"), ticks = data.getInt("ticks");
                    if (slot < 1 || slot > MAX_SLOT || ticks <= 0) return;
                    var buf = PacketByteBufs.create();
                    buf.writeVarInt(slot);
                    buf.writeVarInt(ticks);
                    ServerPlayNetworking.send(player, ModPackets.SHOW_ENTITY_MARKER, buf);
                });
    }

    /** The actor sees only this target. Slot membership is still decided by the actor's resource pack. */
    public static ActionFactory<Pair<Entity, Entity>> createBIFactory() {
        return new ActionFactory<>(ShapeShifterCurseFabric.identifier("show_entity_marker"),
                new SerializableData().add("slot", SerializableDataTypes.INTS).add("ticks", SerializableDataTypes.INT),
                (data, pair) -> {
                    if (!(pair.getLeft() instanceof ServerPlayerEntity player)) return;
                    Entity target = pair.getRight();
                    if (target == null || target.getWorld() != player.getWorld()) return;
                    int ticks = data.getInt("ticks");
                    int mask = 0;
                    List<Integer> slots = data.get("slot");
                    for (int slot : slots) {
                        if (slot >= 1 && slot <= MAX_SLOT) mask |= 1 << (slot - 1);
                    }
                    if (mask == 0 || ticks <= 0) return;
                    var buf = PacketByteBufs.create();
                    buf.writeUuid(target.getUuid());
                    buf.writeShort(mask);
                    buf.writeVarInt(ticks);
                    ServerPlayNetworking.send(player, ModPackets.SHOW_TARGET_ENTITY_MARKER, buf);
                });
    }
}
