package net.onixary.shapeShifterCurseFabric.player_form.ability;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

import java.util.HashMap;

public class SimpleModifyLayer implements IModifyLayer {
    protected final HashMap<Identifier, Integer> powerMap;
    protected final HashMap<Identifier, Integer> otherLayerMap;

    public SimpleModifyLayer(HashMap<Identifier, Integer> powerMap, HashMap<Identifier, Integer> otherLayerMap) {
        this.powerMap = powerMap;
        this.otherLayerMap = otherLayerMap;
    }

    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {
        for (Identifier id : powerMap.keySet()) {
            context.powerMap.put(id, powerMap.get(id) + context.powerMap.getOrDefault(id, 0));
        }
        for (Identifier id : otherLayerMap.keySet()) {
            IModifyLayer layer = RegModifyLayers.get(id);
            if (layer != null && otherLayerMap.get(id) > 0) layer.modify(context, player);
        }
    }

    public static SimpleModifyLayer fromJson(JsonObject json) {
        HashMap<Identifier, Integer> powerMap = new HashMap<>();
        HashMap<Identifier, Integer> otherLayerMap = new HashMap<>();
        for (String id : json.keySet()) {
            if (id.startsWith("#")) {
                Identifier idReal = Identifier.tryParse(id.substring(1));
                if (idReal == null) throw new JsonParseException("invalid id: " + id);
                otherLayerMap.put(idReal, json.get(id).getAsInt());
            } else {
                Identifier idReal = Identifier.tryParse(id);
                if (idReal == null) throw new JsonParseException("invalid id: " + id);
                powerMap.put(idReal, json.get(id).getAsInt());
            }
        }
        return new SimpleModifyLayer(powerMap, otherLayerMap);
    }
}
