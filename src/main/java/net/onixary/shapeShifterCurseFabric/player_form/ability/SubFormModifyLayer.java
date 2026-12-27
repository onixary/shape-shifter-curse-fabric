package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.ISubForm;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import org.jetbrains.annotations.Nullable;

public class SubFormModifyLayer implements IModifyLayer {
    public static final Identifier ID = ShapeShifterCurseFabric.identifier("sub_form");
    public static final SubFormModifyLayer INSTANCE = new SubFormModifyLayer();

    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {
        IForm form = FormUtils.getPlayerForm(player);
        // 其实可以强制转换的
        if (!(form instanceof ISubForm subForm) || !subForm.isSubForm()) {
            return;
        }
        @Nullable IModifyLayer layer = subForm.getSubFormModifyLayers(player);
        if (layer != null) {
            layer.modify(context, player);
        }
    }

    public static void mountEvents() {
        PlayerAbilityUtils.MODIFY_LAYER_ADD_STAGE.register(PlayerAbilityUtils.ON_PHASE, ((context, player) -> {
            IForm form = FormUtils.getPlayerForm(player);
            if (!(form instanceof ISubForm subForm) || !subForm.isSubForm()) {
                return;
            }
            context.addLayer(INSTANCE, ID, 1500);
        }));
    }
}
