package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.util.TrinketUtils;

import java.util.List;

public class AccessoryModifyLayer implements IModifyLayer {
    public static final Identifier ID = ShapeShifterCurseFabric.identifier("accessory");
    public static final AccessoryModifyLayer INSTANCE = new AccessoryModifyLayer();

    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {
        List<IModifyLayer> layerIDs = TrinketUtils.calc(player);
        for (IModifyLayer modifyLayer : layerIDs) {
            if (modifyLayer != null) {
                modifyLayer.modify(context, player);
            }
        }
    }

    public static void mountEvents() {
        PlayerAbilityUtils.MODIFY_LAYER_ADD_STAGE.register(PlayerAbilityUtils.ON_PHASE, ((context, player) -> {
            context.addLayer(INSTANCE, ID, 3000);
        }));
    }
}
