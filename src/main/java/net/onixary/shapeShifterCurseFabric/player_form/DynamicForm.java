package net.onixary.shapeShifterCurseFabric.player_form;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.apoli.registry.ApoliRegistries;
import io.github.apace100.apoli.util.NamespaceAlias;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.mixin.accessor.PowerTypeRegistryAccessor;
import net.onixary.shapeShifterCurseFabric.perk.RegPerks;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimRegistries;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateEnum;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimUtils;
import net.onixary.shapeShifterCurseFabric.player_form.ability.IModifyLayer;
import net.onixary.shapeShifterCurseFabric.player_form.ability.RegModifyLayers;
import net.onixary.shapeShifterCurseFabric.player_form.ability.SimpleModifyLayer;
import net.onixary.shapeShifterCurseFabric.player_form.utils.NeedCheckUsableForm;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormRenderUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import virtuoel.pehkui.api.ScaleTypes;

import java.util.*;

public class DynamicForm implements IForm, ISubForm, NeedCheckUsableForm {
    public @NotNull Identifier formID;
    public Set<String> formFlag = Set.of();

    private IFormGroup formGroup = null;
    private int formTier = -2;
    private PlayerFormBodyType bodyType = PlayerFormBodyType.NORMAL;

    public @Nullable Identifier modifyLayerID = null;
    public @Nullable IModifyLayer modifyLayer = null;
    public @Nullable Identifier renderFormID = null;
    private boolean powerAnimRegistered = false;

    private final JsonObject formData;

    private final Map<Identifier, AbstractAnimStateController> animStateControllerMap = new HashMap<>();
    private AbstractAnimStateController defaultAnimStateController = AnimUtils.EMPTY_CONTROLLER;
    private final Map<Identifier, AnimUtils.AnimationHolderData> powerAnimBuilderMap = new HashMap<>();
    private final Map<Identifier, AnimationHolder> powerAnimMap = new HashMap<>();

    public @Nullable Identifier fallbackFormID = null;
    public @Nullable IForm masterForm = null;

    public Identifier perkTreeID = RegPerks.EMPTY_PERK_TREE;
    public float eyeScale = 1.0f;

    public DynamicForm(@Nullable Identifier formID, JsonObject formData) {
        this.formID = formID;
        this.formData = formData;
        this.loadFromJson();
    }

    @Override
    public @NotNull Identifier getFormID() {
        return formID;
    }

    @Override
    public @NotNull Set<String> getFormFlag() {
        return this.formFlag;
    }

    @Override
    public int getFormTier() {
        return this.formTier;
    }

    @Override
    public @Nullable IFormGroup getFormGroup() {
        return this.formGroup;
    }

    @Override
    public void setFormGroup(IFormGroup group, int formTier) {
        this.formGroup = group;
        this.formTier = formTier;
    }

    @Override
    public @NotNull PlayerFormBodyType getBodyType() {
        return this.bodyType;
    }

    @Override
    public @Nullable IForm getNextForm(PlayerEntity player, ITransformReason reason) {
        return ISubForm.super.getNextForm(player, reason);
    }

    @Override
    public @Nullable IForm getPrevForm(PlayerEntity player, ITransformReason reason) {
        return ISubForm.super.getPrevForm(player, reason);
    }

    @Override
    public @NotNull IForm getDefaultNextForm(PlayerEntity player, ITransformReason reason) {
        return ISubForm.super.getDefaultNextForm(player, reason);
    }

    @Override
    public @NotNull IForm getDefaultPrevForm(PlayerEntity player, ITransformReason reason) {
        return ISubForm.super.getDefaultPrevForm(player, reason);
    }

    public boolean isModelExist() {
        if (this.renderFormID == null) return false;
        return FormRenderUtils.formRendererRegistry.containsKey(this.getFormRendererID());
    }

    @Override
    public @Nullable AbstractAnimStateController getAnimStateController(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier animStateID) {
        if (AnimStateEnum.isTransformState(animStateID)) {
            AbstractAnimStateController controller = animStateControllerMap.get(animStateID);
            return controller != null && isModelExist() ? controller : null;
        }
        if (!this.isModelExist()) {
            return AnimUtils.EMPTY_CONTROLLER;
        }
        return animStateControllerMap.getOrDefault(animStateID, defaultAnimStateController);
    }

