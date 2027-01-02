package net.onixary.shapeShifterCurseFabric.additional_power;

import com.google.gson.JsonParser;
import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.ActiveCooldownPower;
import io.github.apace100.apoli.power.CooldownPower;
import io.github.apace100.apoli.power.NightVisionPower;
import io.github.apace100.apoli.power.PowerTypeRegistry;
import io.github.apace100.apoli.power.VariableIntPower;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import io.github.apace100.apoli.power.ActionOverTimePower;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Saddleable;
import net.minecraft.entity.ai.TargetPredicate;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.TrackOwnerAttackerGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer.TransformativeDeerEntity;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;
import net.onixary.shapeShifterCurseFabric.mana.ManaRegistries;
import net.onixary.shapeShifterCurseFabric.mana.ManaUtils;
import net.onixary.shapeShifterCurseFabric.minion.MinionRegister;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimRegistries;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimRegistry;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.IPlayerAnimController;
import net.onixary.shapeShifterCurseFabric.player_form.DynamicForm;
import net.onixary.shapeShifterCurseFabric.player_form.NormalForm;
import net.onixary.shapeShifterCurseFabric.player_form.NormalGroup;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_SikaDeer3;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import net.onixary.shapeShifterCurseFabric.status_effects.RegTStatusEffect;
import virtuoel.pehkui.api.ScaleTypes;

import java.util.List;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.T_DEER;
import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.identifier;

