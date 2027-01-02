package net.onixary.shapeShifterCurseFabric.util.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class PriorityLoadableLoader<T extends PriorityLoadableData<T>> implements SimpleSynchronousResourceReloadListener {
    public abstract String getFolderName();

    public boolean needRemovePrefix() { return true; }

    public Map<Identifier, T> reload(T baseData, ResourceManager manager) {
        Map<Identifier, List<T>> rawMap = new HashMap<>();
        String folder = getFolderName();
        String prefix = folder.endsWith("/") ? folder : folder + "/";
        manager.findResources(folder, identifier -> identifier.getPath().endsWith(".json")).forEach((identifier, resource) -> {
            String path = identifier.getPath();
            String stripped = path.substring(0, path.length() - ".json".length());
            if (needRemovePrefix() && stripped.startsWith(prefix)) {
                stripped = stripped.substring(prefix.length());
            }
            Identifier dataID = new Identifier(identifier.getNamespace(), stripped);
            JsonObject dataJson;
            try {
                dataJson = JsonParser.parseString(new String(resource.getInputStream().readAllBytes())).getAsJsonObject();
            } catch (IOException e) {
                ShapeShifterCurseFabric.LOGGER.error("Failed to load data for {} | FolderName -> {}", dataID, folder);
                return;
            }
            try {
                T data = baseData.__createFormJson(dataID, dataJson);
                rawMap.computeIfAbsent(data.getID(), id -> new ArrayList<>()).add(data);
            } catch (Exception e) {
                ShapeShifterCurseFabric.LOGGER.error("Failed to load data for {} | FolderName -> {}", dataID, folder);
                return;
            }
        });
        Map<Identifier, T> result = new HashMap<>();
        for (Map.Entry<Identifier, List<T>> entry : rawMap.entrySet()) {
            Identifier dataID = entry.getKey();
            List<T> dataList = entry.getValue();
            T nowData = baseData.createBase(dataID);
            int nowPriority = nowData.getPriority();
            for (T data : dataList) {
                if (data.isOverride() && data.getPriority() > nowPriority) {
                    nowData = data;
                    nowPriority = data.getPriority();
                }
            }
            for (T data : dataList) {
                if (!data.isOverride() && data.getPriority() >= nowPriority) {
                    nowData.applyNonOverride(data);
                }
            }
            result.put(dataID, nowData);
        }
        return result;
    }
}