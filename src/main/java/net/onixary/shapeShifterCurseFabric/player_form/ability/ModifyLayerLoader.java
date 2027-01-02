package net.onixary.shapeShifterCurseFabric.player_form.ability;

import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.util.util.PriorityLoadableLoader;

import java.util.Map;

public class ModifyLayerLoader extends PriorityLoadableLoader<NormalModifyLayer> {
    @Override
    public String getFolderName() {
        return "ssc_modify_layer";
    }

    @Override
    public Identifier getFabricId() {
        return ShapeShifterCurseFabric.identifier("ssc_modify_layer");
    }

    @Override
    public void reload(ResourceManager manager) {
        RegModifyLayers.layersDP.clear();
        Map<Identifier, NormalModifyLayer> layers = this.reload(new NormalModifyLayer(), manager);
        for (Map.Entry<Identifier, NormalModifyLayer> entry : layers.entrySet()) {
            RegModifyLayers.registerDP(entry.getKey(), entry.getValue());
        }
    }
}
