package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class TransformativeDeerEntityRenderer extends GeoEntityRenderer<TransformativeDeerEntity> {
    private static final Identifier EMISSION = new Identifier("shape-shifter-curse", "textures/entity/mob/sika_deer_spirit_emission.png");

    public TransformativeDeerEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new TransformativeDeerModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this) {
            @Override
            protected RenderLayer getRenderType(TransformativeDeerEntity entity) {
                // GeckoLib supplies full light; the emissive shader would discard alpha 18/255.
                return RenderLayer.getEntityNoOutline(EMISSION);
            }
        });
    }
}
