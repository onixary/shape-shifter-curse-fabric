package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.perk.IPerk;
import net.onixary.shapeShifterCurseFabric.perk.PerkUtils;
import net.onixary.shapeShifterCurseFabric.perk.RegPerks;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;

import java.util.List;

public class PerkModifyLayer implements IModifyLayer {
    public static final Identifier ID = ShapeShifterCurseFabric.identifier("perk");
    public static final PerkModifyLayer INSTANCE = new PerkModifyLayer();

    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {
        PlayerFormComponent component = PlayerFormComponent.COMPONENT.get(player);
        PerkUtils.removeInValidPerk(player, component.nowPerkTree);  // 我感觉不太适合在这里调用这个函数 不过不调用还得单独做是否应用的逻辑
        List<Identifier> perkList = component.formPerkMap.get(component.nowPerkTree);
        IForm form = FormUtils.getPlayerForm(player);
        if (perkList == null) return;
        for (Identifier perkID : perkList) {
            IPerk perkData = RegPerks.getPerk(perkID);
            if (perkData == null) {
                continue;
            }
            perkData.onLoad(player, form);
            Identifier modifyLayer = perkData.getModifyLayer(player, form);
            if (modifyLayer == null) {
                continue;
            }
            IModifyLayer layer = RegModifyLayers.get(modifyLayer);
            if (layer == null) {
                continue;
            }
            layer.modify(context, player);
        }
    }

    public static void mountEvents() {
        PlayerAbilityUtils.MODIFY_LAYER_ADD_STAGE.register(PlayerAbilityUtils.ON_PHASE, ((context, player) -> {
            context.addLayer(INSTANCE, ID, 2000);
        }));
    }
}
