package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public class NBTModifyLayer implements IModifyLayer {
    protected final HashMap<Identifier, Integer> powerMap = new HashMap<>();

    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {
        for (Identifier id : powerMap.keySet()) {
            context.powerMap.put(id, powerMap.get(id) + context.powerMap.getOrDefault(id, 0));
        }
    }

    public void readNBT(NbtCompound nbt) {
        powerMap.clear();
        for (String key : nbt.getKeys()) {
            Identifier id = Identifier.tryParse(key);
            if (id == null) {
                continue;
            }
            powerMap.put(id, nbt.getInt(key));
        }
    }

    public void writeNBT(NbtCompound nbt) {
        for (Map.Entry<Identifier, Integer> entry : powerMap.entrySet()) {
            nbt.putInt(entry.getKey().toString(), entry.getValue());
        }
    }
}
