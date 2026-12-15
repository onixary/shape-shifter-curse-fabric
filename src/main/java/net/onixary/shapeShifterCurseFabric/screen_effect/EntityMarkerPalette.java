package net.onixary.shapeShifterCurseFabric.screen_effect;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

import java.util.HashMap;
import java.util.Map;

import static net.onixary.shapeShifterCurseFabric.additional_power.EntityMarkerAction.MAX_SLOT;

/** The topmost resource pack supplies one complete palette. Bit n selects slot n+1. */
final class EntityMarkerPalette implements SimpleSynchronousResourceReloadListener {
    private static final Identifier FILE = ShapeShifterCurseFabric.identifier("entity_markers.json");
    private Map<EntityType<?>, Integer> memberships = Map.of();
    private int[] colors = new int[MAX_SLOT];
    private NativeImageBackedTexture texture;
    private boolean dirty = true;

    @Override public Identifier getFabricId() { return FILE; }

    @Override public void reload(ResourceManager resources) {
        Map<EntityType<?>, Integer> next = new HashMap<>();
        int[] rgba = new int[MAX_SLOT];
        int used = 0;
        try (var reader = resources.getResourceOrThrow(FILE).getReader()) {
            for (JsonElement entry : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("slots")) {
                var obj = entry.getAsJsonObject();
                int slot = obj.get("id").getAsBigDecimal().intValueExact();
                if (slot < 1 || slot > MAX_SLOT) throw new IllegalArgumentException("Invalid slot: " + slot);
                int bit = 1 << (slot - 1);
                if ((used & bit) != 0) throw new IllegalArgumentException("Duplicate slot: " + slot);
                used |= bit;
                String color = obj.get("color").getAsString();
                if (!color.matches("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) throw new IllegalArgumentException("Invalid color: " + color);
                int rgb = Integer.parseInt(color.substring(1, 7), 16);
                int alpha = color.length() == 9 ? Integer.parseInt(color.substring(7), 16) : 255;
                if (obj.has("opacity")) {
                    double opacity = obj.get("opacity").getAsDouble();
                    if (!(opacity >= 0 && opacity <= 1)) throw new IllegalArgumentException("Slot " + slot + ": opacity must be 0..1");
                    alpha = (int) Math.round(opacity * 255);
                }
                // NativeImage stores the bytes in ABGR order.
                rgba[slot - 1] = Integer.reverseBytes(rgb << 8 | alpha);
                for (var name : obj.getAsJsonArray("entities")) {
                    var type = Registries.ENTITY_TYPE.getOrEmpty(new Identifier(name.getAsString()));
                    // Allows a shared resource pack to list entities from optional mods.
                    type.ifPresent(t -> next.merge(t, bit, (a,b) -> a | b));
                }
            }
        } catch (Exception e) {
            ShapeShifterCurseFabric.LOGGER.error("Could not read {}; retaining the previous entity marker palette", FILE, e);
            return;
        }
        memberships = next;
        colors = rgba;
        dirty = true;
    }

    int slots(EntityType<?> type) { return memberships.getOrDefault(type, 0); }

    int textureId() {
        if (texture == null) texture = new NativeImageBackedTexture(MAX_SLOT, 1, false);
        if (dirty) {
            for (int i = 0; i < MAX_SLOT; i++) texture.getImage().setColor(i, 0, colors[i]);
            texture.upload();
            dirty = false;
        }
        return texture.getGlId();
    }
}
