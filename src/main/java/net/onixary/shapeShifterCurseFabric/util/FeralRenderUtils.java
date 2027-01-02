package net.onixary.shapeShifterCurseFabric.util;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.List;

public class FeralRenderUtils {
    /**
     * Client entrypoint "shape-shifter-curse:feral_held_item_override" (since 1.10.5).
     * Return true to use hands instead of the feral mouth/back and FirstPerson item layers.
     * Does not override a separate hide-item power. In fabric.mod.json a public static
     * boolean method taking PlayerEntity can be registered as "package.Handler::useHands".
     */
    @FunctionalInterface
    public interface HeldItemOverride {
        boolean useVanillaHands(PlayerEntity player);
    }

    private static final List<HeldItemOverride> HELD_ITEM_OVERRIDES = FabricLoader.getInstance()
            .getEntrypoints("shape-shifter-curse:feral_held_item_override", HeldItemOverride.class);

    public static boolean useVanillaHands(PlayerEntity player) {
        for (var override : HELD_ITEM_OVERRIDES) {
            if (override.useVanillaHands(player)) return true;
        }
        return false;
    }

    public final static HashSet<Identifier> FeralMouthItemBlackList = new HashSet<>();
    static {
        FeralMouthItemBlackList.add(new Identifier("tacz", "modern_kinetic_gun"));
    }

    public static boolean isFeralMouthItemBlackListed(Identifier identifier) {
        return FeralMouthItemBlackList.contains(identifier);
    }

    public static boolean isFeralMouthItemBlackListed(ItemStack itemStack) {
        try {
            return FeralMouthItemBlackList.contains(Registries.ITEM.getId(itemStack.getItem()));
        } catch (Exception e) {
            return false;
        }
    }
}
