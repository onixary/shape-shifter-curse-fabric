package net.onixary.shapeShifterCurseFabric.player_form;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.data.CodexData;
import net.onixary.shapeShifterCurseFabric.perk.RegPerks;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimRegistries;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.OneAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimUtils;
import net.onixary.shapeShifterCurseFabric.player_form.ability.IModifyLayer;
import net.onixary.shapeShifterCurseFabric.player_form.ability.RegModifyLayers;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

// 新形态变形引擎代码

public interface IForm {
    // IN 是原形态的前段，OUT 是目标形态的后段。首次播放时再读取客户端动画资源。
    public static final @NotNull AbstractAnimStateController DEFAULT_TRANSFORM_ANIM_NORMAL_IN = transformAnimation("player_on_transform_normal_before");
    public static final @NotNull AbstractAnimStateController DEFAULT_TRANSFORM_ANIM_NORMAL_OUT = transformAnimation("player_on_transform_normal_after");
    public static final @NotNull AbstractAnimStateController DEFAULT_TRANSFORM_ANIM_FERAL_IN = transformAnimation("player_on_transform_feral_before");
    public static final @NotNull AbstractAnimStateController DEFAULT_TRANSFORM_ANIM_FERAL_OUT = transformAnimation("player_on_transform_feral_after");

    // 旧扩展可能把未知状态映射到待机或行走，暂不向它们查询新状态。
    public static final boolean TRANSFORM_ANIM_READ_ANIM_STATE_CONTROLLER = false;

