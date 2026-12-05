package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity;

import net.minecraft.entity.EntityType;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.axolotl.TransformativeAxolotlEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.bat.TransformativeBatEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer.TransformativeDeerEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.ocelot.TransformativeOcelotEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.spider.TransformativeSpiderEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.wolf.TransformativeWolfEntity;
import net.onixary.shapeShifterCurseFabric.util.EntityAttributeRegister;

import java.util.HashMap;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.*;

public class RegTransformativeEntity {
    // 突然想在拓展整个好玩的玩具 预先留一个API
    public static final HashMap<EntityType<?>, EntityType<?>> NormalMobTMobMap = new HashMap<>();
    public static final HashMap<EntityType<?>, EntityType<?>> TMobNormalMobMap = new HashMap<>();
    public static void registerTMobLink(EntityType<?> normalMob, EntityType<?> tMob) {
        NormalMobTMobMap.put(normalMob, tMob);
        TMobNormalMobMap.put(tMob, normalMob);
    }

    static {
        registerTMobLink(EntityType.BAT, T_BAT);
        registerTMobLink(EntityType.AXOLOTL, T_AXOLOTL);
        registerTMobLink(EntityType.OCELOT, T_OCELOT);
        registerTMobLink(EntityType.WOLF, T_WOLF);
        registerTMobLink(EntityType.SPIDER, T_SPIDER);
    }


    public static void register() {
        // Reg custom entities model and renderer
        // bat
        EntityAttributeRegister.register(T_BAT, TransformativeBatEntity::createAttributes);
        // axolotl
        EntityAttributeRegister.register(T_AXOLOTL, TransformativeAxolotlEntity::createAttributes);
        // ocelot
        EntityAttributeRegister.register(T_OCELOT, TransformativeOcelotEntity::createAttributes);

        EntityAttributeRegister.register(T_WOLF, TransformativeWolfEntity::createAttributes);

        EntityAttributeRegister.register(T_SPIDER, TransformativeSpiderEntity::createAttributes);

        EntityAttributeRegister.register(T_DEER, TransformativeDeerEntity::createAttributes);

        // obsolete, use vanilla spawning logic
        // handle entity spawn
        /*ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if(!entity.hasCustomName()){
                if (entity instanceof BatEntity) {
                    TBatSpawnHandler((BatEntity) entity, world);
                }
                else if (entity instanceof AxolotlEntity) {
                    if(!((AxolotlEntity) entity).isFromBucket()){
                        TAxolotlSpawnHandler((AxolotlEntity) entity, world);
                    }
                }
                else if (entity instanceof OcelotEntity) {
                    TOcelotSpawnHandler((OcelotEntity) entity, world);
                }
            }
        });*/
    }

    /*private static void TBatSpawnHandler(BatEntity entity, World serverWorld) {
        if (serverWorld.getRandom().nextFloat() < CONFIG.transformativeBatSpawnChance()) {
            TransformativeBatEntity customBat = new TransformativeBatEntity(
                    T_BAT, serverWorld
            );
            customBat.refreshPositionAndAngles(
                    entity.getX(), entity.getY(), entity.getZ(),
                    entity.getYaw(), entity.getPitch()
            );
            serverWorld.spawnEntity(customBat);
            entity.discard(); // 移除原版蝙蝠
        }
    }

    private static void TAxolotlSpawnHandler(AxolotlEntity entity, World serverWorld) {
        if (serverWorld.getRandom().nextFloat() < CONFIG.transformativeAxolotlSpawnChance()) {
            TransformativeAxolotlEntity customAxolotl = new TransformativeAxolotlEntity(
                    T_AXOLOTL, serverWorld
            );
            customAxolotl.refreshPositionAndAngles(
                    entity.getX(), entity.getY(), entity.getZ(),
                    entity.getYaw(), entity.getPitch()
            );
            serverWorld.spawnEntity(customAxolotl);
            entity.discard();
        }
    }

    private static void TOcelotSpawnHandler(OcelotEntity entity, World serverWorld) {
        if (serverWorld.getRandom().nextFloat() < CONFIG.transformativeOcelotSpawnChance()) {
            TransformativeOcelotEntity customOcelot = new TransformativeOcelotEntity(
                    T_OCELOT, serverWorld
            );
            customOcelot.refreshPositionAndAngles(
                    entity.getX(), entity.getY(), entity.getZ(),
                    entity.getYaw(), entity.getPitch()
            );
            serverWorld.spawnEntity(customOcelot);
            entity.discard();
        }
    }*/
}
