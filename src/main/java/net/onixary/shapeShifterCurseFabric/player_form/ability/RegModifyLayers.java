package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public class RegModifyLayers {
    // 不是所有的modifyLayer都被注册 目前只有形态的modifyLayer需要注册
    public static HashMap<Identifier, IModifyLayer> layers = new HashMap<>();
    public static HashMap<Identifier, IModifyLayer> layersDP = new HashMap<>();

    public static void register(Identifier id, IModifyLayer layer) {
        layers.put(id, layer);
    }

    public static void registerDP(Identifier id, IModifyLayer layer) {
        layersDP.put(id, layer);
    }

    public static @NotNull IModifyLayer getOrDefault(Identifier id, @NotNull IModifyLayer def) {
        if (layers.containsKey(id)) {
            return layers.get(id);
        }
        if (layersDP.containsKey(id)) {
            return layersDP.get(id);
        }
        return def;
    }

    public static @Nullable IModifyLayer get(Identifier id) {
        return getOrDefault(id, null);
    }
}
