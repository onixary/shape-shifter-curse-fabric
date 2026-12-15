package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class TransformativeDeerModel extends GeoModel<TransformativeDeerEntity> {
    public static final Identifier MODEL = new Identifier("shape-shifter-curse", "geo/entity/sika_deer_spirit.geo.json");
    public static final Identifier TEXTURE = new Identifier("shape-shifter-curse", "textures/form/form_sika_deer_3/form_sika_deer_3.png");
    public static final Identifier ANIMATION = new Identifier("shape-shifter-curse", "animations/sika_deer_spirit.animation.json");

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
