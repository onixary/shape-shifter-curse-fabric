package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class TransformativeDeerModel extends GeoModel<TransformativeDeerEntity> {
    public static final Identifier MODEL = new Identifier("shape-shifter-curse", "geo/entity/test_tmob.geo.json");
    public static final Identifier TEXTURE = new Identifier("shape-shifter-curse", "textures/entity/mob/test_tmob.png");
    public static final Identifier ANIMATION = new Identifier("shape-shifter-curse", "animations/test_tmob.json");

    @Override
    public Identifier getModelResource(TransformativeDeerEntity animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(TransformativeDeerEntity animatable) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(TransformativeDeerEntity animatable) {
        return ANIMATION;
    }
}
