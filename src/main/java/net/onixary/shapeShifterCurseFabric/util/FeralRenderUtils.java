package net.onixary.shapeShifterCurseFabric.util;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;

public class FeralRenderUtils {
    // 思考了一下 旧逻辑是OR判断 完全可以用Mixin解决 而且基本没人会改这个功能
    // 可以加几个参数给Mixin用 还能节省一定的性能 可惜mainStack和offStack在调用处不太常见 否则可以把这2个参数也放进去
    public static boolean useVanillaHands(@NotNull PlayerEntity player, @NotNull IForm form) {
        return FormUtils.DisableItemMouthRender.hasFlag(form);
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
