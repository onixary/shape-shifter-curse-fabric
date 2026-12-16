package net.onixary.shapeShifterCurseFabric.player_animation.form_animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.MOD_ID;

public class AnimationTransform {
    private AnimationTransform() {
    }

    private static AnimationHolder anim_on_transform_default = AnimationHolder.EMPTY;
    private static AnimationHolder anim_on_transform_normal_to_feral = AnimationHolder.EMPTY;
    private static AnimationHolder anim_on_transform_feral_to_normal = AnimationHolder.EMPTY;
    private static AnimationHolder anim_on_transform_feral_to_feral = AnimationHolder.EMPTY;


    // 旧扩展仍可取整段动画。V3 使用 IForm.getTransformAnim，不在通用初始化时加载客户端资源。
    public static AnimationHolder getFormAnimToPlay(IForm curForm, IForm toForm) {
        if (anim_on_transform_default == AnimationHolder.EMPTY && FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            registerAnims();
        }
        // 适配Feral，根据当前形态和目标形态返回对应的动画
        // 添加null捕获防止恶性bug
        if(curForm == null || toForm == null){
            //ShapeShifterCurseFabric.LOGGER.info("getFormAnimToPlay called with null curForm or null toForm, returning default animation.");
            return anim_on_transform_default;
        }

        try {
            boolean curIsFeral = curForm.getBodyType() == PlayerFormBodyType.FERAL;
            boolean toIsFeral = toForm.getBodyType() == PlayerFormBodyType.FERAL;

            if(!curIsFeral && toIsFeral)
            {
                return anim_on_transform_normal_to_feral;
            }
            else if(curIsFeral && !toIsFeral)
            {
                return anim_on_transform_feral_to_normal;
            }
            else if(curIsFeral && toIsFeral)
            {
                return anim_on_transform_feral_to_feral;
            }
            return anim_on_transform_default;
        } catch (Exception e) {
            ShapeShifterCurseFabric.LOGGER.error("Error in getFormAnimToPlay: " + e.getMessage());
            return anim_on_transform_default;
        }
    }

    public static void registerAnims() {
        anim_on_transform_default = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform"), true);
        anim_on_transform_normal_to_feral = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform_normal_to_feral"), true);
        anim_on_transform_feral_to_normal = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform_feral_to_normal"), true);
        anim_on_transform_feral_to_feral = new AnimationHolder(new Identifier(MOD_ID, "player_on_transform_feral_to_feral"), true);
    }
}
