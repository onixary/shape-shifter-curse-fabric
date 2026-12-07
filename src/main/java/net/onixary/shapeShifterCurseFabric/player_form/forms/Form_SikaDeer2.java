package net.onixary.shapeShifterCurseFabric.player_form.forms;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateEnum;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_form.NormalForm;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Form_SikaDeer2 extends NormalForm {
    public Form_SikaDeer2(Identifier formID) {
        super(formID);
    }

//    @Override
//    public @Nullable AbstractAnimStateController getAnimStateController(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier animStateID) {
//        @Nullable AnimStateEnum animStateEnum = AnimStateEnum.getStateEnum(animStateID);
//        if (animStateEnum != null) {
//            switch (animStateEnum) {
//                case ANIM_STATE_IDLE:
//                    return Form_FamiliarFox2.IDLE_CONTROLLER;
//                case ANIM_STATE_RIDE:
//                    return Form_SnowFox2.RIDE_CONTROLLER;
//                default:
//                    return null;
//            }
//        }
//        return super.getAnimStateController(player, animSystemData, animStateID);
//    }
}
