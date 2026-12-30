package net.onixary.shapeShifterCurseFabric.player_form.ability;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.util.TrinketUtils;
import net.onixary.shapeShifterCurseFabric.util.util.PriorityLoadableData;
import net.onixary.shapeShifterCurseFabric.util.util.PriorityLoadableLoader;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class AccessoryDataLoader extends PriorityLoadableLoader<AccessoryDataLoader.AccessoryDataPack> {
    @Override
    public String getFolderName() {
        return "ssc_accessory_power_mount";
    }

    @Override
    public Identifier getFabricId() {
        return ShapeShifterCurseFabric.identifier("ssc_accessory_power_mount");
    }

    @Override
    public void reload(ResourceManager manager) {
        TrinketUtils.accessoryDataMapDP.clear();
        Map<Identifier, AccessoryDataPack> dps = this.reload(new AccessoryDataPack(), manager);
        Map<Identifier, TrinketUtils.AccessoryData> finalData = new HashMap<>();
        for (Map.Entry<Identifier, AccessoryDataPack> entry : dps.entrySet()) {
            for (Map.Entry<Identifier, TrinketUtils.AccessoryData> dataEntry : entry.getValue().getDataMap().entrySet()) {
                Identifier itemID = dataEntry.getKey();
                TrinketUtils.AccessoryData accessoryData = dataEntry.getValue();
                if (finalData.containsKey(itemID)) {
                    finalData.get(itemID).applyNonOverride(accessoryData);
                } else {
                    finalData.put(itemID, accessoryData);
                }
            }
        }
        for (Map.Entry<Identifier, TrinketUtils.AccessoryData> entry : finalData.entrySet()) {
            TrinketUtils.registerDP(entry.getKey(), entry.getValue());
        }
    }

    public static class AccessoryDataPack implements PriorityLoadableData<AccessoryDataPack> {
        protected Identifier id = null;
        protected int priority = Integer.MIN_VALUE;
        protected boolean override = true;

        public Identifier getID() { return id; }

        public int getPriority() { return priority; }

        public boolean isOverride() { return override; }

        public void setID(Identifier id) { this.id = id; }

        public void setPriority(int priority, boolean setDefault) throws JsonParseException {
            if (setDefault) this.priority = 0;
            else this.priority = priority;
        }

        public void setOverride(boolean override, boolean setDefault) throws JsonParseException {
            if (setDefault) this.override = true;
            else this.override = override;
        }

        protected Map<Identifier, TrinketUtils.AccessoryData> dataMap = new HashMap<>();

        public Map<Identifier, TrinketUtils.AccessoryData> getDataMap() { return dataMap; }

        @Override
        public AccessoryDataPack createBase(@Nullable Identifier id) {
            AccessoryDataPack dp = new AccessoryDataPack();
            dp.id = id;
            return dp;
        }

        @Override
        public void loadData(JsonObject json) throws JsonParseException {
            JsonObject dataObject = json.getAsJsonObject("data");
            for (Map.Entry<String, JsonElement> entry : dataObject.entrySet()) {
                Identifier key = new Identifier(entry.getKey());
                JsonObject accessoryDataJson = entry.getValue().getAsJsonObject();
                TrinketUtils.AccessoryData accessoryData = new TrinketUtils.AccessoryData();
                accessoryData.loadData(accessoryDataJson);
                dataMap.put(key, accessoryData);
            }
        }

        @Override
        public void applyNonOverride(AccessoryDataPack other) {
            for (Map.Entry<Identifier, TrinketUtils.AccessoryData> entry : other.dataMap.entrySet()) {
                if (!dataMap.containsKey(entry.getKey())) {
                    dataMap.put(entry.getKey(), entry.getValue());
                } else {
                    dataMap.get(entry.getKey()).applyNonOverride(entry.getValue());
                }
            }
        }
    }
}
