package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public class NBTModifyLayer implements IModifyLayer {
    protected final HashMap<Identifier, Integer> powerMap = new HashMap<>();
    protected final HashMap<Identifier, Integer> otherLayerMap = new HashMap<>();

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

    public void readNBT(NbtCompound nbt) {
        powerMap.clear();
        for (String key : nbt.getKeys()) {
            if (key.startsWith("#")) {
                Identifier id = Identifier.tryParse(key.substring(1));
                if (id == null) continue;
                otherLayerMap.put(id, nbt.getInt(key));
            } else {
                Identifier id = Identifier.tryParse(key);
                if (id == null) continue;
                powerMap.put(id, nbt.getInt(key));
            }
        }
    }

    public void writeNBT(NbtCompound nbt) {
        for (Map.Entry<Identifier, Integer> entry : powerMap.entrySet()) {
            nbt.putInt(entry.getKey().toString(), entry.getValue());
        }
        for (Map.Entry<Identifier, Integer> entry : otherLayerMap.entrySet()) {
            nbt.putInt("#" + entry.getKey().toString(), entry.getValue());
        }
    }
}
