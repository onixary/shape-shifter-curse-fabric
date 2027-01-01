package net.onixary.shapeShifterCurseFabric.player_form.ability;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.*;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class PlayerAbilityUtils {
    public static final Identifier PowerSource = ShapeShifterCurseFabric.identifier("form_power_engine");

    public static final Identifier PRE_PHASE = ShapeShifterCurseFabric.identifier("pre");
    public static final Identifier ON_PHASE = ShapeShifterCurseFabric.identifier("on");
    public static final Identifier AFTER_PHASE = ShapeShifterCurseFabric.identifier("after");
    public static final Identifier END_PHASE = ShapeShifterCurseFabric.identifier("end");

    @FunctionalInterface
    public static interface ModifyLayerCalc {
        void modifyLayerCalc(PowerCalcContext context, PlayerEntity player);
    }

    @FunctionalInterface
    public static interface ModifyApplyPowerSetPreDiff {
        void modifyApplyPowerSetPreDiff(PowerSet now, PowerSet target, PlayerEntity player);
    }

    @FunctionalInterface
    public static interface ModifyApplyPowerSet {
        void modifyApplyPowerSet(PowerSet now, PowerSet target, PowerSet addPowerSet, PowerSet removePowerSet, PlayerEntity player);
    }

    // 用于修改Context的ModifyLayer 只能修改PowerCalcContext.layers 修改别的可能会炸
    public static final Event<ModifyLayerCalc> MODIFY_LAYER_ADD_STAGE =
            EventFactory.createWithPhases(
                    ModifyLayerCalc.class,
                    callbacks -> (context, player) -> {
                        for (ModifyLayerCalc callback : callbacks) {
                            callback.modifyLayerCalc(context, player);
                        }
                    },
                    PRE_PHASE, ON_PHASE, AFTER_PHASE, END_PHASE,
                    Event.DEFAULT_PHASE
            );

    // 这3个只能修改PowerCalcContext.powerMap 和上面的一样 改别的可能会炸
    public static final Event<ModifyLayerCalc> MODIFY_LAYER_CALC_PRE =
            EventFactory.createArrayBacked(ModifyLayerCalc.class, callbacks -> (context, player) -> {
                for (ModifyLayerCalc callback : callbacks) {
                    callback.modifyLayerCalc(context, player);
                }
            });

    public static final Event<ModifyLayerCalc> MODIFY_LAYER_CALC_AFTER =
            EventFactory.createArrayBacked(ModifyLayerCalc.class, callbacks -> (context, player) -> {
                for (ModifyLayerCalc callback : callbacks) {
                    callback.modifyLayerCalc(context, player);
                }
            });

    public static final Event<ModifyLayerCalc> MODIFY_LAYER_CALC_END =
            EventFactory.createArrayBacked(ModifyLayerCalc.class, callbacks -> (context, player) -> {
                for (ModifyLayerCalc callback : callbacks) {
                    callback.modifyLayerCalc(context, player);
                }
            });


    public static final Event<ModifyApplyPowerSetPreDiff> MODIFY_APPLY_POWER_SET_PRE_DIFF =
            EventFactory.createWithPhases(
                    ModifyApplyPowerSetPreDiff.class,
                    callbacks -> (now, target, player) -> {
                        for (ModifyApplyPowerSetPreDiff callback : callbacks) {
                            callback.modifyApplyPowerSetPreDiff(now, target, player);
                        }
                    },
                    PRE_PHASE, ON_PHASE, AFTER_PHASE, END_PHASE,
                    Event.DEFAULT_PHASE
            );

    public static final Event<ModifyApplyPowerSet> MODIFY_APPLY_POWER_SET =
            EventFactory.createWithPhases(
                    ModifyApplyPowerSet.class,
                    callbacks -> (now, target, add, remove, player) -> {
                        for (ModifyApplyPowerSet callback : callbacks) {
                            callback.modifyApplyPowerSet(now, target, add, remove, player);
                        }
                    },
                    PRE_PHASE, ON_PHASE, AFTER_PHASE, END_PHASE,
                    Event.DEFAULT_PHASE
            );



    public static void applyPowerSet(@NotNull PlayerEntity player, @NotNull PowerSet powerSet) {
        PowerSet current = new PowerSet();
        current.loadFormPlayer(player);
        MODIFY_APPLY_POWER_SET_PRE_DIFF.invoker().modifyApplyPowerSetPreDiff(current, powerSet, player);
        Pair<PowerSet, PowerSet> ARData = current.getDiff(powerSet);
        PowerSet add = ARData.getLeft();
        PowerSet remove = ARData.getRight();
        MODIFY_APPLY_POWER_SET.invoker().modifyApplyPowerSet(current, powerSet, add, remove, player);
        for (Identifier power : add.powers) {
            FormUtils.applyPower(player, power, PowerSource);
        }
        for (Identifier power : remove.powers) {
            FormUtils.removePower(player, power, PowerSource);
        }
        PowerHolderComponent.KEY.sync(player);
    }

    public static void reApplyPower(@NotNull PlayerEntity player) {
        applyPowerSet(player, PowerCalcContext.calc(player));
    }

    public static void processMultiplePower(PowerSet now, PowerSet target, PlayerEntity player) {
        Set<Identifier> expanded = collectMultipleSubPowersRecursively(target.powers);
        if (expanded.isEmpty()) return;
        Set<Identifier> existing = new HashSet<>(target.powers);
        for (Identifier id : expanded) {
            if (!PowerTypeRegistry.contains(id)) continue;
            if (existing.add(id)) {
                target.powers.add(id);
            }
        }
    }

    public static Set<Identifier> collectMultipleSubPowersRecursively(Collection<Identifier> powerIds) {
        Set<Identifier> subPowers = new HashSet<>();
        Set<Identifier> visited = new HashSet<>();
        Deque<Identifier> queue = new ArrayDeque<>(powerIds);
        while (!queue.isEmpty()) {
            Identifier id = queue.poll();
            if (!visited.add(id)) continue;
            if (!PowerTypeRegistry.contains(id)) continue;
            PowerType<?> powerType = PowerTypeRegistry.get(id);
            if (powerType == null) continue;
            if (powerType instanceof PowerTypeReference<?> ref) {
                powerType = ref.getReferencedPowerType();
            }
            if (powerType instanceof MultiplePowerType<?> multiple) {
                for (Identifier subId : multiple.getSubPowers()) {
                    subPowers.add(subId);
                    queue.add(subId);
                }
            }
        }
        return subPowers;
    }

    public static void __mountSSCEvent() {
        FormModifyLayer.mountEvents();
        SubFormModifyLayer.mountEvents();
        PerkModifyLayer.mountEvents();
        AccessoryModifyLayer.mountEvents();
        MODIFY_APPLY_POWER_SET_PRE_DIFF.register(ON_PHASE, PlayerAbilityUtils::processMultiplePower);  // 解压target的复合power
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new ModifyLayerLoader());
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new AccessoryDataLoader());
    }
}
