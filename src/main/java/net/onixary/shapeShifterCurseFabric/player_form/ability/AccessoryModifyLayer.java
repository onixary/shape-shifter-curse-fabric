package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.items.accessory.AccessoryItem;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.util.TrinketUtils;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AccessoryModifyLayer implements IModifyLayer {
    public static final Identifier ID = ShapeShifterCurseFabric.identifier("accessory");
    public static final AccessoryModifyLayer INSTANCE = new AccessoryModifyLayer();

    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {
        List<Identifier> layerIDs = AccessoryUtils.calc(player);
        for (Identifier layerID : layerIDs) {
            @Nullable IModifyLayer modifyLayer = RegModifyLayers.get(layerID);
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
