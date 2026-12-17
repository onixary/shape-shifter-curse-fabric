package net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateController;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.client.ShapeShifterCurseFabricClient;
import net.onixary.shapeShifterCurseFabric.data.StaticParams;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimRegistries;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimUtils;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.shapeShifterCurseFabric.player_form.utils.TransformManager;
// import net.onixary.shapeShifterCurseFabric.util.util.DataDumper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.MOD_ID;

public class TransformingController extends AbstractAnimStateController {
    public @Nullable AbstractAnimStateController getNowPlayerTransformController(PlayerEntity player, AnimSystem.AnimSystemData data) {
        long animTimer = ShapeShifterCurseFabricClient.getClientTransformAnimPassTime(player.getUuid());
        boolean isTo = false;
        IForm nowForm = data.playerForm;
        if (animTimer < StaticParams.TRANSFORM_FX_DURATION_IN) {
            isTo = false;
            String formName = ShapeShifterCurseFabricClient.getClientTransformFromForm(player.getUuid());
            if (formName != null) {
                nowForm = RegPlayerForms.getPlayerForm(formName);
            }
        }
        else if (animTimer < StaticParams.TRANSFORM_FX_DURATION_OUT) {
            isTo = true;
            String formName = ShapeShifterCurseFabricClient.getClientTransformToForm(player.getUuid());
            if (formName != null) {
                nowForm = RegPlayerForms.getPlayerForm(formName);
            }
        }
        else {
            // 其实可以省下这一步 但是如果上了一个loop的动画可能会出问题
            return null;
        }
        if (nowForm == null) {
            nowForm = data.playerForm;
        }
        return nowForm.getTransformAnim(player, data, isTo);
    }

    @Override
    public @Nullable AnimationHolder getAnimation(PlayerEntity player, AnimSystem.AnimSystemData data) {
        AbstractAnimStateController controller = this.getNowPlayerTransformController(player, data);
        if (controller == null) {
            return null;
        }
        if (!controller.isRegistered(player, data)) {
            controller.registerAnim(player, data);
        }
        return controller.getAnimation(player, data);
    }

    public boolean isRegistered(PlayerEntity player, AnimSystem.AnimSystemData data) {
        return true;
    }

    public void registerAnim(PlayerEntity player, AnimSystem.AnimSystemData data) {
    }

    @Override
    public boolean isEnabled(PlayerEntity player, AnimSystem.AnimSystemData data) {
        return ShapeShifterCurseFabricClient.isClientTransforming(player.getUuid()) && this.getNowPlayerTransformController(player, data) != null;
    }
/*
    private static AnimationHolder anim_on_transform_default = AnimationHolder.EMPTY;
    private static AnimationHolder anim_on_transform_normal_to_feral = AnimationHolder.EMPTY;
    private static AnimationHolder anim_on_transform_feral_to_normal = AnimationHolder.EMPTY;
    private static AnimationHolder anim_on_transform_feral_to_feral = AnimationHolder.EMPTY;

    @Override
    public @Nullable AnimationHolder getAnimation(PlayerEntity player, AnimSystem.AnimSystemData data) {
        String fromFormName = ShapeShifterCurseFabricClient.getClientTransformFromForm(player.getUuid());
        String toFormName = ShapeShifterCurseFabricClient.getClientTransformToForm(player.getUuid());
        IForm transformCurrentForm = null;
        IForm transformToForm = null;
        try {
            transformCurrentForm = fromFormName != null ? RegPlayerForms.getPlayerForm(fromFormName) : null;
            transformToForm = toFormName != null ? RegPlayerForms.getPlayerForm(toFormName) : null;
        } catch (IllegalArgumentException e) {
            // 如果解析失败，使用当前形态作为 fallback
            transformCurrentForm = data.playerForm;
            transformToForm = data.playerForm;
        }
        if(transformCurrentForm == null || transformToForm == null){
            //ShapeShifterCurseFabric.LOGGER.info("getFormAnimToPlay called with null curForm or null toForm, returning default animation.");
            return anim_on_transform_default;
        }
        try {
            boolean curIsFeral = transformCurrentForm.getBodyType() == PlayerFormBodyType.FERAL;
            boolean toIsFeral = transformToForm.getBodyType() == PlayerFormBodyType.FERAL;
            if(!curIsFeral && toIsFeral)
            {
                return anim_on_transform_normal_to_feral;
            }
            else if(curIsFeral && !toIsFeral)
            {
                return anim_on_transform_feral_to_normal;
            }
            else if(curIsFeral && toIsFeral)
            {
                return anim_on_transform_feral_to_feral;
            }
            return anim_on_transform_default;
        } catch (Exception e) {
            ShapeShifterCurseFabric.LOGGER.error("Error in getFormAnimToPlay: " + e.getMessage());
            return anim_on_transform_default;
        }
    }
    @Override
    public void registerAnim(PlayerEntity player, AnimSystem.AnimSystemData data) {
        anim_on_transform_default = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform"), true);
        anim_on_transform_normal_to_feral = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform_normal_to_feral"), true);
        anim_on_transform_feral_to_normal = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform_feral_to_normal"), true);
        anim_on_transform_feral_to_feral = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform_feral_to_feral"), true);
        super.registerAnim(player, data);
    }

    @Override
    public boolean isEnabled(PlayerEntity player, AnimSystem.AnimSystemData data) {
        return ShapeShifterCurseFabricClient.isClientTransforming(player.getUuid());
    }

    @Override
    public @NotNull List<AnimationHolder> getAllAnimations() {
        return DataDumper.buildList(anim_on_transform_default, anim_on_transform_normal_to_feral, anim_on_transform_feral_to_normal, anim_on_transform_feral_to_feral);
    }
*/
}
