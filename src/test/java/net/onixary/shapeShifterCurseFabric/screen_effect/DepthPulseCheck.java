package net.onixary.shapeShifterCurseFabric.screen_effect;

import com.google.gson.JsonParser;
import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.ActionOverTimePower;
import io.github.apace100.apoli.power.CooldownPower;
import io.github.apace100.apoli.power.PowerTypeRegistry;
import io.github.apace100.apoli.power.TogglePower;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.Vec3d;
import net.onixary.shapeShifterCurseFabric.networking.ModPackets;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.identifier;

public class DepthPulseCheck {
    private record Reveal(UUID target, long delay, int slots, int ticks) {}

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void deerScanDelaysEachTarget(TestContext c) {
        var world = c.getWorld();
        var player = c.createMockCreativeServerPlayerInWorld();
        var origin = c.getAbsolute(new Vec3d(4.5, 96, 4.5));
        player.setPosition(origin);
        var near = c.spawnEntity(EntityType.COW, 4, 96, 4);
        var wolf = c.spawnEntity(EntityType.WOLF, 4, 96, 4);
        var far = c.spawnEntity(EntityType.COW, 4, 96, 4);
        var edge = c.spawnEntity(EntityType.PIG, 4, 96, 4);
        var outside = c.spawnEntity(EntityType.PIG, 4, 96, 4);
        var removed = c.spawnEntity(EntityType.SHEEP, 4, 96, 4);
        near.setPosition(origin.add(6, 0, 0));
        wolf.setPosition(origin.add(9, 0, 0));
        wolf.setNoGravity(true);
        wolf.setAiDisabled(true);
        far.setPosition(origin.add(0, 12, 0));
        edge.setPosition(origin.add(0, 0, 24));
        outside.setPosition(origin.add(18, 0, 18));
        removed.setPosition(origin.add(3, 0, 0));
        long start = world.getTime();
        var hits = new ArrayList<Reveal>();
        var pulses = new ArrayList<Vec3d>();
        var originalHandler = player.networkHandler;
        player.networkHandler = new ServerPlayNetworkHandler(world.getServer(),
                new ClientConnection(NetworkSide.SERVERBOUND), player) {
            @Override public void sendPacket(Packet<?> packet) {
                if (!(packet instanceof CustomPayloadS2CPacket payload)) return;
                if (payload.getChannel().equals(ModPackets.START_WORLD_DEPTH_PULSE)) {
                    var buf = payload.getData();
                    if (!buf.readIdentifier().equals(identifier("depth_scan"))) return;
                    var pos = new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
                    if (buf.readVarInt() == 32 && buf.readFloat() == 24) pulses.add(pos);
                } else if (payload.getChannel().equals(ModPackets.SHOW_TARGET_ENTITY_MARKER)) {
                    var buf = payload.getData();
                    hits.add(new Reveal(buf.readUuid(), world.getTime() - start, buf.readUnsignedShort(), buf.readVarInt()));
                } else if (payload.getChannel().equals(ModPackets.SHOW_ENTITY_MARKER)) {
                    var buf = payload.getData();
                    hits.add(new Reveal(null, world.getTime() - start, buf.readVarInt(), buf.readVarInt()));
                }
            }
        };
        ApoliDataTypes.ENTITY_ACTION.read(JsonParser.parseString("""
                {"type":"shape-shifter-curse:show_entity_marker","slot":1,"ticks":17}
                """)).accept(player);
        c.assertTrue(hits.equals(List.of(new Reveal(null, 0, 1, 17))), "Standalone markers send their configured ticks");
        hits.clear();
        String power = "form_sika_deer_3_depth_scan";
        var holder = PowerHolderComponent.KEY.get(player);
        holder.addPower(PowerTypeRegistry.get(identifier(power)), identifier("deer_test"));
        var toggle = (TogglePower) holder.getPower(PowerTypeRegistry.get(identifier(power + "_toggle")));
        var timer = (CooldownPower) holder.getPower(PowerTypeRegistry.get(identifier(power + "_timer")));
        var scan = (ActionOverTimePower) holder.getPower(PowerTypeRegistry.get(identifier(power + "_scan")));
        c.assertTrue(toggle.getKey().key.equals("key.shape-shifter-curse.active_skill_1") && !toggle.getKey().continuous,
                "Ability key 1 toggles the scan once per press");
        scan.tick(); // Initialise the interval while the toggle is off.
        scan.tick();
        c.assertTrue(!toggle.isActive() && pulses.isEmpty(), "Scan starts off");
        toggle.onUse();
        scan.tick();
        c.assertTrue(pulses.equals(List.of(origin)) && hits.isEmpty() && timer.getRemainingTicks() == 60,
                "Enabling sends one ring, starts the 60-tick timer and reveals no targets immediately");
        removed.discard();
        near.setPosition(origin.add(20, 0, 0));
        far.setPosition(origin.add(1, 0, 0));
        outside.setPosition(origin.add(2, 0, 0));
        player.setPosition(origin.add(0, 0, 6));
        c.waitAndRun(33, () -> {
            try {
                var expected = List.of(new Reveal(near.getUuid(), 8, 3, 60),
                        new Reveal(wolf.getUuid(), 12, 3, 60),
                        new Reveal(far.getUuid(), 16, 3, 60), new Reveal(edge.getUuid(), 32, 3, 60));
                c.assertTrue(hits.equals(expected), "Expected one reveal per initial distance, got " + hits);
                c.assertTrue(!wolf.hasStatusEffect(StatusEffects.GLOWING), "Scanning a wolf must not apply the glowing effect");

                timer.modify(1 - timer.getRemainingTicks());
                scan.tick();
                c.assertTrue(pulses.size() == 1, "No second ring before tick 60");
                timer.modify(-1);
                scan.tick();
                c.assertTrue(pulses.equals(List.of(origin, player.getPos())) && timer.getRemainingTicks() == 60,
                        "Scan repeats from the new position and restarts its timer");
                toggle.onUse();
                scan.tick();
                toggle.onUse();
                scan.tick();
                c.assertTrue(pulses.size() == 3, "Re-enabling scans immediately even during the previous timer");
                toggle.onUse();
                scan.tick();
                timer.modify(-60);
                scan.tick();
                c.assertTrue(pulses.size() == 3, "Disabling stops further scans even when the timer expires");
            } finally {
                player.networkHandler = originalHandler;
                player.discard();
                near.discard();
                wolf.discard();
                far.discard();
                edge.discard();
                outside.discard();
            }
            c.complete();
        });
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void recastReplacesPendingActions(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var origin = c.getAbsolute(new Vec3d(4.5, 144, 4.5));
        player.setPosition(origin);
        var pig = c.spawnEntity(EntityType.PIG, 4, 144, 4);
        pig.setNoGravity(true);
        pig.setAiDisabled(true);
        var pulse = ApoliDataTypes.ENTITY_ACTION.read(JsonParser.parseString("""
                {
                  "type":"shape-shifter-curse:world_depth_pulse",
                  "shader":"shape-shifter-curse:depth_scan", "duration":32, "range":24,
                  "bientity_action":{"type":"apoli:and","actions":[
                    {"type":"shape-shifter-curse:show_entity_marker","slot":2,"ticks":60},
                    {"type":"apoli:target_action","action":{"type":"apoli:apply_effect",
                      "effect":{"effect":"minecraft:slowness","duration":40,"amplifier":0}}}
                  ]}
                }
                """));
        pig.setPosition(origin.add(1, 0, 0));
        pulse.accept(player);
        pig.setPosition(origin.add(2.5, 0, 0));
        pulse.accept(player);
        c.waitAndRun(3, () -> c.assertTrue(!pig.hasStatusEffect(StatusEffects.SLOWNESS),
                "Recasting cancels the old 2-tick arrival; 2.5 blocks must round up to 4 ticks"));
        c.waitAndRun(5, () -> {
            c.assertTrue(pig.hasStatusEffect(StatusEffects.SLOWNESS) && !player.hasStatusEffect(StatusEffects.SLOWNESS),
                    "A custom target action runs on the scanned entity, not the caster");
            pig.discard();
            player.discard();
            c.complete();
        });
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void markerTicksArePerEntity(TestContext c) {
        var markers = new EntityMarkerState();
        var a = UUID.randomUUID();
        var b = UUID.randomUUID();
        markers.showTarget(a, 3, 60);
        c.assertTrue(markers.matches(a, 2) == 2 && markers.matches(b, 2) == 0 && markers.matches(a, 4) == 0,
                "Only the selected entity and matching palette slots can light up");
        for (int i = 0; i < 59; i++) markers.tick();
        markers.showTarget(b, 2, 60);
        markers.show(1, 2);
        for (int frame = 0; frame < 120; frame++) {
            c.assertTrue(markers.matches(a, 3) == 3, "Rendering repeatedly cannot consume the last tick");
        }
        markers.tick();
        c.assertTrue(markers.matches(a, 3) == 1 && markers.matches(b, 3) == 3, "Global and per-target times are independent");
        markers.tick();
        c.assertTrue(markers.matches(a, 3) == 0 && markers.matches(b, 3) == 2, "Late reveal keeps its own time");
        for (int i = 0; i < 58; i++) markers.tick();
        c.assertTrue(!markers.active(), "Timers expire even with no renders between ticks");
        markers.show(1, 20);
        markers.showTarget(a, 2, 20);
        markers.clear();
        c.assertTrue(!markers.active(), "World change clears all reveals");
        c.complete();
    }
}
