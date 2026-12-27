package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import org.jetbrains.annotations.Nullable;

public class FormModifyLayer implements IModifyLayer {
    public static final Identifier ID = ShapeShifterCurseFabric.identifier("form");
    public static final FormModifyLayer INSTANCE = new FormModifyLayer();

    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {
        IForm form = FormUtils.getPlayerForm(player);
        @Nullable IModifyLayer layer = form.getModifyLayers(player);
        if (layer != null) {
            layer.modify(context, player);
        }
    }

    public static void mountEvents() {
        PlayerAbilityUtils.MODIFY_LAYER_ADD_STAGE.register(PlayerAbilityUtils.ON_PHASE, ((context, player) -> {
            context.addLayer(INSTANCE, ID, 1000);
        }));
    }
}