    @Override
    public @NotNull AbstractAnimStateController getTransformAnim(PlayerEntity player, AnimSystem.AnimSystemData data, boolean isTo) {
        Identifier state = isTo ? AnimRegistries.ANIM_STATE_TRANSFORM_OUT : AnimRegistries.ANIM_STATE_TRANSFORM_IN;
        AbstractAnimStateController controller = getAnimStateController(player, data, state);
        return controller != null ? controller : ISubForm.super.getTransformAnim(player, data, isTo);
    }

    @Override
    public void registerPowerAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData) {
        for (Identifier powerAnimID : powerAnimBuilderMap.keySet()) {
            AnimUtils.AnimationHolderData powerAnimData = powerAnimBuilderMap.get(powerAnimID);
            powerAnimMap.put(powerAnimID, powerAnimData.build());
        }
        this.powerAnimRegistered = true;
    }

    @Override
    public @NotNull Pair<Boolean, @Nullable AnimationHolder> getPowerAnim(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier powerAnimID) {
        if (!this.isModelExist()) {
            return new Pair<>(false, null);
        }
        boolean isAnimRegistered = powerAnimMap.containsKey(powerAnimID);
        AnimationHolder powerAnimData = powerAnimMap.get(powerAnimID);
        if (isAnimRegistered) {
            return new Pair<>(true, powerAnimData);
        }
        return new Pair<>(false, null);
    }

    @Override
    public boolean isPowerAnimRegistered(PlayerEntity player, AnimSystem.AnimSystemData animSystemData) {
        return powerAnimRegistered;
    }

    @Override
    public void applyScale(PlayerEntity player) {
        ScaleTypes.HITBOX_WIDTH.getScaleData(player).setScale(1.0f);
    }

    @Override
    public float getEyeScale() {
        return eyeScale;
    }

    public void loadFromJson() {
        this.resetState();

        if (this.formData.has("FormID")) {
            this.formID = Identifier.tryParse(this.formData.get("FormID").getAsString());
        }
        if (this.formID == null) {
            throw new RuntimeException("FormID Is Null");
        }

        this.loadBasicInfo();
        this.loadAnimData();
        this.loadExtraPower();
    }

    private void resetState() {
        this.animStateControllerMap.clear();
        this.powerAnimBuilderMap.clear();
        this.powerAnimMap.clear();
        this.defaultAnimStateController = AnimUtils.EMPTY_CONTROLLER;
        this.powerAnimRegistered = false;
        this.fallbackFormID = null;
        this.masterForm = null;
        this.perkTreeID = RegPerks.EMPTY_PERK_TREE;
        this.modifyLayer = null;
    }

    private void loadBasicInfo() {
        Identifier groupID = Identifier.tryParse(_Gson_GetString(formData, "group", this.formID.toString()));
        if (groupID == null) {
            ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid group id: {}", this.formID, formData.get("group"));
            groupID = this.formID;
        }
        int weight = _Gson_GetInt(formData, "groupWeight", 1);
        int tier = _Gson_GetInt(formData, "tier", 1);
        IFormGroup group = RegPlayerForms.getPlayerFormGroup(groupID);
        if (group == null) {
            group = new NormalGroup(groupID);
            RegPlayerForms.registerDynamicPlayerFormGroup(group);
        }
        group.registerForm(tier, weight, this);
        String bodyTypeStr = _Gson_GetString(formData, "bodyType", "NORMAL");
        try {
            this.bodyType = PlayerFormBodyType.valueOf(bodyTypeStr);
        } catch (IllegalArgumentException e) {
            ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid bodyType: {}", this.formID.toString(), bodyTypeStr);
            this.bodyType = PlayerFormBodyType.NORMAL;
        }
        this.eyeScale = _Gson_GetFloat(formData, "eyeScale", Float.NaN);
        if (Float.isNaN(this.eyeScale)) {
            this.eyeScale = this.bodyType == PlayerFormBodyType.FERAL ? 0.6f : 1.0f;
        }
        Identifier modifyLayerIDFromJson = Identifier.tryParse(_Gson_GetString(formData, "modifyLayerID", null));
        this.modifyLayerID = modifyLayerIDFromJson != null ? modifyLayerIDFromJson : Identifier.of(this.formID.getNamespace(), "form/" + this.formID.getPath());
        this.renderFormID = Identifier.tryParse(_Gson_GetString(formData, "renderFormID", null));
        HashSet<String> flags = new HashSet<>();
        if (this.formData.has("flag")) {
            for (JsonElement flagJson : this.formData.get("flag").getAsJsonArray()) {
                flags.add(flagJson.getAsString());
            }
        }
        this.formFlag = Set.copyOf(flags);
        if (formData.has("fallbackFormID")) {
            this.fallbackFormID = Identifier.tryParse(formData.get("fallbackFormID").getAsString());
        }
        if (formData.has("masterFormID")) {
            Identifier masterFormID = Identifier.tryParse(formData.get("masterFormID").getAsString());
            this.masterForm = masterFormID == null ? null : RegPlayerForms.getPlayerForm(masterFormID);
        }
        if (!formData.has("PerkTreeID")) return;
        Identifier id = Identifier.tryParse(formData.get("PerkTreeID").getAsString());
        if (id != null && RegPerks.PerkTreeRegistry.containsKey(id)) {
            this.perkTreeID = id;
        } else {
            this.perkTreeID = RegPerks.EMPTY_PERK_TREE;
        }
    }
    private void loadAnimData() {
        this.loadAnims();
        this.loadPowerAnim();
        this.loadDefaultAnim();
    }

    private void loadAnims() {
        if (!formData.has("anim")) return;
        if (!formData.get("anim").isJsonObject()) {
            ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Need Update DataPack", this.formID.toString());
            return;
        }
        for (Map.Entry<String, JsonElement> entry : formData.getAsJsonObject("anim").entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid animState data: {}", this.formID.toString(), entry.getValue().toString());
                continue;
            }
            Identifier animStateID = Identifier.tryParse(entry.getKey());
            if (animStateID == null) {
                ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid animStateID: {}", this.formID.toString(), entry.getKey());
                continue;
            }
            this.RegisterAnim(animStateID, entry.getValue().getAsJsonObject());
        }
    }

    private void loadPowerAnim() {
        if (!formData.has("powerAnim")) return;
        if (!formData.get("powerAnim").isJsonObject()) return;
        for (Map.Entry<String, JsonElement> entry : formData.getAsJsonObject("powerAnim").entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid powerAnim data: {}", this.formID.toString(), entry.getValue().toString());
                continue;
            }
            Identifier powerAnimID = Identifier.tryParse(entry.getKey());
            if (powerAnimID == null) {
                ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid powerAnimID: {}", this.formID.toString(), entry.getKey());
                continue;
            }
            this.RegisterPowerAnim(powerAnimID, entry.getValue().getAsJsonObject());
        }
    }

    private void loadDefaultAnim() {
        if (formData.has("animDefault") && formData.get("animDefault").isJsonObject()) {
            this.defaultAnimStateController = AnimUtils.readController(formData.getAsJsonObject("animDefault"));
        }
    }

    private void loadExtraPower() {
        if (formData.has("modifyLayerRaw") && formData.get("modifyLayerRaw").isJsonObject()) {
            try {
                this.modifyLayer = SimpleModifyLayer.fromJson(formData.getAsJsonObject("modifyLayerRaw"));
            } catch (JsonParseException e) {
                ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid modifyLayerRaw: {}", this.formID, e.getMessage());
            }
        }
        if (formData.has("extraPowerRegister") && formData.get("extraPowerRegister").isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : formData.getAsJsonObject("extraPowerRegister").entrySet()) {
                Identifier id = Identifier.tryParse(entry.getKey());
                if (id == null || !entry.getValue().isJsonObject()) {
                    ShapeShifterCurseFabric.LOGGER.error("Error while loading player form {}: Invalid extraPowerRegister entry: {}", this.formID, entry.getKey());
                    continue;
                }
                registerPower(id, entry.getValue().getAsJsonObject());
            }
        }
    }

    public static DynamicForm fromJson(@Nullable Identifier identifier, JsonObject data) {
        return new DynamicForm(identifier, data);
    }

    public JsonObject toJson() {
        return formData;
    }

    private static String _Gson_GetString(JsonObject data, String key, String defaultValue) {
        if (data.has(key)) {
            return data.get(key).getAsString();
        }
        return defaultValue;
    }

    private static int _Gson_GetInt(JsonObject data, String key, int defaultValue) {
        if (data.has(key)) {
            return data.get(key).getAsInt();
        }
        return defaultValue;
    }

    private static float _Gson_GetFloat(JsonObject data, String key, float defaultValue) {
        if (data.has(key)) {
            return data.get(key).getAsFloat();
        }
        return defaultValue;
    }

    private void RegisterAnim(@NotNull Identifier animStateID, @NotNull JsonObject controllerJsonData) {
        AbstractAnimStateController controller = AnimUtils.readController(controllerJsonData);
        animStateControllerMap.put(animStateID, controller);
    }

    private void RegisterPowerAnim(@NotNull Identifier powerAnimID, @NotNull JsonObject powerAnimJsonData) {
        AnimUtils.AnimationHolderData powerAnimData = AnimUtils.readAnim(powerAnimJsonData);
        powerAnimBuilderMap.put(powerAnimID, powerAnimData);
    }

    @Override
    public boolean isDynamicForm() {
        return true;
    }

    @Override
    public @Nullable Pair<List<Identifier>, List<Identifier>> getLayerModifier() {
        return null;
    }

    @Override
    public Boolean isSubForm() {
        return masterForm != null;
    }

    @Override
    public @Nullable IForm getMasterForm() {
        return masterForm;
    }

    @Override
    public void onTransform_Finish(PlayerEntity player) {
        if (this.fallbackFormID != null) {
            PlayerFormComponent pfc = PlayerFormComponent.COMPONENT.get(player);
            pfc.setFallbackForm(this.fallbackFormID);
        }
    }

    @Override
    public Identifier getPerkTreeID() {
        return perkTreeID;
    }

    private void registerPower(@NotNull Identifier powerID, @NotNull JsonObject powerData) {
        try {
            Identifier PowerID = Identifier.tryParse(powerData.get("type").getAsString());
            PowerFactory<Power> pf = null;
            if (NamespaceAlias.hasAlias(PowerID)) {
                pf = ApoliRegistries.POWER_FACTORY.get(NamespaceAlias.resolveAlias(PowerID));
            }
            else {
                pf = ApoliRegistries.POWER_FACTORY.get(PowerID);
            }
            if (pf == null) {
                ShapeShifterCurseFabric.LOGGER.warn("Power Factory is null! From {}", this.formID.toString());
                return;
            }
            PowerFactory<Power>.Instance pi = pf.read(powerData);
            PowerType<?> powerType = new PowerType<>(powerID, pi);
            PowerTypeRegistryAccessor.Invoke_Update(powerID, powerType);
        } catch (Exception e) {
            ShapeShifterCurseFabric.LOGGER.warn("Failed to register power: {}", powerData.toString());
            return;
        }
    }

    private @Nullable IModifyLayer getJsonModifyLayer() {
        if (this.modifyLayer == null) {
            @Nullable IModifyLayer layer = RegModifyLayers.get(this.modifyLayerID);
            return layer;
        }
        return this.modifyLayer;
    }

    @Override
    public @Nullable IModifyLayer getModifyLayer(PlayerEntity player) {
        if (this.masterForm == null) {
            return this.getJsonModifyLayer();
        } else {
            return this.masterForm.getModifyLayer(player);
        }
    }

    @Override
    public @Nullable IModifyLayer getSubFormModifyLayers(PlayerEntity player) {
        if (this.masterForm == null) {
            return null;
        } else {
            return this.getJsonModifyLayer();
        }
    }

    @Override
    public @NotNull Identifier getFormRendererID() {
        if (this.renderFormID != null) {
            return this.renderFormID;
        }
        return this.getFormID();
    }
}