    private static OneAnimController transformAnimation(String path) {
        return new OneAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier(path)));
    }

    public @NotNull Identifier getFormID();

    // HasSlowFall 整合进 flag 系统
    public @NotNull Set<String> getFormFlag();

    public int getFormTier();

    public @Nullable IFormGroup getFormGroup();

    public void setFormGroup(IFormGroup group, int formTier);

    // 临时能力系统 等Origins移除后再写
    @Deprecated(since = "After Origins Dependent Removed")
    public @NotNull Pair<Identifier, Identifier> getFormLayer();

    @Deprecated(since = "After Origins Dependent Removed")
    public default @Nullable Pair<Identifier, Identifier> getRenderLayerOverride() {
        return null;
    }

    public @NotNull PlayerFormBodyType getBodyType();

    // 将 Name 合并进 ContentType
    public default @NotNull Text getContentText(CodexData.ContentType type) {
        return Text.translatable("codex.form." + this.getFormID().getNamespace() + "." + this.getFormID().getPath() + "." + type.toString().toLowerCase());
    }

    // 同组各阶段共用一条约稿文案，未配置文案时不显示署名。
    public default @NotNull Text getCommissionText() {
        IFormGroup group = getFormGroup();
        if (group == null || !group.isCommisionForm()) return Text.empty();
        return Text.translatableWithFallback(group.getGroupID().toTranslationKey("codex.form_group", "commission"), "");
    }

    // 变形系统
    public default @NotNull IForm _getNextForm(PlayerEntity player, ITransformReason reason) {
        IForm nextForm = getNextForm(player, reason);
        if (nextForm == null) {
            nextForm = reason.getFallBackNextForm(player, this);
        }
        if (nextForm == null) {
            nextForm = getDefaultNextForm(player, reason);
        }
        // 按代码来说是不可能为null的 但是getDefaultXXXX可能会被大量重载 所以还是加一个判断
        if (nextForm == null) {
            nextForm = this;
            ShapeShifterCurseFabric.LOGGER.error("Form {} has no next form, something wrong!", this.getFormID());
        }
        return nextForm;
    }

    public default @NotNull IForm _getPrevForm(PlayerEntity player, ITransformReason reason) {
        IForm prevForm = getPrevForm(player, reason);
        if (prevForm == null) {
            prevForm = reason.getFallBackPrevForm(player, this);
        }
        if (prevForm == null) {
            prevForm = getDefaultPrevForm(player, reason);
        }
        // 按代码来说是不可能为null的 但是getDefaultXXXX可能会被大量重载 所以还是加一个判断
        if (prevForm == null) {
            prevForm = this;
            ShapeShifterCurseFabric.LOGGER.error("Form {} has no prev form, something wrong!", this.getFormID());
        }
        return prevForm;
    }

    // 选择性处理 如果不匹配则必须返回null
    public default @Nullable IForm getNextForm(PlayerEntity player, ITransformReason reason) {
        return null;
    }

    public default @Nullable IForm getPrevForm(PlayerEntity player, ITransformReason reason) {
        return null;
    }

    public default @NotNull IForm getDefaultNextForm(PlayerEntity player, ITransformReason reason) {
        IFormGroup group = this.getFormGroup();
        int tier = this.getFormTier() + 1;
        IForm result = null;
        if (group != null) {
            result = group.getRandomForm(tier, player.getRandom(), null);
        }
        return result == null ? this : result;
    }

    public default @NotNull IForm getDefaultPrevForm(PlayerEntity player, ITransformReason reason) {
        IForm prevForm = FormUtils.getPrevForm(player);
        int tier = this.getFormTier() - 1;
        if (prevForm != null && prevForm.getFormTier() == tier) {
            return prevForm;
        }
        IFormGroup group = this.getFormGroup();
        IForm result = null;
        if (group != null) {
            result = group.getRandomForm(tier, player.getRandom(), null);
        }
        return result == null ? this : result;
    }

    // 动画系统
    public default @Nullable AbstractAnimStateController getAnimStateController(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier animStateID) {
        return null;
    }

    public default void registerPowerAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData) { }

    public default boolean isPowerAnimRegistered(PlayerEntity player, AnimSystem.AnimSystemData animSystemData) {
        return true;
    }

    public default @NotNull Pair<Boolean, @Nullable AnimationHolder> getPowerAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier powerAnimID) {
        return new Pair<>(false, null);
    }

    default void onRegister() { }

    // 3个Hook 顺序为当前形态onTransform_To 目标形态onTransform_From 目标形态onTransform_Finish
    default void onTransform_From(PlayerEntity player, IForm prevForm) { }

    default void onTransform_Finish(PlayerEntity player) { }

    default void onTransform_To(PlayerEntity player, IForm nextForm) { }

    // 应用Layer后
    @Deprecated(since = "After Origins Dependent Removed")
    default void afterApplyLayer(PlayerEntity player) { }

    // 所有Power修改结束
    default void onApplyPowerEnd(PlayerEntity player) { }

    // Scale 系统
    // 先这样写 等我之后翻一下 pehkui 的代码
    public void applyScale(PlayerEntity player);

    // 该 Form 在无额外 power 修改时的基准 eye_scale（用于第一人称额外物品锚点补偿等）
    default float getEyeScale() {
        return Float.NaN;
    }

    // Interface 没法重载boolean equal(Object)函数
    default boolean isEquals(IForm form) {
        return form != null && this.getFormID().equals(form.getFormID());
    }

    default boolean isSoftEquals(IForm form) {
        IForm ThisMasterForm = this instanceof ISubForm subForm ? subForm.getMasterForm() : this;
        IForm FormMasterForm = form instanceof ISubForm subForm ? subForm.getMasterForm() : form;
        if (ThisMasterForm == null || FormMasterForm == null) {
            return false;
        }
        return ThisMasterForm.isEquals(FormMasterForm);
    }

    default boolean isPlayerForm(PlayerEntity player) {
        IForm playerForm = FormUtils.getPlayerForm(player);
        return this.isEquals(playerForm);
    }

    default boolean isPlayerFormSoft(PlayerEntity player) {
        IForm playerForm = FormUtils.getPlayerForm(player);
        return this.isSoftEquals(playerForm);
    }

    default boolean isDynamicForm() {
        return false;
    }

    default Identifier getPerkTreeID() {
        return RegPerks.EMPTY_PERK_TREE;
    }

    /** 形态可单独覆写前段（isTo=false）或后段（isTo=true），其余沿用体型默认动画。 */
    default @NotNull AbstractAnimStateController getTransformAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, boolean isTo) {
        if (TRANSFORM_ANIM_READ_ANIM_STATE_CONTROLLER) {
            @Nullable AbstractAnimStateController systemResult = this.getAnimStateController(player, animSystemData, isTo ? AnimRegistries.ANIM_STATE_TRANSFORM_OUT : AnimRegistries.ANIM_STATE_TRANSFORM_IN);
            if (systemResult != null) {
                return systemResult;
            }
        }
        boolean isFeral = this.getBodyType() == PlayerFormBodyType.FERAL;
        if (isFeral) {
            return isTo ? DEFAULT_TRANSFORM_ANIM_FERAL_OUT : DEFAULT_TRANSFORM_ANIM_FERAL_IN;
        } else {
            return isTo ? DEFAULT_TRANSFORM_ANIM_NORMAL_OUT : DEFAULT_TRANSFORM_ANIM_NORMAL_IN;
        }
    }

    default @Nullable Identifier getModifyLayerID(PlayerEntity player) {
        Identifier formID = this.getFormID();
        return Identifier.of(formID.getNamespace(), "form/" + formID.getPath());
    }

    default @Nullable IModifyLayer getModifyLayer(PlayerEntity player) {
        @Nullable Identifier layerID = this.getModifyLayerID(player);
        return layerID == null ? null : RegModifyLayers.get(layerID);
    }
}