public class SikaDeerCheck {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void deerStagesShareCommissionCredit(TestContext c) {
        var credit = Text.translatableWithFallback("codex.form_group.shape-shifter-curse.sika_deer_form.commission", "");
        c.assertTrue(RegPlayerForms.SIKA_DEER_FORM.isCommisionForm(), "The sika deer group is commissioned");
        for (var form : List.of(RegPlayerForms.SIKA_DEER_0, RegPlayerForms.SIKA_DEER_1,
                RegPlayerForms.SIKA_DEER_2, RegPlayerForms.SIKA_DEER_3)) {
            c.assertTrue(form.getFormGroup() == RegPlayerForms.SIKA_DEER_FORM && credit.equals(form.getCommissionText()),
                    "Expected the shared sika deer credit for " + form.getFormID());
        }
        var ordinary = new NormalForm(identifier("commission_test_form"));
        c.assertTrue(Text.empty().equals(ordinary.getCommissionText()), "Ungrouped forms have no commission credit");
        var group = new NormalGroup(identifier("commission_test_group")).registerForm(1, 1, ordinary);
        c.assertTrue(!group.isCommisionForm() && Text.empty().equals(ordinary.getCommissionText()),
                "A new group has no commission credit by default");
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void spiritIgnoresCombatButAllowsCleanup(TestContext c) {
        var deer = c.spawnEntity(T_DEER, new BlockPos(2, 1, 2));
        var wolf = c.spawnEntity(EntityType.WOLF, new BlockPos(3, 1, 2));
        var player = c.createMockCreativeServerPlayerInWorld();
        try {
            var sources = deer.getDamageSources();
            c.assertTrue(!deer.isAttackable() && !deer.damage(sources.mobAttack(wolf), 30)
                    && !deer.damage(sources.playerAttack(player), 30) && !deer.damage(sources.lava(), 30)
                    && deer.getHealth() == deer.getMaxHealth(), "Combat and environmental damage must fail");
            c.assertTrue(!wolf.canTarget(deer) && !TargetPredicate.createAttackable().test(wolf, deer),
                    "Combat AI skips the spirit");
            c.assertTrue(deer.isPushable(), "Physical pushes are independent of combat targeting");
            c.assertTrue(!deer.isInvulnerableTo(sources.outOfWorld()), "Void cleanup remains available");
            // TestContext.spawnEntity marks mobs persistent, so create a wild spirit directly.
            player.changeGameMode(GameMode.SURVIVAL);
            var edge = T_DEER.create(c.getWorld());
            edge.setPosition(player.getPos().add(0, 160, 0));
            edge.checkDespawn();
            c.assertTrue(!edge.isRemoved(), "A newly loaded spirit survives at the simulation edge");
            edge.age = 120 * 20;
            edge.checkDespawn();
            c.assertTrue(edge.isRemoved(), "Normal distance cleanup resumes after two minutes");
            var wild = T_DEER.create(c.getWorld());
            wild.setPosition(player.getPos().add(0, 500, 0));
            wild.checkDespawn();
            c.assertTrue(wild.isRemoved(), "A distant wild spirit despawns");
            deer.setPosition(wild.getPos());
            deer.checkDespawn();
            c.assertTrue(!deer.isRemoved(), "Persistent spirits stay");
            deer.kill();
            c.assertTrue(!deer.isAlive(), "The /kill damage source still kills the spirit");
        } finally {
            deer.discard();
            wolf.discard();
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void spiritResonanceIsOncePerPlayer(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var deer = c.spawnEntity(T_DEER, new BlockPos(2, 1, 2));
        deer.setAiDisabled(true);
        deer.setNoGravity(true);
        var hints = new java.util.ArrayList<GameMessageS2CPacket>();
        var original = player.networkHandler;
        player.networkHandler = new ServerPlayNetworkHandler(c.getWorld().getServer(),
                new ClientConnection(NetworkSide.SERVERBOUND), player) {
            @Override public void sendPacket(Packet<?> packet, PacketCallbacks callbacks) {
                if (packet instanceof GameMessageS2CPacket msg && !msg.overlay()
                        && msg.content().getContent() instanceof TranslatableTextContent text
                        && text.getKey().equals("info.shape-shifter-curse.deer_resonance")) hints.add(msg);
            }
        };
        try {
            player.setPosition(deer.getPos().add(1.5, 0, 0));
            FormUtils.setForm(player, RegPlayerForms.SIKA_DEER_2);
            deer.tick();
            player.interact(deer, Hand.MAIN_HAND);
            c.assertTrue(hints.isEmpty() && !player.hasStatusEffect(RegTStatusEffect.TO_SIKA_DEER_0_EFFECT),
                    "Other forms neither hear the hint nor receive the effect");
            FormUtils.setForm(player, RegPlayerForms.ORIGINAL_SHIFTER);
            player.setPosition(deer.getPos().add(4.01, 0, 0));
            deer.tick();
            c.assertTrue(hints.isEmpty(), "No hint beyond four blocks");
            player.setPosition(deer.getPos().add(4, 0, 0));
            deer.tick();
            deer.tick();
            c.assertTrue(hints.size() == 1 && !player.hasStatusEffect(RegTStatusEffect.TO_SIKA_DEER_0_EFFECT),
                    "Entering the four-block radius sends a single chat hint, not an effect");
            var data = new NbtCompound();
            PlayerFormComponent.COMPONENT.get(player).writeToNbt(data);
            var restored = new PlayerFormComponent(player);
            restored.readFromNbt(data);
            c.assertTrue(restored.seenDeerResonance, "The hint survives save/load");
            player.setPosition(deer.getPos().add(6, 0, 0));
            deer.tick();
            player.setPosition(deer.getPos().add(2, 0, 0));
            deer.tick();
            c.assertTrue(hints.size() == 1, "Re-entering does not repeat the hint");
        } finally {
            player.networkHandler = original;
            player.discard();
            deer.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void spiritOnlyInterceptsInteractionRays(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var deer = c.spawnEntity(T_DEER, new Vec3d(2, 1, 2));
        var cow = c.spawnEntity(EntityType.COW, new Vec3d(3.5, 1, 2));
        var arrow = new ArrowEntity(c.getWorld(), player);
        try {
            player.setPosition(deer.getPos().add(-1.5, 0, 0));
            FormUtils.setForm(player, RegPlayerForms.ORIGINAL_SHIFTER);
            var start = player.getPos().add(0, 0.8, 0);
            var end = start.add(3, 0, 0);
            var attack = ProjectileUtil.raycast(player, start, end, new Box(start, end).expand(1),
                    e -> !e.isSpectator() && e.canHit(), 9);
            c.assertTrue(attack != null && attack.getEntity() == cow, "Crosshair selects the cow behind the spirit");
            var use = TransformativeDeerEntity.interactionTarget(player, start, attack, 3);
            c.assertTrue(use instanceof EntityHitResult hit && hit.getEntity() == deer,
                    "Right-click can still reach the spirit");
            player.setStackInHand(Hand.MAIN_HAND, new ItemStack(RegCustomItem.MOONDUST_MATRIX));
            player.interact(deer, Hand.MAIN_HAND);
            player.interact(deer, Hand.OFF_HAND);
            c.assertTrue(!player.hasStatusEffect(RegTStatusEffect.TO_SIKA_DEER_0_EFFECT),
                    "Holding the matrix does not trigger a touch through the empty off hand");
            player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            c.assertTrue(player.interact(deer, Hand.MAIN_HAND).isAccepted()
                    && player.hasStatusEffect(RegTStatusEffect.TO_SIKA_DEER_0_EFFECT),
                    "An empty-hand touch directly grants the sika deer transformation effect");
            var wall = new BlockHitResult(start.add(0.5, 0, 0), Direction.WEST, BlockPos.ofFloored(start), false);
            c.assertTrue(TransformativeDeerEntity.interactionTarget(player, start, wall, 3) == wall,
                    "Interaction cannot pass through a nearer block");
            arrow.setPosition(start);
            arrow.setVelocity(3, 0, 0);
            arrow.tick();
            c.assertTrue(cow.getHealth() < cow.getMaxHealth() && deer.getHealth() == deer.getMaxHealth(),
                    "An arrow passes through the spirit and damages the cow");
        } finally {
            arrow.discard();
            deer.discard();
            cow.discard();
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void wheatRestoresHalfOfStageThreeBread(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        try {
            player.changeGameMode(GameMode.SURVIVAL);
            var world = c.getWorld();
            var holder = PowerHolderComponent.KEY.get(player);
            var source = identifier("deer_test");
            var hunger = player.getHungerManager();
            hunger.setFoodLevel(10);
            hunger.setSaturationLevel(0);
            hunger.update(player); // Apoli uses this player to apply the vegetarian bonus to bread.
            var wheat = new ItemStack(Items.WHEAT, 2);
            player.setStackInHand(Hand.MAIN_HAND, wheat);
            var stageTwo = PowerTypeRegistry.get(identifier("form_sika_deer_2_eat_flora_item"));
            holder.addPower(stageTwo, source);
            c.assertTrue(!wheat.use(world, player, Hand.MAIN_HAND).getResult().isAccepted(), "Stage 2 cannot eat wheat");
            holder.removePower(stageTwo, source);

            for (var path : List.of("form_vegetarian", "form_vegetarian_food_up", "form_sika_deer_brave_bar",
                    "form_sika_deer_3_brave_fear", "form_sika_deer_3_eat_flora_item")) {
                holder.addPower(PowerTypeRegistry.get(identifier(path)), source);
            }
            var courage = ManaUtils.getManaComponent(player);
            courage.setMana(4.9);
            c.assertTrue(!wheat.use(world, player, Hand.MAIN_HAND).getResult().isAccepted(), "Fear prevents eating wheat");
            courage.setMana(5);
            var bread = new ItemStack(Items.BREAD);
            player.setStackInHand(Hand.MAIN_HAND, bread);
            bread.finishUsing(world, player);
            int breadFood = hunger.getFoodLevel() - 10;
            float breadSaturation = hunger.getSaturationLevel();

            hunger.setFoodLevel(10);
            hunger.setSaturationLevel(0);
            player.setStackInHand(Hand.MAIN_HAND, wheat);
            c.assertTrue(wheat.use(world, player, Hand.MAIN_HAND).getResult().isAccepted()
                    && player.getItemUseTimeLeft() == 32 && wheat.getCount() == 2, "Wheat starts ordinary eating at five courage");
            wheat.finishUsing(world, player);
            player.clearActiveItem();
            c.assertTrue(wheat.getCount() == 1 && breadFood > 0 && (hunger.getFoodLevel() - 10) * 2 == breadFood
                    && Math.abs(hunger.getSaturationLevel() * 2 - breadSaturation) < 1e-5,
                    "One wheat should restore half of deer bread (" + breadFood + " food, " + breadSaturation + " saturation)");
            holder.removePower(PowerTypeRegistry.get(identifier("form_sika_deer_3_eat_flora_item")), source);
            c.assertTrue(!wheat.use(world, player, Hand.MAIN_HAND).getResult().isAccepted(),
                    "Leaving stage 3 immediately stops wheat use");
        } finally {
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void powersLoadForEveryStage(TestContext c) throws Exception {
        var resources = c.getWorld().getServer().getResourceManager();
        for (int stage = 0; stage <= 3; stage++) {
            try (var reader = resources.getResourceOrThrow(identifier("origins/form_sika_deer_" + stage + ".json")).getReader()) {
                for (var entry : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("powers")) {
                    var id = new Identifier(entry.getAsString());
                    c.assertTrue(PowerTypeRegistry.contains(id), "Missing power: " + id);
                    try (var power = resources.getResourceOrThrow(identifier("powers/" + id.getPath() + ".json")).getReader()) {
                        var definition = JsonParser.parseReader(power).getAsJsonObject();
                        if ("apoli:multiple".equals(definition.get("type").getAsString())) {
                            for (var key : definition.keySet()) {
                                if (definition.get(key).isJsonObject() && definition.getAsJsonObject(key).has("type")) {
                                    c.assertTrue(PowerTypeRegistry.contains(identifier(id.getPath() + "_" + key)), "Missing subpower: " + id + "_" + key);
                                }
                            }
                        }
                    }
                }
            }
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void independentHitboxHeight(TestContext c) {
        var player = c.createMockSurvivalPlayer();
        try {
            var form = new NormalForm(identifier("deer_scale_test"));
            var eyes = ScaleTypes.EYE_HEIGHT.getScaleData(player);
            var hitbox = ScaleTypes.HITBOX_HEIGHT.getScaleData(player);
            float legacyScale = 4f / 3f;
            NormalForm.NORMAL_SCALE_FUNC_BUILDER.apply(legacyScale, 0.75f).accept(player);
            c.assertTrue(eyes.getBaseScale() == 0.75f && hitbox.getBaseScale() == 0.75f,
                    "The legacy builder applies the eye multiplier to both heights");

            RegPlayerForms.SIKA_DEER_0.applyScale(player);
            c.assertTrue(Math.abs(player.getDimensions(EntityPose.STANDING).height - 1.8f) < 1e-5f,
                    "Stage 0 keeps the vanilla standing hitbox");
            RegPlayerForms.SIKA_DEER_1.applyScale(player);
            c.assertTrue(Math.abs(player.getDimensions(EntityPose.STANDING).height - 2.0f) < 1e-5f,
                    "Stage 1 standing hitbox is 2 blocks tall");
            RegPlayerForms.SIKA_DEER_2.applyScale(player);
            c.assertTrue(Math.abs(player.getDimensions(EntityPose.STANDING).height - 2.3f) < 1e-5f,
                    "Stage 2 standing hitbox is 2.3 blocks tall");
            c.assertTrue(Math.abs(player.getEyeHeight(EntityPose.STANDING) - 1.62f * 1.1f) < 1e-5f, "Stage 2 eye height");

            RegPlayerForms.SIKA_DEER_3.applyScale(player);
            var standing = player.getDimensions(EntityPose.STANDING);
            c.assertTrue(Math.abs(standing.height - 2.0f) < 1e-5f && Math.abs(standing.width - 0.8f) < 1e-5f,
                    "Stage 3 standing hitbox is 0.8 blocks wide and 2 blocks tall");
            var spirit = T_DEER.create(c.getWorld());
            c.assertTrue(Math.abs(spirit.getWidth() - standing.width) < 1e-5f
                    && Math.abs(spirit.getHeight() - standing.height) < 1e-5f,
                    "The deer spirit matches the standing stage 3 hitbox");
            var box = player.getBoundingBox();
            c.assertTrue(Math.abs(box.getXLength() - 0.8) < 1e-5 && Math.abs(box.getZLength() - 0.8) < 1e-5,
                    "The active collision box widens on both horizontal axes");
            c.assertTrue(eyes.getBaseScale() == 0.93f && RegPlayerForms.SIKA_DEER_3.getEyeScale() == 0.93f,
                    "Stage 3 uses the same Pehkui and first-person eye scale");
            c.assertTrue(Math.abs(player.getEyeHeight(EntityPose.STANDING) - 1.62f * 0.93f) < 1e-5f, "Stage 3 eye height");
            c.assertTrue(ScaleTypes.WIDTH.getScaleData(player).getBaseScale() == 1f
                    && ScaleTypes.HEIGHT.getScaleData(player).getBaseScale() == 1f,
                    "Hitbox width must not scale the player model");

            form.applyScaleFunc(legacyScale, 0.75f).applyScale(player);
            var width = ScaleTypes.HITBOX_WIDTH.getScaleData(player);
            c.assertTrue(hitbox.getBaseScale() == 0.75f && width.getBaseScale() == 1f,
                    "Two arguments restore the shared height multiplier and clear the extra width");
            form.applyScaleFunc(0.5f, 1f, 1f, 1.5f).applyScale(player);
            c.assertTrue(Math.abs(player.getDimensions(EntityPose.STANDING).width - 0.45f) < 1e-5f,
                    "Hitbox width multiplies the already scaled width");
            RegPlayerForms.SIKA_DEER_2.applyScale(player);
            c.assertTrue(Math.abs(player.getDimensions(EntityPose.STANDING).width - 0.6f) < 1e-5f,
                    "Three arguments restore the default width");
            RegPlayerForms.SIKA_DEER_3.applyScale(player);
            new DynamicForm(identifier("deer_width_test"), JsonParser.parseString("""
                    {"originLayerID":"origins:origin","originID":"shape-shifter-curse:form_deer_width_test"}
                    """).getAsJsonObject()).applyScale(player);
            c.assertTrue(width.getBaseScale() == 1f, "Dynamic forms do not inherit the extra width");
            RegPlayerForms.SIKA_DEER_3.applyScale(player);
            NormalForm.RESET_SCALE_FUNC.accept(player);
            c.assertTrue(eyes.getBaseScale() == 1f && hitbox.getBaseScale() == 1f && width.getBaseScale() == 1f,
                    "Reset both heights and hitbox width");
        } finally {
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void hoofstepsOnlyWhileSprinting(TestContext c) {
        var player = c.createMockSurvivalPlayer();
        var holder = PowerHolderComponent.KEY.get(player);
        var source = identifier("deer_test");
        var steps = PowerTypeRegistry.get(identifier("form_sika_deer_sprint_step_sound"));
        var mute = PowerTypeRegistry.get(identifier("no_step_sound"));
        try {
            holder.addPower(steps, source);
            c.assertTrue(NoStepSoundPower.getActive(player) == null, "Walking keeps the ground's step sound");
            player.setSprinting(true);
            var power = NoStepSoundPower.getActive(player);
            c.assertTrue(power != null && power.replacementSound == SoundEvents.ENTITY_GOAT_STEP,
                    "Sprinting replaces the ground sound with a goat step");
            c.assertTrue(power.replacementVolume > 0.15f, "Deer hoofsteps use a louder mix than vanilla goat steps");
            holder.addPower(mute, source);
            c.assertTrue(NoStepSoundPower.getActive(player) == holder.getPower(mute)
                    && !NoStepSoundPower.getActive(player).playReplacement(), "A silent power still mutes steps");
            holder.removePower(mute, source);
            player.setSprinting(false);
            c.assertTrue(NoStepSoundPower.getActive(player) == null, "Stopping the sprint restores ground sounds");
        } finally {
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void nightVisionStopsDarknessButNotPursuit(TestContext c) {
        var world = c.getWorld();
        var cave = c.getAbsolutePos(new BlockPos(3, 60, 3));
        var shell = BlockPos.stream(cave.add(-1, -1, -1), cave.add(1, 2, 1))
                .filter(pos -> !pos.equals(cave) && !pos.equals(cave.up()))
                .map(BlockPos::toImmutable).toList();
        shell.forEach(pos -> world.setBlockState(pos, Blocks.STONE.getDefaultState()));
        c.waitAndRun(10, () -> {
            var player = c.createMockCreativeServerPlayerInWorld();
            var wolf = c.spawnEntity(EntityType.WOLF, new BlockPos(5, 60, 3));
            long previousTime = world.getTimeOfDay();
            try {
                world.setTimeOfDay(18000);
                player.changeGameMode(GameMode.SURVIVAL);
                player.setPosition(Vec3d.ofBottomCenter(cave));
                var holder = PowerHolderComponent.KEY.get(player);
                for (var path : List.of("brave_bar", "2_dark_brave_down", "predator_brave_down", "night_vision")) {
                    holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_" + path)), identifier("deer_test"));
                }
                var courage = ManaUtils.getManaComponent(player);
                var dark = holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_2_dark_brave_down")));
                var scan = holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_predator_brave_down_scan")));
                var vision = holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_night_vision")));
                courage.setMana(50);
                dark.tick();
                scan.tick();
                Runnable second = () -> {
                    player.age += 20;
                    dark.tick();
                    scan.tick();
                };
                second.run();
                c.assertTrue(courage.getMana() == 48.5, "Darkness drains courage and stops recovery");
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 200));
                second.run();
                c.assertTrue(courage.getMana() == 53.5, "Night vision restores normal recovery in the dark");
                wolf.setTarget(player);
                second.run();
                c.assertTrue(courage.getMana() == 48.5, "Night vision does not protect against a pursuing wolf");
                player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                c.assertTrue(dark.isActive(), "Darkness applies again when night vision ends");
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1));
                c.assertTrue(!dark.isActive(), "Infinite night vision also protects against darkness");
                player.removeStatusEffect(StatusEffects.NIGHT_VISION);

                player.setPosition(Vec3d.ofBottomCenter(cave.up(3)));
                vision.tick();
                player.setPosition(Vec3d.ofBottomCenter(cave));
                c.assertTrue(vision.isActive() && !dark.isActive(), "Moonlight vision still protects on entering a cave");
                for (int i = 0; i < 100; i++) vision.tick();
                c.assertTrue(dark.isActive(), "Darkness resumes when moonlight vision fades");
            } finally {
                world.setTimeOfDay(previousTime);
                wolf.discard();
                player.discard();
                shell.forEach(pos -> world.setBlockState(pos, Blocks.AIR.getDefaultState()));
            }
            c.complete();
        });
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void moonlightIgnoresLeavesAndBriefChanges(TestContext c) {
        var world = c.getWorld();
        var canopy = c.getAbsolutePos(new BlockPos(2, 72, 2));
        var roof = canopy.east();
        var cave = canopy.east(2);
        var leaves = Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true);
        // The standing player's eyes are one block above the feet.
        var blocks = java.util.Map.of(canopy.up(17), leaves,
                roof.up(4), leaves, roof.up(9), Blocks.STONE.getDefaultState(),
                cave.up(4), leaves, cave.up(20), Blocks.STONE.getDefaultState());
        blocks.forEach(world::setBlockState);
        c.waitAndRun(10, () -> {
            var player = c.createMockCreativeServerPlayerInWorld();
            long previousTime = world.getTimeOfDay();
            try {
                world.setTimeOfDay(18000);
                player.setPosition(Vec3d.ofBottomCenter(canopy));
                var holder = PowerHolderComponent.KEY.get(player);
                var type = PowerTypeRegistry.get(identifier("form_sika_deer_night_vision"));
                holder.addPower(type, identifier("deer_test"));
                var vision = (NightVisionPower) holder.getPower(type);
                vision.tick();
                c.assertTrue(!world.isSkyVisible(canopy) && vision.isActive() && vision.getStrength() == 0.4F,
                        "A canopy 16 blocks above the head allows the configured moonlight vision immediately");

                player.setPosition(Vec3d.ofBottomCenter(roof));
                for (int i = 0; i < 99; i++) vision.tick();
                c.assertTrue(vision.isActive(), "A brief obstruction must not interrupt night vision");
                player.setPosition(Vec3d.ofBottomCenter(canopy));
                vision.tick();
                player.setPosition(Vec3d.ofBottomCenter(cave));
                for (int i = 0; i < 99; i++) vision.tick();
                c.assertTrue(vision.isActive(), "Returning to a canopy resets the interruption timer");
                vision.tick();
                c.assertTrue(!vision.isActive(), "Leaves under a cave ceiling cannot grant night vision");

                player.setPosition(Vec3d.ofBottomCenter(canopy.west()));
                for (int i = 0; i < 99; i++) vision.tick();
                c.assertTrue(!vision.isActive(), "Reactivation also requires 100 consecutive ticks");
                vision.tick();
                c.assertTrue(vision.isActive(), "Open sky at night restores vision");
                player.setPosition(Vec3d.ofBottomCenter(roof));
                for (int i = 0; i < 100; i++) vision.tick();
                c.assertTrue(!vision.isActive(), "A solid roof among leaves blocks moonlight");
                world.setTimeOfDay(6000);
                player.setPosition(Vec3d.ofBottomCenter(canopy));
                for (int i = 0; i < 100; i++) vision.tick();
                c.assertTrue(!vision.isActive(), "Leaves do not grant daytime night vision");
            } finally {
                world.setTimeOfDay(previousTime);
                player.discard();
                blocks.keySet().forEach(pos -> world.setBlockState(pos, Blocks.AIR.getDefaultState()));
            }
            c.complete();
        });
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void moonlightDistinguishesWadingFromSubmersion(TestContext c) {
        var world = c.getWorld();
        var surface = c.getAbsolutePos(new BlockPos(2, 80, 2));
        var pool = new java.util.ArrayList<BlockPos>();
        pool.add(surface.down(2));
        for (var side : Direction.Type.HORIZONTAL) {
            pool.add(surface.offset(side));
            pool.add(surface.down().offset(side));
        }
        pool.forEach(pos -> world.setBlockState(pos, Blocks.GLASS.getDefaultState()));
        world.setBlockState(surface.down(), Blocks.WATER.getDefaultState());
        world.setBlockState(surface, Blocks.WATER.getDefaultState());
        c.waitAndRun(10, () -> {
            var player = c.createMockCreativeServerPlayerInWorld();
            long previousTime = world.getTimeOfDay();
            try {
                world.setTimeOfDay(18000);
                player.setPosition(Vec3d.ofBottomCenter(surface));
                player.baseTick();
                var holder = PowerHolderComponent.KEY.get(player);
                var type = PowerTypeRegistry.get(identifier("form_sika_deer_night_vision"));
                holder.addPower(type, identifier("deer_test"));
                var vision = (NightVisionPower) holder.getPower(type);
                for (int i = 0; i < 101; i++) vision.tick();
                c.assertTrue(player.isTouchingWater() && !player.isSubmergedIn(FluidTags.WATER)
                        && !world.isSkyVisible(surface) && vision.isActive(), "Wading leaves moonlight vision active");

                player.setPosition(Vec3d.ofBottomCenter(surface.down()));
                player.baseTick();
                for (int i = 0; i < 99; i++) vision.tick();
                c.assertTrue(player.isSubmergedIn(FluidTags.WATER) && vision.isActive(), "Brief dips keep night vision");
                vision.tick();
                c.assertTrue(!vision.isActive(), "Submersion interrupts vision after 100 ticks");
                player.setPosition(Vec3d.ofBottomCenter(surface));
                player.baseTick();
                for (int i = 0; i < 100; i++) vision.tick();
                c.assertTrue(vision.isActive(), "Surfacing restores vision while the feet are still in water");
            } finally {
                world.setTimeOfDay(previousTime);
                player.discard();
                world.setBlockState(surface, Blocks.AIR.getDefaultState());
                world.setBlockState(surface.down(), Blocks.AIR.getDefaultState());
                pool.forEach(pos -> world.setBlockState(pos, Blocks.AIR.getDefaultState()));
            }
            c.complete();
        });
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void onlySaddleMountsAreBlocked(TestContext c) {
        var restriction = PowerTypeRegistry.get(identifier("no_saddle_riding"));
        var source = identifier("deer_test");
        for (var type : new EntityType<?>[]{EntityType.HORSE, EntityType.DONKEY, EntityType.MULE,
                EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE, EntityType.CAMEL, EntityType.PIG, EntityType.STRIDER,
                EntityType.LLAMA, EntityType.TRADER_LLAMA, EntityType.BOAT, EntityType.CHEST_BOAT, EntityType.MINECART}) {
            var player = c.createMockSurvivalPlayer();
            var vehicle = c.spawnEntity(type, new BlockPos(2, 1, 2));
            try {
                if (type == EntityType.PIG || type == EntityType.STRIDER) {
                    ((Saddleable) vehicle).saddle(null);
                }
                var holder = PowerHolderComponent.KEY.get(player);
                holder.addPower(restriction, source);
                boolean allowed = type == EntityType.LLAMA || type == EntityType.TRADER_LLAMA
                        || type == EntityType.BOAT || type == EntityType.CHEST_BOAT || type == EntityType.MINECART;
                c.assertTrue(NoSaddleRidingPower.shouldSuppressMountSwing(player, vehicle, Hand.MAIN_HAND) == !allowed,
                        "Only restricted mounts suppress the empty-hand swing: " + type);
                c.assertTrue(player.startRiding(vehicle) == allowed, "Mounting with restriction: " + type);
                if (!allowed) {
                    holder.removePower(restriction, source);
                    c.assertTrue(player.startRiding(vehicle), "Removing the power restores riding: " + type);
                    holder.addPower(restriction, source);
                }
                player.tickRiding();
                c.assertTrue(player.hasVehicle() == allowed, "Restriction while riding: " + type);
            } finally {
                player.discard();
                vehicle.discard();
            }
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void saddleRestrictionInMultipleFollowsCondition(TestContext c) {
        var player = c.createMockSurvivalPlayer();
        var horse = c.spawnEntity(EntityType.HORSE, new BlockPos(2, 1, 2));
        try {
            var multiple = PowerTypeRegistry.get(new Identifier("ssc-altar-checks", "conditional_mount"));
            PowerHolderComponent.KEY.get(player).addPower(multiple, identifier("deer_test"));
            player.getHungerManager().setFoodLevel(9);
            horse.setTame(true);
            c.assertTrue(NoSaddleRidingPower.shouldSuppressMountSwing(player, horse, Hand.MAIN_HAND),
                    "Blocked riding suppresses the swing even before saddling a horse");
            for (var item : new net.minecraft.item.Item[]{Items.WHEAT, Items.SADDLE, Items.IRON_HORSE_ARMOR, Items.LEAD}) {
                player.setStackInHand(Hand.OFF_HAND, new ItemStack(item));
                c.assertTrue(!NoSaddleRidingPower.shouldSuppressMountSwing(player, horse, Hand.OFF_HAND),
                        "Keep the offhand interaction animation for " + item);
            }
            player.setSneaking(true);
            c.assertTrue(!NoSaddleRidingPower.shouldSuppressMountSwing(player, horse, Hand.MAIN_HAND),
                    "Opening the horse inventory still swings");
            player.setSneaking(false);
            c.assertTrue(!player.startRiding(horse), "Active subpower blocks mounting independently of its ID");
            player.getHungerManager().setFoodLevel(10);
            c.assertTrue(!NoSaddleRidingPower.shouldSuppressMountSwing(player, horse, Hand.MAIN_HAND),
                    "Inactive subpower restores the swing");
            c.assertTrue(player.startRiding(horse), "Inactive subpower allows mounting");
            player.getHungerManager().setFoodLevel(9);
            player.tickRiding();
            c.assertTrue(!player.hasVehicle(), "Reactivating the subpower dismounts the rider");
        } finally {
            player.discard();
            horse.discard();
        }
        c.complete();
    }

    // Apoli's initial lastUseTime is zero; start after the initial guard window.
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, duration = 5)
    public void antlerShieldAnimationFollowsHeldTime(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var target = c.spawnEntity(EntityType.COW, new BlockPos(2, 1, 2));
        var holder = PowerHolderComponent.KEY.get(player);
        var animations = (IPlayerAnimController) player;
        var antlerAnimation = AnimRegistries.POWER_ANIM_ANTLER_BLOCK;
        var source = identifier("deer_test");
        var antlers = PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block"));
        var data = new AnimSystem.AnimSystemData(player);
        data.playerForm = RegPlayerForms.SIKA_DEER_3;
        try {
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_brave_bar")), source);
            holder.addPower(antlers, source);
            var raise = (ActiveCooldownPower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block_raise_antlers")));
            c.assertTrue(raise.getKey().key.equals("key.shape-shifter-curse.active_skill_2") && raise.getKey().continuous,
                    "Holding ability key 2 maintains the antler guard");
            var held = (CooldownPower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block_held")));
            var upkeep = (ActionOverTimePower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block_upkeep")));
            var guard = (VirtualShieldPower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block_guard")));
            player.setStackInHand(Hand.OFF_HAND, new ItemStack(RegCustomItem.THORN_ANTLER_RING));
            c.assertTrue(guard.getThornsLevel() == 0, "Holding the ring does not count as wearing it");
            player.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
            upkeep.tick(); // Arm the interval before the first rising edge.
            c.assertTrue(held.getRemainingTicks() == 0 && animations.shape_shifter_curse$getPowerAnimationID() == null,
                    "No antler guard before activation");
            var courage = ManaUtils.getManaComponent(player);
            courage.setMana(25);
            c.assertTrue(!raise.isActive(), "Exactly 25 courage cannot raise the antlers");
            courage.setMana(33);
            var shield = new ItemStack(Items.SHIELD);
            player.setStackInHand(Hand.OFF_HAND, shield);
            player.setCurrentHand(Hand.OFF_HAND);
            raise.onUse();
            c.assertTrue(player.isUsingItem() && held.getRemainingTicks() == 0, "Item use prevents raising the antlers");
            player.clearActiveItem();
            raise.onUse();
            upkeep.tick();
            c.assertTrue(courage.getMana() == 32.6, "Antler guard costs 0.4 courage per tick");
            float health = target.getHealth();
            player.attack(target);
            c.assertTrue(target.getHealth() == health, "Antler guard prevents melee attacks");
            player.interactionManager.interactItem(player, c.getWorld(), shield, Hand.OFF_HAND);
            c.assertTrue(!player.isUsingItem() && held.getRemainingTicks() > 0, "Antler guard activates without an item");
            c.assertTrue(antlerAnimation.equals(animations.shape_shifter_curse$getPowerAnimationID())
                    && AnimRegistry.getPowerDefaultAnim(antlerAnimation) != null
                    && data.playerForm.getPowerAnim(player, data, antlerAnimation).getLeft(),
                    "Guard starts a registered Power Animation handled by the deer form");
            for (int i = 1; i < 20; i++) upkeep.tick();
            c.assertTrue(courage.getMana() == 25 && !raise.isActive(), "A second of guarding stops at the threshold");
            held.modify(1 - held.getRemainingTicks());
            upkeep.tick();
            c.assertTrue(VirtualShieldPower.blocksInteractions(player), "Last guard tick still locks interactions at 25 courage");
            c.assertTrue(antlerAnimation.equals(animations.shape_shifter_curse$getPowerAnimationID())
                    && data.playerForm.getAnimStateController(player, data, AnimRegistries.ANIM_STATE_WALK) == Form_SikaDeer3.WALK_CONTROLLER,
                    "Guard persists through the last tick without replacing the walking controller");
            held.modify(-1);
            upkeep.tick();
            c.assertTrue(animations.shape_shifter_curse$getPowerAnimationID() == null, "Guard stops when held expires");
            player.attack(target);
            c.assertTrue(target.getHealth() < health, "Attacks resume when the guard expires");
            player.interactionManager.interactItem(player, c.getWorld(), shield, Hand.OFF_HAND);
            c.assertTrue(player.isUsingItem(), "Offhand use resumes when the guard expires");
            player.clearActiveItem();
            c.assertTrue(data.playerForm.getAnimStateController(player, data, AnimRegistries.ANIM_STATE_BLOCK_SHIELD)
                    == Form_SikaDeer3.SHIELDING_CONTROLLER, "Ordinary shield use still works");

            held.use();
            upkeep.tick();
            animations.shape_shifter_curse$playAnimationLoop(AnimRegistries.POWER_ANIM_ATTACH_SIDE);
            upkeep.tick();
            AdditionalPowers.releaseAntlerBlock(player);
            upkeep.tick();
            c.assertTrue(AnimRegistries.POWER_ANIM_ATTACH_SIDE.equals(animations.shape_shifter_curse$getPowerAnimationID()),
                    "Upkeep must neither restart the guard nor stop an unrelated animation");

            held.use();
            upkeep.tick();
            c.assertTrue(antlerAnimation.equals(animations.shape_shifter_curse$getPowerAnimationID()), "Guard can restart");
            holder.removePower(antlers, source);
            c.assertTrue(animations.shape_shifter_curse$getPowerAnimationID() == null, "Losing the power clears the loop");
            c.assertTrue(!VirtualShieldPower.blocksInteractions(player), "Losing the power releases the interaction lock");
        } finally {
            target.discard();
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, duration = 5)
    public void antlerReleaseAndRefreshTimeout(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var target = c.spawnEntity(EntityType.COW, new BlockPos(2, 1, 2));
        target.setAiDisabled(true);
        var holder = PowerHolderComponent.KEY.get(player);
        var source = identifier("deer_test");
        holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_brave_bar")), source);
        holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block")), source);
        var raise = (ActiveCooldownPower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block_raise_antlers")));
        var courage = ManaUtils.getManaComponent(player);
        courage.setMana(60);
        raise.onUse();
        c.waitAndRun(2, () -> {
            player.setYaw(0);
            player.setPitch(0);
            target.setPosition(player.getPos().add(0, 0, 2));
            var hit = player.getDamageSources().mobAttack(target);
            c.assertTrue(VirtualShieldPower.blocksInteractions(player) && player.blockedByShield(hit),
                    "The guard must still block frontal damage across server ticks");
            double beforeRelease = courage.getMana();
            AdditionalPowers.releaseAntlerBlock(player);
            c.assertTrue(!VirtualShieldPower.blocksInteractions(player) && !player.blockedByShield(hit),
                    "Release immediately ends both the lock and damage protection");
            float health = target.getHealth();
            player.attack(target);
            c.assertTrue(target.getHealth() < health, "The release tick permits a counterattack");
            c.waitAndRun(1, () -> {
                c.assertTrue(courage.getMana() == beforeRelease
                                && ((IPlayerAnimController) player).shape_shifter_curse$getPowerAnimationID() == null,
                        "No further guard upkeep or animation after release");
                raise.onUse();
            });
        });
        c.waitAndRun(6, () -> c.assertTrue(VirtualShieldPower.blocksInteractions(player),
                "A new guard survives a gap in refresh packets"));
        c.waitAndRun(7, () -> {
            c.assertTrue(!VirtualShieldPower.blocksInteractions(player), "Missing release expires after four ticks");
            player.discard();
            target.discard();
            c.complete();
        });
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void axeDisablesOnlyTheOrdinaryShield(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var attacker = c.spawnEntity(EntityType.VINDICATOR, new BlockPos(1, 1, 3));
        var original = player.networkHandler;
        var statuses = new java.util.ArrayList<Byte>();
        try {
            for (int i = 0; i < 61; i++) player.tick();
            player.changeGameMode(GameMode.SURVIVAL);
            player.setInvulnerable(false);
            player.setYaw(0);
            player.setPitch(0);
            player.setPosition(attacker.getPos().add(0, 0, -2));
            attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
            var hit = player.getDamageSources().mobAttack(attacker);
            var holder = PowerHolderComponent.KEY.get(player);
            var source = identifier("deer_test");
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_brave_bar")), source);
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block")), source);
            var courage = ManaUtils.getManaComponent(player);
            courage.setMana(50);
            ((CooldownPower) AdditionalPowers.ANTLER_BLOCK_HELD.get(player)).use();
            player.networkHandler = new ServerPlayNetworkHandler(c.getWorld().getServer(),
                    new ClientConnection(NetworkSide.SERVERBOUND), player) {
                @Override public void sendPacket(Packet<?> packet, PacketCallbacks callbacks) {
                    if (packet instanceof net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket status
                            && status.getEntity(c.getWorld()) == player) statuses.add(status.getStatus());
                }
            };
            float health = player.getHealth();
            player.damage(hit, 6);
            c.assertTrue(player.getHealth() == health && courage.getMana() == 60 && VirtualShieldPower.blocksInteractions(player),
                    "Antlers must stay raised after blocking: health=" + player.getHealth() + ", courage=" + courage.getMana());
            c.assertTrue(statuses.contains(net.minecraft.entity.EntityStatuses.BLOCK_WITH_SHIELD)
                            && !statuses.contains(net.minecraft.entity.EntityStatuses.BREAK_SHIELD)
                            && !player.getItemCooldownManager().isCoolingDown(Items.SHIELD),
                    "Antlers send the block sound without the shield break sound or cooldown: " + statuses);

            AdditionalPowers.releaseAntlerBlock(player);
            player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.SHIELD));
            player.setCurrentHand(Hand.OFF_HAND);
            for (int i = 0; i < 6; i++) player.playerTick();
            player.timeUntilRegen = 0;
            statuses.clear();
            player.damage(hit, 6);
            c.assertTrue(statuses.contains(net.minecraft.entity.EntityStatuses.BREAK_SHIELD)
                            && player.getItemCooldownManager().isCoolingDown(Items.SHIELD),
                    "An ordinary shield still breaks against the same axe: " + statuses);
        } finally {
            player.networkHandler = original;
            attacker.discard();
            player.discard();
        }
        c.complete();
    }

    // The test server has no accessory mod. Use sneaking as the switch for the same virtual shield hook.
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void virtualShieldThorns(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var shooter = c.spawnEntity(EntityType.SKELETON, new BlockPos(1, 1, 3));
        var arrow = new ArrowEntity(c.getWorld(), shooter);
        try {
            for (int i = 0; i < 61; i++) player.tick();
            player.changeGameMode(GameMode.SURVIVAL);
            player.setInvulnerable(false);
            player.setYaw(0);
            player.setPitch(0);
            player.setPosition(shooter.getPos().add(0, 0, -2));
            arrow.setPosition(shooter.getPos());
            var hit = player.getDamageSources().arrow(arrow, shooter);
            var shield = PowerTypeRegistry.get(new Identifier("ssc-altar-checks", "conditional_shield_thorns"));
            PowerHolderComponent.KEY.get(player).addPower(shield, identifier("deer_test"));
            float before = shooter.getHealth();
            float defenderHealth = player.getHealth();
            player.getRandom().setSeed(4096);
            player.damage(hit, 6);
            c.assertTrue(shooter.getHealth() == before && player.getHealth() == defenderHealth, "No thorns without the condition");

            player.setSneaking(true);
            player.getRandom().setSeed(4096);
            c.assertTrue(player.blockedByShield(hit) && shooter.getHealth() == before, "A shield query cannot retaliate");
            player.getRandom().setSeed(0);
            player.damage(hit, 6);
            c.assertTrue(shooter.getHealth() == before, "A failed Thorns III roll deals no damage");
            player.getRandom().setSeed(4096);
            player.damage(hit, 6);
            c.assertTrue(shooter.getHealth() == before - 4 && player.getHealth() == defenderHealth,
                    "A successful Thorns III roll damages the shooter, not the arrow");
        } finally {
            arrow.discard();
            shooter.discard();
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void courageManaLifecycle(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        try {
            var holder = PowerHolderComponent.KEY.get(player);
            var type = PowerTypeRegistry.get(identifier("form_sika_deer_brave_bar"));
            var source = identifier("deer_test");
            holder.addPower(type, source);
            var power = (ManaTypePower)holder.getPower(type);
            var mana = ManaUtils.getManaComponent(player);
            c.assertTrue(ManaRegistries.SIKA_DEER_COURAGE.equals(mana.getManaTypeID())
                    && mana.getMaxMana() == 100 && mana.getMana() == 100, "Courage starts full");
            mana.consumeMana(5);
            power.onAdded();
            c.assertTrue(mana.getMana() == 95 && mana.getManaRegen() == 0, "No refill on reload or passive mana regen");
            holder.removePower(type, source);
            c.assertTrue(!mana.isEnabled(), "Removing the deer power releases the mana type");
        } finally {
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void courageRegenExtension(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var handler = ManaRegistries.getManaHandlerOrDefault(ManaRegistries.SIKA_DEER_COURAGE);
        var originalInit = handler.getOnServerInit();
        try {
            handler.setOnServerInit(originalInit.andThen((component, owner) ->
                    ManaUtils.addRegenManaModifier(owner, identifier("deer_test_regen"), new ManaUtils.Modifier(1, 1, 0), false)));
            var mana = ManaUtils.getManaComponent(player);
            mana.setManaTypeID(ManaRegistries.SIKA_DEER_COURAGE);
            mana.setMana(95);
            mana.tick();
            c.assertTrue(mana.getMana() == 96, "Extensions can add courage regen on init");
            mana.setManaTypeID(ManaRegistries.DP_MANA);
            c.assertTrue(mana.getManaRegen() == 0, "Courage regen must not leak into datapack mana");
        } finally {
            handler.setOnServerInit(originalInit);
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void deerMeleeModifiersExcludeWeaponsAndTools(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        try {
            var holder = PowerHolderComponent.KEY.get(player);
            var source = identifier("deer_test");
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_brave_bar")), source);
            var courage = ManaUtils.getManaComponent(player);
            var damage = EntityAttributes.GENERIC_ATTACK_DAMAGE;
            var speed = EntityAttributes.GENERIC_ATTACK_SPEED;
            player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.IRON_SWORD));
            int[] bonuses = {4, 6, 10};
            double[] speeds = {1.6, 1.2, 1.0};
            for (int stage = 1; stage <= bonuses.length; stage++) {
                var damagePower = PowerTypeRegistry.get(identifier("form_sika_deer_" + stage + "_brave_melee_up"));
                var speedPower = PowerTypeRegistry.get(identifier("form_sika_deer_" + stage + "_melee_speed_down"));
                player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                double base = player.getAttributeValue(damage);
                holder.addPower(damagePower, source);
                holder.addPower(speedPower, source);
                courage.setMana(50);
                c.assertTrue(player.getAttributeValue(damage) == base, "No bonus at exactly 50 courage");
                c.assertTrue(Math.abs(player.getAttributeValue(speed) - speeds[stage - 1]) < 1e-5,
                        "Stage " + stage + " limits empty-hand speed even without the courage bonus");
                courage.setMana(50.1);
                double boosted = base + bonuses[stage - 1];
                c.assertTrue(player.getAttributeValue(damage) == boosted, "Stage " + stage + " unarmed damage");
                for (var item : new net.minecraft.item.Item[]{Items.IRON_SWORD, Items.IRON_AXE, Items.BOW, Items.TRIDENT,
                        Items.WOODEN_PICKAXE, Items.WOODEN_HOE, Items.SHEARS}) {
                    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(item));
                    player.playerTick();
                    double itemSpeed = player.getAttributes().getValue(speed);
                    c.assertTrue(Math.abs(player.getAttackCooldownProgressPerTick() - 20 / itemSpeed) < 1e-5,
                            "Stage " + stage + " preserves the attack cooldown of " + item);
                    double armed = player.getAttributeValue(damage);
                    courage.setMana(50);
                    c.assertTrue(player.getAttributeValue(damage) == armed, "Stage " + stage + " excludes " + item);
                    courage.setMana(50.1);
                }
                player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.APPLE));
                player.playerTick();
                c.assertTrue(player.getAttributeValue(damage) == boosted, "A normal item restores the bonus immediately");
                c.assertTrue(Math.abs(player.getAttributeValue(speed) - speeds[stage - 1]) < 1e-5,
                        "A normal item restores the stage " + stage + " speed limit");
                holder.removePower(speedPower, source);
                holder.removePower(damagePower, source);
            }
        } finally {
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void braveDeerDefeatsZombieInTwoUnarmedHits(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var zombie = c.spawnEntity(EntityType.ZOMBIE, new BlockPos(2, 1, 2));
        try {
            player.changeGameMode(GameMode.SURVIVAL);
            var holder = PowerHolderComponent.KEY.get(player);
            for (var path : List.of("brave_bar", "3_brave_melee_up", "3_melee_speed_down")) {
                holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_" + path)), identifier("deer_test"));
            }
            ManaUtils.getManaComponent(player).setMana(60);
            for (int hit = 1; hit <= 2; hit++) {
                for (int tick = 0; tick < 20; tick++) player.playerTick();
                player.setOnGround(true);
                zombie.timeUntilRegen = 0;
                player.attack(zombie);
                c.assertTrue(zombie.isAlive() == (hit == 1), "Zombie health after hit " + hit + ": " + zombie.getHealth());
            }
        } finally {
            zombie.discard();
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void courageAndSprintThresholds(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        var holder = PowerHolderComponent.KEY.get(player);
        var source = identifier("deer_test");
        for (var path : new String[]{"brave_bar", "3_brave_fear", "3_melee_speed_down", "3_sprint_speed_accelerate"}) {
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_" + path)), source);
        }
        var courage = ManaUtils.getManaComponent(player);
        var fear = holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_brave_fear_fear")));
        courage.setMana(4.9);
        c.assertTrue(fear.isActive(), "Fear below five courage");
        courage.setMana(5);
        c.assertTrue(!fear.isActive(), "No fear at five courage");
        c.assertTrue(Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 1.0) < 1e-5, "Stage 3 unarmed attack speed");
        player.setSprinting(true);
        var timer = (VariableIntPower)holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_sprint_speed_accelerate_ticks")));
        double sprint = player.getAttributes().getValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        for (int t : new int[]{0, 20, 40}) {
            timer.setValue(t);
            double speed = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            c.assertTrue(Math.abs(speed / sprint - (1.2 + t * 0.02)) < 1e-5, "Sprint ramp at tick " + t + ": " + speed / sprint);
        }
        player.discard();
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void heldFlowersPreferPlacementThenEating(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        var world = c.getWorld();
        var pos = c.getAbsolutePos(new BlockPos(2, 1, 2));
        var hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
        var flowers = new ItemStack(Items.DANDELION, 2);
        player.setStackInHand(Hand.MAIN_HAND, flowers);
        player.getHungerManager().setFoodLevel(10);
        world.setBlockState(pos, Blocks.STONE.getDefaultState());
        var manager = player.interactionManager;
        c.assertTrue(manager.interactBlock(player, world, flowers, Hand.MAIN_HAND, hit) == ActionResult.FAIL
                && !player.isUsingItem(), "A normal player cannot eat an unplaceable flower");
        var holder = PowerHolderComponent.KEY.get(player);
        for (var path : new String[]{"brave_bar", "3_brave_fear", "3_eat_flora_item"}) {
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_" + path)), identifier("deer_test"));
        }
        var courage = ManaUtils.getManaComponent(player);
        courage.setMana(4);
        c.assertTrue(!manager.interactBlock(player, world, flowers, Hand.MAIN_HAND, hit).isAccepted()
                && !player.isUsingItem(), "Failed placement cannot bypass fear");
        courage.setMana(5);
        world.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState());
        c.assertTrue(manager.interactBlock(player, world, flowers, Hand.MAIN_HAND, hit).isAccepted()
                && world.getBlockState(pos.up()).isOf(Blocks.DANDELION) && flowers.getCount() == 1
                && !player.isUsingItem(), "Planting still wins on grass");
        world.setBlockState(pos.up(), Blocks.AIR.getDefaultState());
        world.setBlockState(pos, Blocks.STONE.getDefaultState());
        for (var hand : Hand.values()) {
            player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            player.setStackInHand(hand, flowers);
            player.setSneaking(hand == Hand.OFF_HAND);
            c.assertTrue(manager.interactBlock(player, world, flowers, hand, hit) == ActionResult.CONSUME_PARTIAL
                    && player.isUsingItem() && player.getActiveHand() == hand && flowers.getCount() == 1
                    && world.isAir(pos.up()), "Eating starts only after placement fails: " + hand);
            player.clearActiveItem();
        }
        player.discard();
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, duration = 21)
    public void onlyBlockGrazingHasCooldown(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        var holder = PowerHolderComponent.KEY.get(player);
        for (var path : new String[]{"forage_cooldown", "2_eat_flora", "2_eat_flora_item"}) {
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_" + path)), identifier("deer_test"));
        }
        var pos = c.getAbsolutePos(new BlockPos(2, 1, 2));
        var world = c.getWorld();
        world.setBlockState(pos.down(), Blocks.DIRT.getDefaultState());
        world.setBlockState(pos, Blocks.LILY_OF_THE_VALLEY.getDefaultState());
        player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.STONE));
        player.getHungerManager().setFoodLevel(10);
        player.getHungerManager().setSaturationLevel(0);
        var bite = (io.github.apace100.apoli.power.ActionOnBlockUsePower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_2_eat_flora_poison")));
        var cooldown = (CooldownPower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_forage_cooldown")));
        player.changeGameMode(GameMode.ADVENTURE);
        c.assertTrue(!bite.isActive(), "Adventure does not permit removing flowers by grazing");
        player.changeGameMode(GameMode.CREATIVE);
        c.assertTrue(bite.isActive(), "Creative allows grazing");
        player.changeGameMode(GameMode.SURVIVAL);
        c.assertTrue(bite.isActive() && bite.shouldExecute(pos, Direction.UP, Hand.MAIN_HAND, ItemStack.EMPTY)
                && bite.getActionResult().isAccepted(), "Grazing with an empty main hand consumes the click before the offhand");
        player.interactionManager.interactBlock(player, world, ItemStack.EMPTY, Hand.MAIN_HAND,
                new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false));
        c.assertTrue(world.isAir(pos) && player.getOffHandStack().isOf(Items.STONE), "Grazing leaves the offhand block untouched");
        c.assertTrue(player.getHungerManager().getFoodLevel() == 11 && player.getHungerManager().getSaturationLevel() == 1, "Stage 2 forage restores 1 hunger and 1 saturation");
        c.assertTrue(player.hasStatusEffect(StatusEffects.POISON), "Lily of the valley poisons the grazing player");
        c.assertTrue(cooldown.getRemainingTicks() == 20 && !bite.isActive(), "Block grazing has a one-second cooldown");
        cooldown.modify(-10);
        player.removeStatusEffect(StatusEffects.POISON);
        var pink = new ItemStack(Items.CHERRY_LEAVES);
        player.setStackInHand(Hand.MAIN_HAND, pink);
        c.assertTrue(holder.getPowers(io.github.apace100.apoli.power.PreventItemUsePower.class).stream().noneMatch(p -> p.doesPrevent(pink)),
                "Block cooldown does not prevent eating held leaves");
        pink.finishUsing(world, player);
        c.assertTrue(pink.isEmpty() && player.getHungerManager().getFoodLevel() == 12 && player.getHungerManager().getSaturationLevel() == 2, "One cherry leaf item restores the same nutrition as the block");
        c.assertTrue(player.hasStatusEffect(StatusEffects.POISON) && cooldown.getRemainingTicks() == 10,
                "Cherry leaves poison without restarting the block cooldown");
        cooldown.modify(-10);
        var grass = new ItemStack(Items.GRASS);
        player.setStackInHand(Hand.MAIN_HAND, grass);
        grass.finishUsing(world, player);
        c.assertTrue(grass.isEmpty() && bite.isActive(), "Eating held grass does not trigger a grazing cooldown");
        player.discard(); c.complete();
    }

    private static ServerPlayerEntity createAmbushPlayer(TestContext c, String name) {
        var world = c.getWorld();
        var player = new ServerPlayerEntity(world.getServer(), world,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), name));
        world.getServer().getPlayerManager().onPlayerConnect(new ClientConnection(NetworkSide.SERVERBOUND), player);
        player.changeGameMode(GameMode.SURVIVAL);
        return player;
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void predatorAmbushResetsAndWaitsForClearArea(TestContext c) throws Exception {
        var world = c.getWorld();
        var player = createAmbushPlayer(c, "ambush-test");
        // Keep the 32-block scan clear of the other tests' animals.
        var center = c.getAbsolutePos(new BlockPos(4, 48, 4));
        player.setPosition(Vec3d.ofBottomCenter(center));
        var area = player.getBoundingBox().expand(4);
        var floor = BlockPos.iterate(center.add(-3, -1, -3), center.add(3, -1, 3));
        var walls = BlockPos.stream(center.add(-1, 0, -1), center.add(1, 3, 1))
                .filter(p -> p.getX() != center.getX() || p.getZ() != center.getZ())
                .map(BlockPos::toImmutable).toList();
        var spawning = world.getGameRules().get(GameRules.DO_MOB_SPAWNING);
        boolean previous = spawning.get();
        spawning.set(true, world.getServer());
        try {
            for (int stage : new int[]{2, 3}) {
                var id = "form_sika_deer_" + stage + "_predator_spawn";
                var holder = PowerHolderComponent.KEY.get(player);
                holder.addPower(PowerTypeRegistry.get(identifier(id)), identifier("deer_test"));
                var timer = TimerPower.getTimerPower(player, identifier("sika_deer_" + stage + "_ambush"));
                c.assertTrue(timer != null, "Missing ambush timer for stage " + stage);
                var bear = c.spawnEntity(EntityType.POLAR_BEAR, new BlockPos(5, 48, 4));
                try {
                    bear.setPosition(player.getPos().add(0, 32, 0));
                    timer.setTime(timer.maxTime);
                    timer.tick();
                    c.assertTrue(timer.getTime() == 0, "A passive predator at 32 blocks must clear even a full timer");
                    timer.tick();
                    c.assertTrue(timer.getTime() == 0, "No accumulation while a predator is present");
                    bear.setPosition(player.getPos().add(0, 33, 0));
                    timer.tick();
                    c.assertTrue(timer.getTime() == 1, "Time starts from zero once the last predator leaves");
                } finally {
                    bear.discard();
                }

                // Force a full pack on a small platform; keep the real action and its timer binding.
                try (var reader = world.getServer().getResourceManager().getResourceOrThrow(
                        identifier("powers/" + id + ".json")).getReader()) {
                    var ambush = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("ambush");
                    var action = ambush.getAsJsonObject("entity_action");
                    int step = action.get("step_ticks").getAsInt();
                    c.assertTrue(step == (stage == 2 ? 100 : 135) && ambush.get("interval").getAsInt() == step
                                    && timer.maxTime == (stage == 2 ? 200 : 160) * step,
                            "Stage " + stage + " must keep its roll schedule and maximum number of chance steps");
                    action.addProperty("chance_per_step", 1.0);
                    action.addProperty("min_distance", 1.5);
                    action.addProperty("max_distance", 3.5);
                    action.addProperty("min_count", 2);
                    var types = action.getAsJsonArray("entity_types");
                    types.remove(stage == 2 ? 1 : 0);
                    var spawn = ApoliDataTypes.ENTITY_ACTION.read(action);
                    timer.setTime(step);
                    player.getRandom().setSeed(42);
                    spawn.accept(player);
                    c.assertTrue(timer.getTime() == step, "No ground: retain the accumulated chance");
                    floor.forEach(pos -> world.setBlockState(pos, Blocks.STONE.getDefaultState()));
                    walls.forEach(pos -> world.setBlockState(pos, Blocks.STONE.getDefaultState()));
                    spawn.accept(player);
                    c.assertTrue(timer.getTime() == step, "No line of sight: retain the accumulated chance");
                    walls.forEach(pos -> world.setBlockState(pos, Blocks.AIR.getDefaultState()));
                    spawn.accept(player);
                    var wolves = world.getEntitiesByClass(WolfEntity.class, area, wolf -> true);
                    c.assertTrue(wolves.size() == 2 && timer.getTime() == 0, "One pack must spawn and reset the timer");
                    for (var wolf : wolves) {
                        c.assertTrue(wolf.getTarget() == player && wolf.canSee(player), "Ambushers must see and target the player");
                        var absorption = wolf.getStatusEffect(StatusEffects.ABSORPTION);
                        var strength = wolf.getStatusEffect(StatusEffects.STRENGTH);
                        c.assertTrue(absorption != null && absorption.isInfinite() && absorption.getAmplifier() == 2
                                && wolf.getAbsorptionAmount() == 12, "Absorption III must grant 12 absorption points at spawn");
                        c.assertTrue(strength != null && strength.isInfinite() && strength.getAmplifier() == 0,
                                "Each ambusher must have permanent Strength I");
                    }
                    c.assertTrue(wolves.get(0).getStatusEffect(StatusEffects.STRENGTH) != wolves.get(1).getStatusEffect(StatusEffects.STRENGTH),
                            "Pack members must have independent effect instances");
                    c.assertTrue(!player.hasStatusEffect(StatusEffects.ABSORPTION) && !player.hasStatusEffect(StatusEffects.STRENGTH),
                            "Spawn effects belong to the predators, not the player");
                    timer.setTime(step);
                    spawn.accept(player);
                    c.assertTrue(timer.getTime() == 0 && world.getEntitiesByClass(WolfEntity.class, area, wolf -> true).size() == 2,
                            "An existing pack must block another roll even before the next timer tick");

                    var first = wolves.get(0);
                    var saved = first.writeNbt(new NbtCompound());
                    wolves.forEach(WolfEntity::discard);
                    var restored = (WolfEntity) first.getType().create(world);
                    restored.readNbt(saved);
                    restored.stopAnger();
                    var bones = new ItemStack(Items.BONE, 2);
                    player.setStackInHand(Hand.MAIN_HAND, bones);
                    restored.interactMob(player, Hand.MAIN_HAND);
                    c.assertTrue(!restored.isTamed() && bones.getCount() == 2,
                            "Even a calm, reloaded ambusher must reject bones");
                    restored.checkDespawn();
                    c.assertTrue(!restored.isRemoved(), "Nearby ambushers stay");
                    restored.setPosition(player.getPos().add(0, 500, 0));
                    restored.checkDespawn();
                    c.assertTrue(restored.isRemoved(), "Distant ambushers despawn after reload");

                    action.remove("status_effects");
                    timer.setTime(step);
                    ApoliDataTypes.ENTITY_ACTION.read(action).accept(player);
                    var unbuffed = world.getEntitiesByClass(WolfEntity.class, area, wolf -> true);
                    c.assertTrue(unbuffed.size() == 2 && unbuffed.stream().noneMatch(wolf ->
                                    wolf.hasStatusEffect(StatusEffects.ABSORPTION) || wolf.hasStatusEffect(StatusEffects.STRENGTH)),
                            "Omitting status_effects must still spawn normal mobs");
                } finally {
                    world.getEntitiesByClass(WolfEntity.class, area, wolf -> true).forEach(WolfEntity::discard);
                    walls.forEach(pos -> world.setBlockState(pos, Blocks.AIR.getDefaultState()));
                    floor.forEach(pos -> world.setBlockState(pos, Blocks.AIR.getDefaultState()));
                }
            }
        } finally {
            spawning.set(previous, world.getServer());
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void petsIgnoreWildPackAggroButStillDefend(TestContext c) {
        var player = createAmbushPlayer(c, "deer-pet-test");
        var wild = c.spawnEntity(EntityType.WOLF, 2, 96, 2);
        var packmate = c.spawnEntity(EntityType.WOLF, 3, 96, 2);
        var pet = c.spawnEntity(EntityType.WOLF, 4, 96, 2);
        var otherPet = c.spawnEntity(EntityType.WOLF, 5, 96, 2);
        try {
            player.setPosition(wild.getPos().add(0, 0, 2));
            PowerHolderComponent.KEY.get(player).addPower(
                    PowerTypeRegistry.get(identifier("form_sika_deer_predator_hostile")), identifier("deer_test"));
            pet.setOwner(player);
            otherPet.setTamed(true);
            otherPet.setOwnerUuid(java.util.UUID.randomUUID()); // Offline owner.
            wild.setTarget(player);
            pet.tickMovement();
            c.assertTrue(pet.getTarget() == null && !pet.hasAngerTime(), "Being hunted does not anger the owner's pet");

            wild.setAttacker(player);
            new RevengeGoal(wild).setGroupRevenge().start();
            c.assertTrue(packmate.getTarget() == player && pet.getTarget() == null && otherPet.getTarget() == null,
                    "Only wild wolves answer the wild pack's revenge call");
            pet.setTarget(player);
            pet.setAngryAt(player.getUuid());
            pet.chooseRandomAngerTime();
            pet.tickMovement();
            c.assertTrue(pet.getTarget() == null && pet.getAngryAt() == null && !pet.hasAngerTime(),
                    "A stale target cannot lock the dog in anger at its owner");

            player.age++;
            player.setAttacker(wild);
            var defend = new TrackOwnerAttackerGoal(pet);
            c.assertTrue(defend.canStart(), "A dog can defend its deer owner");
            defend.start();
            pet.tickMovement();
            c.assertTrue(pet.getTarget() == wild && pet.hasAngerTime(), "The dog fights the attacking wolf");
            wild.kill();
            wild.discard();
            pet.tickMovement();
            c.assertTrue(pet.getTarget() == null && !pet.hasAngerTime(), "Anger ends once the attacker is gone");

            otherPet.damage(otherPet.getDamageSources().playerAttack(player), 1);
            new RevengeGoal(otherPet).start();
            otherPet.tickMovement();
            c.assertTrue(otherPet.getTarget() == player && otherPet.hasAngerTime(), "The victim can still retaliate");

            var ordinary = EntityType.WOLF.create(c.getWorld());
            ordinary.setPosition(player.getPos().add(0, 500, 0));
            ordinary.checkDespawn();
            var bone = new ItemStack(Items.BONE);
            player.setStackInHand(Hand.MAIN_HAND, bone);
            ordinary.interactMob(player, Hand.MAIN_HAND);
            c.assertTrue(!ordinary.isRemoved() && bone.isEmpty(), "Ordinary wild wolves remain and accept bones");
        } finally {
            wild.discard();
            packmate.discard();
            pet.discard();
            otherPet.discard();
            player.discard();
        }
        c.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void courageCountsPursuers(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        player.setPosition(c.getAbsolute(new Vec3d(1.5, 1, 1.5)));
        var holder = PowerHolderComponent.KEY.get(player);
        for (var path : new String[]{"brave_bar", "predator_brave_down"}) {
            holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_" + path)), identifier("deer_test"));
        }
        var bar = ManaUtils.getManaComponent(player);
        var scan = (ActionOverTimePower)holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_predator_brave_down_scan")));
        var wolf = c.spawnEntity(EntityType.WOLF, new BlockPos(2, 1, 2));
        var bear = c.spawnEntity(EntityType.POLAR_BEAR, new BlockPos(3, 1, 2));
        var pet = c.spawnEntity(EntityType.WOLF, new BlockPos(4, 1, 2));
        pet.setOwner(player);
        pet.setTarget(player); // Simulate a stale target even after the wild pack disengages.
        c.assertTrue(pet.isTamed() && pet.getTarget() == player, "A tamed wolf still references the player");
        wolf.setTarget(player); bear.setTarget(player); bar.setMana(60);
        scan.tick(); // Arm the interval, then evaluate one interval at a time.
        player.age += 20; scan.tick();
        c.assertTrue(bar.getMana() == 50, "Only the wild wolf and bear cost courage, not the pet");
        wolf.setTarget(null); player.age += 20; scan.tick();
        c.assertTrue(bar.getMana() == 45, "One remaining predator costs 5 courage");
        bear.setTarget(null); player.age += 20; scan.tick();
        c.assertTrue(bar.getMana() == 50, "Recover 5 courage once only the pet still targets the player");
        pet.discard();

        var summoner = c.createMockCreativeServerPlayerInWorld();
        summoner.setPosition(player.getPos());
        var ownSpirit = MinionRegister.SpawnMinion(MinionRegister.ANUBIS_WOLF_MINION, c.getWorld(), player.getBlockPos(), player);
        var otherSpirit = MinionRegister.SpawnMinion(MinionRegister.ANUBIS_WOLF_MINION, c.getWorld(), wolf.getBlockPos(), summoner);
        c.assertTrue(ownSpirit != null && otherSpirit != null, "Both players summoned wolf spirits");
        try {
            ownSpirit.setTarget(player);
            otherSpirit.setTarget(bear);
            player.age += 20; scan.tick();
            c.assertTrue(bar.getMana() == 55, "Own spirits and spirits chasing someone else do not stop recovery");
            otherSpirit.setTarget(player);
            player.age += 20; scan.tick();
            c.assertTrue(bar.getMana() == 50, "Another player's pursuing wolf spirit drains 5 courage");
        } finally {
            ownSpirit.discard();
            otherSpirit.discard();
            summoner.discard();
        }

        holder.addPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block")), identifier("deer_test"));
        var held = (CooldownPower) holder.getPower(PowerTypeRegistry.get(identifier("form_sika_deer_3_antler_block_held")));
        held.use();
        player.age += 20; scan.tick();
        c.assertTrue(bar.getMana() == 50, "Antler guard pauses natural recovery without a pursuer");
        wolf.setTarget(player);
        player.age += 20; scan.tick();
        c.assertTrue(bar.getMana() == 45, "Predators still drain courage during antler guard");
        wolf.setTarget(null);
        held.modify(-held.getRemainingTicks());
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.SHIELD));
        player.setCurrentHand(Hand.MAIN_HAND);
        player.age += 20; scan.tick();
        c.assertTrue(player.isUsingItem() && bar.getMana() == 50, "Recovery resumes with only a vanilla shield raised");
        bar.setManaTypeID(ManaRegistries.WEB_RESOURCE);
        player.age += 20; scan.tick();
        c.assertTrue(bar.getMana() == 50, "Courage recovery cannot refill a different mana type");
        wolf.setTarget(player);
        player.age += 20; scan.tick();
        c.assertTrue(bar.getMana() == 50, "Pursuit cannot consume a different mana type");
        bear.discard(); wolf.discard(); player.discard(); c.complete();
    }
}
