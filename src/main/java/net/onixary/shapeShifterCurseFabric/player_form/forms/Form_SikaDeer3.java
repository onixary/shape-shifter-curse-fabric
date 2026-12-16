package net.onixary.shapeShifterCurseFabric.player_form.forms;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimRegistries;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateController.ConditionAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.*;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateEnum;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimUtils;
import net.onixary.shapeShifterCurseFabric.player_form.NormalForm;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Form_SikaDeer3 extends NormalForm {
    public Form_SikaDeer3(Identifier formID) {
        super(formID);
    }

    public static final AnimUtils.AnimationHolderData ANIM_IDLE = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_idle"));
    public static final AnimUtils.AnimationHolderData ANIM_SNEAK_IDLE = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_sneak_idle"));
    public static final AnimUtils.AnimationHolderData ANIM_WALK = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_walk"), 1.2f, 2);
    public static final AnimUtils.AnimationHolderData ANIM_SNEAK_WALK = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_sneak_walk"));
    public static final AnimUtils.AnimationHolderData ANIM_RUN = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_run"), 2.7f);
    public static final AnimUtils.AnimationHolderData ANIM_FLOAT = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_float"));
    public static final AnimUtils.AnimationHolderData ANIM_SWIM = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_swim"));
    public static final AnimUtils.AnimationHolderData ANIM_DIG = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_dig"));
    public static final AnimUtils.AnimationHolderData ANIM_JUMP = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_jump"), 2.0f, 4);
    public static final AnimUtils.AnimationHolderData ANIM_SPRINT_JUMP = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_sprint_jump"));
    public static final AnimUtils.AnimationHolderData ANIM_CLIMB = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_climb"));
    public static final AnimUtils.AnimationHolderData ANIM_CLIMB_IDLE = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_climb_idle"));
    public static final AnimUtils.AnimationHolderData ANIM_FALL = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_fall"), 1.0f, 4);
    public static final AnimUtils.AnimationHolderData ANIM_ATTACK = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_attack"));
    public static final AnimUtils.AnimationHolderData ANIM_SHIELDING = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_shielding"));
    public static final AnimUtils.AnimationHolderData ANIM_SLEEP = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_sleep"));
    public static final AnimUtils.AnimationHolderData ANIM_ELYTRA_FLY = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_elytra_fly"));
    public static final AnimUtils.AnimationHolderData ANIM_RIDE = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_ride"));
    public static final AnimUtils.AnimationHolderData ANIM_TRANSFORM_BEFORE = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_on_transform_before"));
    public static final AnimUtils.AnimationHolderData ANIM_TRANSFORM_AFTER = new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("sika_deer_3_on_transform_after"));

    public static final AbstractAnimStateController IDLE_CONTROLLER = new WithSneakAnimController(ANIM_IDLE, ANIM_SNEAK_IDLE);
    public static final AbstractAnimStateController WALK_CONTROLLER = new WithSneakAnimController(ANIM_WALK, ANIM_SNEAK_WALK);
    public static final AbstractAnimStateController SPRINT_CONTROLLER = new WithSneakAnimController(ANIM_RUN, ANIM_SNEAK_WALK);
    public static final AbstractAnimStateController SWIM_CONTROLLER = new SwimAnimController(ANIM_FLOAT, ANIM_SWIM);
    public static final AbstractAnimStateController MINING_CONTROLLER = new OneAnimController(ANIM_DIG);
    public static final AbstractAnimStateController ATTACK_CONTROLLER = new OneAnimController(ANIM_ATTACK);
    public static final AbstractAnimStateController SHIELDING_CONTROLLER = new OneAnimController(ANIM_SHIELDING);
    public static final AbstractAnimStateController SLEEP_CONTROLLER = new OneAnimController(ANIM_SLEEP);
    public static final AbstractAnimStateController FALL_FLYING_CONTROLLER = new OneAnimController(ANIM_ELYTRA_FLY);
    public static final AbstractAnimStateController CLIMB_CONTROLLER = new ClimbAnimController(ANIM_CLIMB_IDLE, ANIM_CLIMB);
    public static final AbstractAnimStateController JUMP_CONTROLLER = new ConditionAnimController(
            List.of(new Pair<>((player, data) -> data.sprintingAtTakeoff, ANIM_SPRINT_JUMP)), ANIM_JUMP);
    public static final AbstractAnimStateController FALL_CONTROLLER = new OneAnimController(ANIM_FALL);
    public static final AbstractAnimStateController USE_ITEM_CONTROLLER = new UseItemAnimControllerPro(ANIM_IDLE, ANIM_IDLE, ANIM_SNEAK_IDLE, ANIM_SNEAK_WALK);
    public static final AbstractAnimStateController RIDE_CONTROLLER = new RideAnimController(ANIM_SNEAK_IDLE, ANIM_RIDE);
    public static final AbstractAnimStateController TRANSFORM_BEFORE_CONTROLLER = new OneAnimController(ANIM_TRANSFORM_BEFORE);
    public static final AbstractAnimStateController TRANSFORM_AFTER_CONTROLLER = new OneAnimController(ANIM_TRANSFORM_AFTER);

    @Override
    public @NotNull AbstractAnimStateController getTransformAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, boolean isTo) {
        return isTo ? TRANSFORM_AFTER_CONTROLLER : TRANSFORM_BEFORE_CONTROLLER;
    }

    @Override
    public @Nullable AbstractAnimStateController getAnimStateController(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier animStateID) {
        if (AnimStateEnum.isTransformState(animStateID)) return null;
        @Nullable AnimStateEnum animStateEnum = AnimStateEnum.getStateEnum(animStateID);
        if (animStateEnum != null) {
            switch (animStateEnum) {
                case ANIM_STATE_SLEEP:
                    return SLEEP_CONTROLLER;
                case ANIM_STATE_CLIMB:
                    return CLIMB_CONTROLLER;
                case ANIM_STATE_FALL:
                    return FALL_CONTROLLER;
                case ANIM_STATE_JUMP:
                    return JUMP_CONTROLLER;
                case ANIM_STATE_RIDE:
                    return RIDE_CONTROLLER;
                case ANIM_STATE_SWIM:
                    return SWIM_CONTROLLER;
                case ANIM_STATE_USE_ITEM:
                    return USE_ITEM_CONTROLLER;
                case ANIM_STATE_BLOCK_SHIELD:
                    return SHIELDING_CONTROLLER;
                case ANIM_STATE_WALK:
                    return WALK_CONTROLLER;
                case ANIM_STATE_SPRINT:
                    return SPRINT_CONTROLLER;
                case ANIM_STATE_IDLE:
                    return IDLE_CONTROLLER;
                case ANIM_STATE_MINING:
                    return MINING_CONTROLLER;
                case ANIM_STATE_ATTACK:
                    return ATTACK_CONTROLLER;
                case ANIM_STATE_FLYING:
                case ANIM_STATE_FALL_FLYING:
                    return FALL_FLYING_CONTROLLER;
                default:
                    return IDLE_CONTROLLER;
            }
        }
        return super.getAnimStateController(player, animSystemData, animStateID);
    }

    private AnimationHolder antlerBlockAnimation = AnimationHolder.EMPTY;

    @Override
    public void registerPowerAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData) {
        antlerBlockAnimation = ANIM_SHIELDING.build();
        super.registerPowerAnim(player, animSystemData);
    }

    @Override
    public @NotNull Pair<Boolean, @Nullable AnimationHolder> getPowerAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier powerAnimID) {
        if (powerAnimID.equals(AnimRegistries.POWER_ANIM_ANTLER_BLOCK)) {
            return new Pair<>(true, antlerBlockAnimation);
        }
        return super.getPowerAnim(player, animSystemData, powerAnimID);
    }
}
