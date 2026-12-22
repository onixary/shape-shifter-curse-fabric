package net.onixary.shapeShifterCurseFabric.player_animation.v3;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.world.GameMode;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimFSM.InAirFSM;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_SikaDeer3;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;

public class FlightAnimationCheck {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void leavingFlightRestoresFeralJump(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        try {
            var component = PlayerFormComponent.COMPONENT.get(player);
            var data = new AnimSystem.AnimSystemData(player);
            data.playerForm = RegPlayerForms.SIKA_DEER_3;
            data.IsOnGround = false;
            var air = new InAirFSM();

            player.changeGameMode(GameMode.CREATIVE);
            var request = new PlayerAbilities();
            request.flying = true;
            player.networkHandler.onUpdatePlayerAbilities(new UpdatePlayerAbilitiesC2SPacket(request));
            data.isFlying = AnimSystem.isFlyingForAnimation(player, false);
            c.assertTrue(component.isFlying && air.getStateID(player, data).equals(AnimRegistries.ANIM_STATE_FLYING),
                    "Observers see creative flight after a client toggle");

            player.changeGameMode(GameMode.SURVIVAL);
            c.assertTrue(!component.isFlying, "Server-side mode change clears flight without another client packet");
            player.jump();
            data.fakeVelocity = player.getVelocity();
            data.isFlying = AnimSystem.isFlyingForAnimation(player, false);
            var state = air.getStateID(player, data);
            c.assertTrue(state.equals(AnimRegistries.ANIM_STATE_JUMP)
                            && data.playerForm.getAnimStateController(player, data, state) == Form_SikaDeer3.JUMP_CONTROLLER,
                    "The next jump uses the deer jump animation");

            player.changeGameMode(GameMode.SPECTATOR);
            // Mirror the client's locked-flight update when spectator mode grants permission only.
            player.networkHandler.onUpdatePlayerAbilities(new UpdatePlayerAbilitiesC2SPacket(request));
            c.assertTrue(AnimSystem.isFlyingForAnimation(player, false), "Observers see spectator flight");
            player.changeGameMode(GameMode.SURVIVAL);
            c.assertTrue(!component.isFlying, "Leaving spectator mode clears flight");

            player.startFallFlying();
            data.isFlying = AnimSystem.isFlyingForAnimation(player, false);
            c.assertTrue(air.getStateID(player, data).equals(AnimRegistries.ANIM_STATE_FALL_FLYING),
                    "Elytra gliding remains independent of creative flight");
        } finally {
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void localAndRemoteFlightUseDifferentSources(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        try {
            for (boolean flying : new boolean[]{false, true}) {
                player.getAbilities().flying = flying;
                PlayerFormComponent.COMPONENT.get(player).isFlying = !flying;
                c.assertTrue(AnimSystem.isFlyingForAnimation(player, true) == flying,
                        "Local animation follows vanilla abilities even with a stale sync");
                c.assertTrue(AnimSystem.isFlyingForAnimation(player, false) == !flying,
                        "Remote animation follows the synced component, not local abilities");
            }
        } finally {
            player.discard();
        }
        c.complete();
    }
}
