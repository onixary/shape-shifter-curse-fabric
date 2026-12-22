package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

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
}
