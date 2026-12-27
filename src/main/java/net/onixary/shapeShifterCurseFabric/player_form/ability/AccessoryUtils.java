package net.onixary.shapeShifterCurseFabric.player_form.ability;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccessoryUtils {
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

    public static List<Identifier> calc(PlayerEntity player) {
        // TODO 还得实现一个类CustomPowerTrinketInterface
        return new ArrayList<>();
    }
}

