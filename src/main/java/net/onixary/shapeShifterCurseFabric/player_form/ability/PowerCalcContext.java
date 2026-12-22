package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.util.util.PriorityList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PowerCalcContext {
    public PriorityList<IModifyLayer> layers = new PriorityList<>();

    public HashMap<Identifier, Integer> powerMap = new HashMap<>();  // 用于计算Power是否应该启用 >0代表启用

    public void addLayer(IModifyLayer layer, Identifier layerID, int priority) {
        layers.add(layer, priority, layerID);
    }

    public void removeLayer(Identifier layerID) {
        layers.removeById(layerID);
    }

    public void __addLayers(PlayerEntity player) {
        PlayerAbilityUtils.MODIFY_LAYER_ADD_STAGE.invoker().modifyLayerCalc(this, player);
    }

    public void __executeLayer(PlayerEntity player) {
        PlayerAbilityUtils.MODIFY_LAYER_CALC_PRE.invoker().modifyLayerCalc(this, player);
        List<IModifyLayer> layers = this.layers.calc();
        for (IModifyLayer layer : layers) {
            layer.modify(this, player);
        }
        PlayerAbilityUtils.MODIFY_LAYER_CALC_AFTER.invoker().modifyLayerCalc(this, player);
        PlayerAbilityUtils.MODIFY_LAYER_CALC_END.invoker().modifyLayerCalc(this, player);
    }

    public PowerSet __collectResult() {
        List<Identifier> powers = new ArrayList<>();
        for (Identifier id : powerMap.keySet()) {
            if (powerMap.get(id) > 0) {
                powers.add(id);
            }
        }
        return new PowerSet(powers);
    }

    public PowerSet __calc(PlayerEntity player) {
        this.layers.clear();
        this.powerMap.clear();
        __addLayers(player);
        __executeLayer(player);
        return __collectResult();
    }

    public static PowerSet calc(PlayerEntity player) {
        return new PowerCalcContext().__calc(player);
    }
}
