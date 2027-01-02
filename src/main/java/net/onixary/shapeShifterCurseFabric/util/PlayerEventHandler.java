package net.onixary.shapeShifterCurseFabric.util;

import io.github.apace100.apoli.component.PowerHolderComponent;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.additional_power.JumpEventCondition;
import net.onixary.shapeShifterCurseFabric.cursed_moon.CursedMoon;
import net.onixary.shapeShifterCurseFabric.minion.MinionRegister;
import net.onixary.shapeShifterCurseFabric.networking.ModPacketsS2CServer;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.skin.RegPlayerSkinComponent;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.player_form.utils.NeedCheckUsableForm;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import net.onixary.shapeShifterCurseFabric.status_effects.attachment.EffectManager;
import net.onixary.shapeShifterCurseFabric.status_effects.transformative_effects.TransformativeStatusInstance;
import net.onixary.shapeShifterCurseFabric.team.MobTeamManager;
import net.onixary.shapeShifterCurseFabric.util.util.Clearable;

public class PlayerEventHandler {
    public static void register() {
        // join event
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (handler.player.getWorld().isClient()) return;

            ServerPlayerEntity player = handler.player;

            RegPlayerSkinComponent.SKIN_SETTINGS.sync(player);
            // 成就仅一次触发 不如直接由成就系统管理是否为初次进入
            ShapeShifterCurseFabric.ON_FIRST_JOIN_WITH_MOD.trigger(player);



            server.execute(() -> {
                // 同步动态Form
                try {
                    ModPacketsS2CServer.updateDynamicForm(player);
                } catch (Exception e) {
                    ShapeShifterCurseFabric.LOGGER.error("Error sending update dynamic form: ", e);
                }
                // 数据升级
                try {
                    PlayerFormComponent component = PlayerFormComponent.COMPONENT.get(player);
                    int version = component.version;
                    if (version < 1) {
                        PowerHolderComponent holder = PowerHolderComponent.KEY.get(player);
                        if (holder instanceof Clearable clearable) clearable.shape_shifter_curse_fabric$clear();
                        component.version = 1;
                    }
                } catch (Exception e) {
                    ShapeShifterCurseFabric.LOGGER.error("Error upgrading player data: ", e);
                }
                try {
                    IForm form = FormUtils.getPlayerForm(player);
                    if (form instanceof NeedCheckUsableForm ncuf && !ncuf.IsPlayerCanUse(player)) {
                        FormUtils.applyFallback(player);
                    } else {
                        FormUtils._loadForm(player, form, false);
                    }
                } catch (Exception e) {
                    ShapeShifterCurseFabric.LOGGER.error("Error loading player form: ", e);
                    FormUtils.applyFallback(player);
                }
            });

            /* 重构后不需要了 仅用于参考旧实现逻辑
            // load attachment
            boolean hasAttachment = loadCurrentAttachment(server.getOverworld(), player);
            if(!hasAttachment) {
                resetAttachment(player);
            }
            else{
                ShapeShifterCurseFabric.LOGGER.info("Attachment loaded ");
            }
            ModPacketsS2CServer.sendSyncEffectAttachment(player, EffectManager.getOrCreateAttachment(player));
             */
            // 将 StatusEffectInstance 转换为 TransformativeStatusInstance
            EffectManager.ReloadPlayerEffect(player);

            // 修改为使用新的月相判定系统
            ServerWorld world = server.getOverworld();

            // 立即同步当前状态给玩家
            ModPacketsS2CServer.sendCursedMoonData(player, CursedMoon.isCursedMoonDay(world));

            // 添加延迟同步，确保客户端完全加载后再次发送状态
            // 延迟40个tick（2秒）再次同步
            // 反正都得延时2秒 先不在主线程处跑了 等新建的线程等完2秒后再切进主线程
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                // 在主线程中执行同步
                server.execute(() -> {
                    if (player.networkHandler != null && !player.isDisconnected()) {
                        ServerWorld currentWorld = player.getServerWorld();
                        ModPacketsS2CServer.sendCursedMoonData(player, CursedMoon.isCursedMoonDay(currentWorld));
                    }
                    PowerHolderComponent.KEY.sync(player);
                });
            }).start();

            // Set doDaylightCycle to true forced
            //server.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(true, server);

            // update team
            //PlayerTeamHandler.updatePlayerTeam(player);

            // 清空玩家召唤冷却
            MinionRegister.ResetPlayerCoolDown(player);

            // 清空玩家召唤物
            MinionRegister.DisSpawnAllMinion(player);
        });
        // copy event
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            // 仅在服务端执行
            if (newPlayer.getWorld().isClient()) return;

            copyTransformativeEffect(oldPlayer, newPlayer);
            copyFormData(oldPlayer, newPlayer);
            //PlayerTeamHandler.updatePlayerTeam(newPlayer);
        });

        // Origins的架构问题 等之后移除Origins后问题自然解决(因为快到这一步了 所以先这样吧 最好的打补丁方法是把那些修改挂到一个技术性powerSource上 但是既然都要移除Origins 先凑活用吧)
        // ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
        //     FormUtils._loadForm(newPlayer, FormUtils.getPlayerForm(newPlayer), true);
        // });

        //load event
        ServerWorldEvents.LOAD.register((server, world) -> {
            for (ServerPlayerEntity player : world.getPlayers()) {
                // IForm form = FormUtils.getPlayerForm(player);
                // if (form instanceof NeedCheckUsableForm ncuf && !ncuf.IsPlayerCanUse(player)) {
                //     FormUtils.applyFallback(player);
                // } else {
                //     FormUtils._loadForm(player, form, false);
                // }

                /* 重构后不需要了 仅用于参考旧实现逻辑
                // load attachment
                boolean hasAttachment = loadCurrentAttachment(server.getOverworld(), player);
                if(!hasAttachment) {
                    resetAttachment(player);
                }
                else{
                    ShapeShifterCurseFabric.LOGGER.info("Attachment loaded ");
                }
                ModPacketsS2CServer.sendSyncEffectAttachment(player, EffectManager.getOrCreateAttachment(player));
                 */
                // 将 StatusEffectInstance 转换为 TransformativeStatusInstance
                EffectManager.ReloadPlayerEffect(player);

                // 立即同步当前状态给玩家
                ModPacketsS2CServer.sendCursedMoonData(player, CursedMoon.isCursedMoonDay(world));

                // reset moon effect
                // CursedMoon.resetMoonEffect(player);

                // Set doDaylightCycle to true forced
                // 不应该这么操作 Mod应该没有这个权限去强行修改世界配置 这剥夺了玩家的选择性
                // server.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(true, server);
                MobTeamManager.registerTeam(world);
            }
        });

        /*
        关闭自动保存有原版保存机制保存(CCA将数据塞进玩家NBT 原版再把玩家NBT保存)
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (ServerWorld world : server.getWorlds()) {
                if (world.getRegistryKey() == World.OVERWORLD) {
                    ShapeShifterCurseFabric.LOGGER.info("Cursed moon data saved by server stop");
                    // 保存所有玩家状态
                    for (ServerPlayerEntity player : world.getPlayers()) {
                        PlayerNbtStorage.saveAll(world, player);
                    }
                }
            }
        });
         */

        ServerTickEvents.END_SERVER_TICK.register(server -> JumpEventCondition.tick());
    }

    private static void copyTransformativeEffect(ServerPlayerEntity oldPlayer, ServerPlayerEntity newPlayer) {
        /* 重构后不需要了 仅用于参考旧实现逻辑
        // transformative effect attachment
        PlayerEffectAttachment oldAttachment = oldPlayer.getAttached(EffectManager.EFFECT_ATTACHMENT);
        newPlayer.setAttached(EffectManager.EFFECT_ATTACHMENT, new PlayerEffectAttachment());
        PlayerEffectAttachment newAttachment = newPlayer.getAttached(EffectManager.EFFECT_ATTACHMENT);

        if (oldAttachment != null)  {
            newAttachment.currentToForm = oldAttachment.currentToForm;
            newAttachment.remainingTicks = oldAttachment.remainingTicks;
            newAttachment.currentEffect = oldAttachment.currentEffect;
        }

        // reapply potion effect
        // 从 oldAttachment 中获取要重新施加的效果
        StatusEffect effectToApply = oldAttachment != null ? oldAttachment.currentEffect : null;

        if (effectToApply != null) {
            ShapeShifterCurseFabric.LOGGER.info("re-apply potion effect here: {}", effectToApply.getName());
            // 我不建议在复制效果时先移除，除非有特殊视觉问题
            removeVisualEffects(newPlayer);

            newPlayer.addStatusEffect(new StatusEffectInstance(
                    effectToApply,          // 使用从旧玩家获取的效果
                    newAttachment.remainingTicks
            ));
        }
         */
        TransformativeStatusInstance transformativeStatusInstance = EffectManager.getTransformativeEffect(oldPlayer);
        if (transformativeStatusInstance == null) {
            return;
        }
        EffectManager.clearTransformativeEffect(newPlayer);
        newPlayer.addStatusEffect(transformativeStatusInstance);
    }

    private static void copyFormData(ServerPlayerEntity oldPlayer, ServerPlayerEntity newPlayer) {
        PlayerFormComponent oldComponent = PlayerFormComponent.COMPONENT.get(oldPlayer);
        PlayerFormComponent newComponent = PlayerFormComponent.COMPONENT.get(newPlayer);
        NbtCompound nbt = new NbtCompound();
        oldComponent.writeToNbt(nbt);
        newComponent.readFromNbt(nbt);
    }

    private static void handleEntityTeam(ServerWorld world){
        Scoreboard scoreboard = world.getScoreboard();
        Team sorceryTeam = scoreboard.getTeam(MobTeamManager.SORCERY_TEAM_NAME);
        for (Entity entity : world.iterateEntities()) {
            // Sorcery Team
            if (entity.getType() == EntityType.EVOKER
            || entity.getType() == EntityType.WITCH
            || entity.getType() == EntityType.VINDICATOR
            || entity.getType() == EntityType.PILLAGER
            || entity.getType() == EntityType.RAVAGER)
            {
                if (sorceryTeam != null) {
                    scoreboard.addPlayerToTeam(entity.getEntityName(), sorceryTeam);
                }
            }
        }
    }
}
