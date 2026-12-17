package net.onixary.shapeShifterCurseFabric.player_form.forms;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.OneAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.RushJumpAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.SwimAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.WithSneakAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateEnum;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimUtils;
import net.onixary.shapeShifterCurseFabric.player_form.NormalForm;
import net.onixary.shapeShifterCurseFabric.util.integration.AnimItem;
import net.onixary.shapeShifterCurseFabric.util.integration.CarryOnIntegration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Form_Axolotl3 extends NormalForm {
    public Form_Axolotl3(Identifier formID) {
        super(formID);
    }
    public static final AnimUtils.AnimationHolderData ANIM_SLEEP =
            new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_sleep"));


    public static final AbstractAnimStateController SWIM_CONTROLLER = new SwimAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_swimming_idle")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_swimming")));
    public static final AbstractAnimStateController IDLE_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_idle")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling_idle")));
    public static final AbstractAnimStateController WALK_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_walk")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling")));
    public static final AbstractAnimStateController SPRINT_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_run")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling")));
    public static final AbstractAnimStateController JUMP_CONTROLLER = new RushJumpAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_jump")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_jump")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_rush_jump"), 1.0f, 10), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_jump")));
    public static final AbstractAnimStateController FALL_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_jump")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling_idle")));
    public static final AbstractAnimStateController ATTACK_CONTROLLER = new WithSneakAnimController(null, new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_attack_once")));
    public static final AbstractAnimStateController MINING_CONTROLLER = new WithSneakAnimController(null, new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_tool_swing")));
    public static final AbstractAnimStateController FLYING_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_creative_flight")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling_idle")));
    public static final AbstractAnimStateController SLEEP_CONTROLLER = new OneAnimController(ANIM_SLEEP);
    public static final AbstractAnimStateController CRAWL_CONTROLLER = new OneAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_idle")));
    public static final AbstractAnimStateController USE_VANILLA_CONTROLLER = new OneAnimController((AnimUtils.AnimationHolderData) null);

    @Override
    public @Nullable AbstractAnimStateController getAnimStateController(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier animStateID) {
        if (AnimStateEnum.isTransformState(animStateID)) return null;
        @Nullable AnimStateEnum animStateEnum = AnimStateEnum.getStateEnum(animStateID);
        Item holdItem = player.getMainHandStack().getItem();
        List<AnimItem.AnimItemTag> animItemTags = AnimItem.getAnimItemTags(holdItem);
        if (animStateEnum != null) {
            if (
                    !player.isSneaking() && (
                            CarryOnIntegration.isInCarryingAnimation(player) ||
                            (animItemTags != null && !animItemTags.isEmpty() && animItemTags.contains(AnimItem.NoAnimItemTag))
                    )
            ) {
                // 奇怪了 我当时给这3个写switch时应该是让这3种情况忽略拔刀剑动画的 我竟然没测出来
                return switch (animStateEnum) {
                    case ANIM_STATE_SWIM -> SWIM_CONTROLLER;
                    case ANIM_STATE_SLEEP -> SLEEP_CONTROLLER;
                    case ANIM_STATE_CRAWL -> CRAWL_CONTROLLER;
                    default -> USE_VANILLA_CONTROLLER;
                };
            }
            else {
                return switch (animStateEnum) {
                    case ANIM_STATE_SWIM -> SWIM_CONTROLLER;
                    case ANIM_STATE_IDLE -> IDLE_CONTROLLER;
                    case ANIM_STATE_WALK -> WALK_CONTROLLER;
                    case ANIM_STATE_SPRINT -> SPRINT_CONTROLLER;
                    case ANIM_STATE_JUMP -> JUMP_CONTROLLER;
                    case ANIM_STATE_FALL -> FALL_CONTROLLER;
                    case ANIM_STATE_ATTACK -> ATTACK_CONTROLLER;
                    case ANIM_STATE_MINING -> MINING_CONTROLLER;
                    case ANIM_STATE_FLYING -> FLYING_CONTROLLER;
                    case ANIM_STATE_SLEEP -> SLEEP_CONTROLLER;
                    case ANIM_STATE_CRAWL -> CRAWL_CONTROLLER;
                    case ANIM_STATE_USE_ITEM -> USE_VANILLA_CONTROLLER;
                    case ANIM_STATE_BLOCK_SHIELD -> USE_VANILLA_CONTROLLER;
                    default -> null;
                };
            }
        }
        return super.getAnimStateController(player, animSystemData, animStateID);
    }
}
