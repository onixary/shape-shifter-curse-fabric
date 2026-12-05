package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class TransformativeDeerModel extends GeoModel<TransformativeDeerEntity> {
    public static final Identifier MODEL = new Identifier("shape_shifter_curse_fabric", "geo/deer.geo.json");
    public static final Identifier TEXTURE = new Identifier("shape_shifter_curse_fabric", "textures/entity/deer/deer.png");
    public static final Identifier ANIMATION = new Identifier("shape_shifter_curse_fabric", "animations/deer.json");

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
