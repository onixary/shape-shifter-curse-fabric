package net.onixary.shapeShifterCurseFabric.perk;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.util.util.cost.BaseCost;
import net.onixary.shapeShifterCurseFabric.util.util.cost.ICost;

// Server Side
public interface IPerk {
    Identifier getID();

    default boolean canRepeat() {  // 可重复升级
        return false;
    }

    default void onGain(PlayerEntity player, IForm form) {
        if (!canRepeat()) {
            this.onLoad(player, form);
        }
    }

    default boolean canGain(PlayerEntity player, IForm form) {
        return true;  // Tier 和 DependentPerkID 的判定由 PerkTree 处理
    }

    default void onLoad(PlayerEntity player, IForm form) { }

    // 非动态数据 仅在开UI时同步
    default ICost getCost() {
        return new BaseCost();
    }

    default Identifier getModifyLayer(PlayerEntity player, IForm form) {
        Identifier perkID = this.getID();
        return Identifier.of(perkID.getNamespace(), "perk/" + perkID.getPath());
    }
}
