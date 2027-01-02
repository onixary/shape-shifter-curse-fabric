package net.onixary.shapeShifterCurseFabric.features;

import dev.tr7zw.firstperson.FirstPersonModelCore;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.util.FeralRenderUtils;
import net.onixary.shapeShifterCurseFabric.util.FormTextureUtils;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ExtraItemFeatureRenderer <T extends LivingEntity, M extends EntityModel<T>> extends FeatureRenderer<T, M> {
    private static final boolean IS_FIRST_PERSON_MOD_LOADED = FabricLoader.getInstance().isModLoaded("firstperson");
    private static boolean IS_FIRST_PERSON_MOD_NEW_VERSION = false;
    private static boolean IS_FIRST_PERSON_MOD_VERSION_CHECK_FAIL = false;

    public ExtraItemFeatureRenderer(FeatureRendererContext<T, M> context) {
        super(context);
    }

    static {
        if (IS_FIRST_PERSON_MOD_LOADED) {
            try {
                Optional<ModContainer> FPM_Container = FabricLoader.getInstance().getModContainer("firstperson");
                if (FPM_Container.isPresent()) {
                    IS_FIRST_PERSON_MOD_NEW_VERSION = FPM_Container.get().getMetadata().getVersion().compareTo(Version.parse("2.6.0")) >= 0;
                }
            } catch (Exception e) {
                ShapeShifterCurseFabric.LOGGER.error("Failed to check FirstPerson Mod version");
                IS_FIRST_PERSON_MOD_VERSION_CHECK_FAIL = true;
            }
        }
    }

    @Override
    public void render(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            T livingEntity,
            float limbAngle,
            float limbDistance,
            float tickDelta,
            float animationProgress,
            float headYaw,
            float headPitch
    ) {

        // 口叼物品统一由第一人称物品层绘制，这里只调整 FirstPerson 的身体偏移。
        if (!IS_FIRST_PERSON_MOD_LOADED || IS_FIRST_PERSON_MOD_VERSION_CHECK_FAIL
                || !ShapeShifterCurseFabric.clientConfig.enableChangeFPMConfig) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!(livingEntity instanceof AbstractClientPlayerEntity player)
                || player != client.player || !client.options.getPerspective().isFirstPerson()) return;
        IForm curForm = FormTextureUtils.getPlayerForm_Render(player);
        if (curForm.getBodyType() != PlayerFormBodyType.FERAL) return;

        int defaultOffset = IS_FIRST_PERSON_MOD_NEW_VERSION ? 12 : -25;
        // 梅花鹿低头时，通用四足偏移会让胸背和前腿挡住视野。
        int offset = FeralRenderUtils.useVanillaHands(player, curForm) || FormUtils.EIFNoModifyFPMConfigInFeral.hasFlag(curForm) ? 0 : defaultOffset;
        var config = FirstPersonModelCore.instance.getConfig();
        config.xOffset = offset;
        config.sitXOffset = offset;
        config.sneakXOffset = offset;
    }
}
