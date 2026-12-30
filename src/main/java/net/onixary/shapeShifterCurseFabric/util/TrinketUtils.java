package net.onixary.shapeShifterCurseFabric.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.items.accessory.AccessoryItem;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.ability.IModifyLayer;
import net.onixary.shapeShifterCurseFabric.player_form.ability.RegModifyLayers;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.util.Accessory.AccessoryUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrinketUtils {
    public static class AccessoryData {
        public Map<Identifier, Integer> allForm = new HashMap<>();
        public Map<Identifier, Map<Identifier, Integer>> forms = new HashMap<>();
        public Map<Identifier, Map<Identifier, Integer>> groups = new HashMap<>();

        public void loadData(JsonObject json) throws JsonParseException {
            if (json.has("all_form")) {
                JsonObject allFormJson = json.getAsJsonObject("all_form");
                for (Map.Entry<String, JsonElement> allFormEntry : allFormJson.entrySet()) {
                    Identifier allFormKey = new Identifier(allFormEntry.getKey());
                    int value = allFormEntry.getValue().getAsInt();
                    this.allForm.put(allFormKey, value);
                }
            }
            if (json.has("forms")) {
                JsonObject formsJson = json.getAsJsonObject("forms");
                for (Map.Entry<String, JsonElement> formsEntry : formsJson.entrySet()) {
                    Identifier formsKey = new Identifier(formsEntry.getKey());
                    JsonObject formsInnerJson = formsEntry.getValue().getAsJsonObject();
                    for (Map.Entry<String, JsonElement> innerEntry : formsInnerJson.entrySet()) {
                        Identifier innerKey = new Identifier(innerEntry.getKey());
                        int value = innerEntry.getValue().getAsInt();
                        this.forms.computeIfAbsent(formsKey, k -> new HashMap<>()).put(innerKey, value);
                    }
                }
            }
            if (json.has("groups")) {
                JsonObject groupsJson = json.getAsJsonObject("groups");
                for (Map.Entry<String, JsonElement> groupsEntry : groupsJson.entrySet()) {
                    Identifier groupsKey = new Identifier(groupsEntry.getKey());
                    JsonObject groupsInnerJson = groupsEntry.getValue().getAsJsonObject();
                    for (Map.Entry<String, JsonElement> innerEntry : groupsInnerJson.entrySet()) {
                        Identifier innerKey = new Identifier(innerEntry.getKey());
                        int value = innerEntry.getValue().getAsInt();
                        this.groups.computeIfAbsent(groupsKey, k -> new HashMap<>()).put(innerKey, value);
                    }
                }
            }
        }

        public void applyNonOverride(AccessoryData other) {
            for (Map.Entry<Identifier, Integer> entry : other.allForm.entrySet()) {
                allForm.merge(entry.getKey(), entry.getValue(), Integer::sum);
            }
            for (Map.Entry<Identifier, Map<Identifier, Integer>> entry : other.forms.entrySet()) {
                forms.merge(entry.getKey(), entry.getValue(), (map1, map2) -> {
                    for (Map.Entry<Identifier, Integer> innerEntry : map2.entrySet()) {
                        map1.merge(innerEntry.getKey(), innerEntry.getValue(), Integer::sum);
                    }
                    return map1;
                });
            }
            for (Map.Entry<Identifier, Map<Identifier, Integer>> entry : other.groups.entrySet()) {
                groups.merge(entry.getKey(), entry.getValue(), (map1, map2) -> {
                    for (Map.Entry<Identifier, Integer> innerEntry : map2.entrySet()) {
                        map1.merge(innerEntry.getKey(), innerEntry.getValue(), Integer::sum);
                    }
                    return map1;
                });
            }
        }
    }

    // NBT伪代码(给CustomTrinket的)
    /*
    {
        "ssc_accessory_id": "example_namespace:example"
        "ssc_accessory_slots": [
            "example_namespace:example_slot"
        ]
        "ssc_accessory_layers": [
            {
                "example_namespace:example_power": 1,
                "example_namespace:example_power2": -1,
            }
        ]
    }
     */

    public static interface DynamicAccessoryIDItem {
        Identifier getAccessoryID(@NotNull ItemStack stack, @NotNull AccessoryItem.SlotData slot, @NotNull PlayerEntity player, @NotNull IForm form);

        // 为True时 忽略getAccessoryID的结果
        default boolean isOverrideLayerAccessory(@NotNull ItemStack stack, @NotNull AccessoryItem.SlotData slot, @NotNull PlayerEntity player, @NotNull IForm form) {
            return false;
        }

        // 毕竟都准备用NBT改Power也没法挂数据包了
        default @NotNull List<IModifyLayer> getOverrideLayers(@NotNull ItemStack stack, @NotNull AccessoryItem.SlotData slot, @NotNull PlayerEntity player, @NotNull IForm form) {
            return new ArrayList<>();
        }
    }

    private static final HashMap<Identifier, Boolean> accessoryMixinAutoRegistry = new HashMap<>();

    public static Map<Identifier, AccessoryData> accessoryDataMap = new HashMap<>();
    public static Map<Identifier, AccessoryData> accessoryDataMapDP = new HashMap<>();

    public static void register(Identifier id, AccessoryData data) {
        accessoryDataMap.put(id, data);
    }

    public static void registerDP(Identifier id, AccessoryData data) {
        accessoryDataMapDP.put(id, data);
    }

    public static @Nullable AccessoryData get(Identifier id) {
        if (accessoryDataMap.containsKey(id)) {
            return accessoryDataMap.get(id);
        }
        return accessoryDataMapDP.get(id);
    }



    public static void registerAccessoryMixinAuto(Identifier itemIdentifier, boolean auto) {
        accessoryMixinAutoRegistry.put(itemIdentifier, auto);
    }

    public static boolean getAccessoryMixinAuto(Identifier itemIdentifier) {
        return accessoryMixinAutoRegistry.getOrDefault(itemIdentifier, true);
    }

    public static List<Pair<AccessoryItem.SlotData, ItemStack>> getAllAccessory(PlayerEntity player) {
        List<Pair<AccessoryItem.SlotData, ItemStack>> allAccessory = new ArrayList<>();

        for (Map.Entry<String, AccessoryUtils.AccessoryIO> accessoryReg : AccessoryUtils.activeAccessoryModInterfaces.entrySet()) {
            String ioName = accessoryReg.getKey();
            AccessoryUtils.AccessoryIO accessoryIO = accessoryReg.getValue();
            @Nullable Map<Pair<@Nullable String, String>, List<ItemStack>> allSlots = accessoryIO.getEntitySlots(player);
            if (allSlots != null) {
                for (Map.Entry<Pair<@Nullable String, String>, List<ItemStack>> entry : allSlots.entrySet()) {
                    Pair<@Nullable String, String> slotPair = entry.getKey();
                    List<ItemStack> stacks = entry.getValue();
                    int Index = 0;
                    for (ItemStack stack : stacks) {
                        if (stack.getItem() instanceof AccessoryItem && accessoryIO != AccessoryUtils.nowAccessoryMod) {
                            continue;
                        }
                        AccessoryItem.SlotData data = null;
                        if (slotPair.getLeft() == null) {
                            data = new AccessoryItem.SlotData(new Identifier(ioName, slotPair.getRight()), Index);
                        } else {
                            data = new AccessoryItem.SlotData(new Identifier(ioName, "%s/%s".formatted(slotPair.getLeft(), slotPair.getRight())), Index);
                        }
                        allAccessory.add(new Pair<>(data, stack));
                        Index++;
                    }
                }
            }
        }
        return allAccessory;
    }

    public static void mergeLayer(@NotNull HashMap<Identifier, Integer> contextMap, @NotNull Identifier accessoryID, @NotNull IForm form) {
        AccessoryData accessoryData = get(accessoryID);
        if (accessoryData != null) {
            Identifier formID = form.getFormID();
            boolean hasGroup = form.getFormGroup() != null;
            Identifier groupID = hasGroup ? form.getFormGroup().getGroupID() : null;
            for (Map.Entry<Identifier, Integer> allFormEntry : accessoryData.allForm.entrySet()) {
                contextMap.merge(allFormEntry.getKey(), allFormEntry.getValue(), Integer::sum);
            }
            Map<Identifier, Integer> formMap = accessoryData.forms.get(formID);
            if (formMap != null) {
                for (Map.Entry<Identifier, Integer> entry : formMap.entrySet()) {
                    contextMap.merge(entry.getKey(), entry.getValue(), Integer::sum);
                }
            }
            if (hasGroup) {
                Map<Identifier, Integer> groupMap = accessoryData.groups.get(groupID);
                if (groupMap != null) {
                    for (Map.Entry<Identifier, Integer> entry : groupMap.entrySet()) {
                        contextMap.merge(entry.getKey(), entry.getValue(), Integer::sum);
                    }
                }
            }
        }
    }

    public static List<Identifier> collectResult(@NotNull HashMap<Identifier, Integer> contextMap) {
        List<Identifier> result = new ArrayList<>();
        for (Map.Entry<Identifier, Integer> entry : contextMap.entrySet()) {
            if (entry.getValue() > 0) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    public static List<IModifyLayer> calc(PlayerEntity player) {
        IForm form = FormUtils.getPlayerForm(player);
        List<Pair<AccessoryItem.SlotData, ItemStack>> accessoryList = TrinketUtils.getAllAccessory(player);
        HashMap<Identifier, Integer> contextMap = new HashMap<>();
        List<IModifyLayer> finalResult = new ArrayList<>();
        for (Pair<AccessoryItem.SlotData, ItemStack> pair : accessoryList) {
            AccessoryItem.SlotData slot = pair.getLeft();
            ItemStack stack = pair.getRight();
            boolean shouldApplyAccessoryID = true;
            Identifier stackID = Registries.ITEM.getId(stack.getItem());
            if (stack.getItem() instanceof DynamicAccessoryIDItem dynamicAccessoryIDItem) {
                Identifier dynamicID = dynamicAccessoryIDItem.getAccessoryID(stack, slot, player, form);
                boolean overrideLayer = dynamicAccessoryIDItem.isOverrideLayerAccessory(stack, slot, player, form);
                shouldApplyAccessoryID = !overrideLayer;
                if (overrideLayer) {
                    finalResult.addAll(dynamicAccessoryIDItem.getOverrideLayers(stack, slot, player, form));
                }
            }
            if (shouldApplyAccessoryID) {
                mergeLayer(contextMap, stackID, form);
            }
        }
        List<Identifier> result = collectResult(contextMap);
        for (Identifier id : result) {
            IModifyLayer layer = RegModifyLayers.get(id);
            if (layer == null) continue;
            finalResult.add(layer);
        }
        return finalResult;
    }
}

