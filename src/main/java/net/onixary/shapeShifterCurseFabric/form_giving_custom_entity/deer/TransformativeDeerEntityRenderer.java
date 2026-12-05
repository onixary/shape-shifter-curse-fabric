package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TransformativeDeerEntityRenderer extends GeoEntityRenderer<TransformativeDeerEntity> {
    public TransformativeDeerEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new TransformativeDeerModel());
    }
}
