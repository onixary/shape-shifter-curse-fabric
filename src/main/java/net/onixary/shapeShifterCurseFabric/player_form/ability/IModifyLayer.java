package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;

public interface IModifyLayer {
    public void modify(PowerCalcContext context, PlayerEntity player);
}
