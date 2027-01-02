package net.onixary.shapeShifterCurseFabric.features;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.Arm;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.util.FeralRenderUtils;
import net.onixary.shapeShifterCurseFabric.util.FormTextureUtils;

/** Feral 第一人称物品姿势。物品选择和绘制由 HeldItemRenderer 负责。 */
@Environment(EnvType.CLIENT)
public final class CustomFeralItemRenderer {
	// 右手默认口叼姿势：X 向右，Y 向上，Z 越负离镜头越远；绕 Z 轴横放。
	private static final float MOUTH_OFFSET_X = 0.04F;
	private static final float MOUTH_OFFSET_Y = -0.44F;
	private static final float MOUTH_OFFSET_Z = -0.76F;
	private static final float MOUTH_ROLL_DEGREES = 65.0F;
	private static final float SHIELD_TRIDENT_SCALE = 0.6F;

	// 弩的第一人称模型已经平放，只需绕 Y 轴调整朝向。
	private static final float CROSSBOW_OFFSET_X = -0.08F;
	private static final float CROSSBOW_OFFSET_Y = -0.52F;
	private static final float CROSSBOW_OFFSET_Z = -0.72F;
	private static final float CROSSBOW_YAW_DEGREES = 10.0F;

	private static final ThreadLocal<Boolean> VANILLA_ITEM_PASS = new ThreadLocal<>();

	private CustomFeralItemRenderer() {}

	public static boolean usesFirstPersonItemLayer(PlayerEntity player) {
		MinecraftClient client = MinecraftClient.getInstance();
		IForm form = FormTextureUtils.getPlayerForm_Render(player);
		return player != null && player == client.player && client.options.getPerspective().isFirstPerson() && form.getBodyType() == PlayerFormBodyType.FERAL && !FeralRenderUtils.useVanillaHands(player, form);
	}

	// FPM 的身体层不绘制 Feral 物品，需让原版物品层正常更新、绘制。不要切换 FPM 的全局开关。
	public static void withVanillaItemPass(Runnable draw) {
		if (isVanillaItemPass()) {
			draw.run();
			return;
		}
		VANILLA_ITEM_PASS.set(true);
		try {
			draw.run();
		} finally {
			VANILLA_ITEM_PASS.remove();
		}
	}

	public static boolean isVanillaItemPass() {
		return VANILLA_ITEM_PASS.get() == Boolean.TRUE;
	}

	private static int side(Arm arm) {
		return arm == Arm.RIGHT ? 1 : -1;
	}

	public static void applyMouthPosition(MatrixStack matrices, Arm arm, ItemStack item, float swingProgress) {
		int side = side(arm);
		if (swingProgress != 0.0F) {
			// 原版 renderFirstPersonItem 的挥动位移，不叠加会把口叼物压出画面的装备下沉。
			float phase = MathHelper.sqrt(swingProgress) * MathHelper.PI;
			matrices.translate(side * -0.4F * MathHelper.sin(phase),
					0.2F * MathHelper.sin(2.0F * phase),
					-0.2F * MathHelper.sin(swingProgress * MathHelper.PI));
		}
		if (item.isOf(Items.CROSSBOW)) {
			matrices.translate(side * CROSSBOW_OFFSET_X, CROSSBOW_OFFSET_Y, CROSSBOW_OFFSET_Z);
		} else {
			matrices.translate(side * MOUTH_OFFSET_X, MOUTH_OFFSET_Y, MOUTH_OFFSET_Z);
		}
	}

	public static void applyMouthOrientation(MatrixStack matrices, Arm arm, ItemStack item) {
		int side = side(arm);
		if (item.isOf(Items.CROSSBOW)) {
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * CROSSBOW_YAW_DEGREES));
			return;
		}

		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * MOUTH_ROLL_DEGREES));
		if (item.getItem() instanceof ShieldItem || item.getItem() instanceof TridentItem) {
			matrices.scale(SHIELD_TRIDENT_SCALE, SHIELD_TRIDENT_SCALE, SHIELD_TRIDENT_SCALE);
		}
	}

	public static void applyRiptidePose(MatrixStack matrices, Arm arm) {
		int side = side(arm);
		matrices.translate(side * -0.4F, 0.8F, 0.3F);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 65.0F));
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -85.0F));
	}

	// 保留瞄准、蓄力和投掷姿势，独立于普通挥动。
	public static void applyDrawPose(MatrixStack matrices, Arm arm, ItemStack item, UseAction action, float elapsed) {
		int side = side(arm);
		float pull;
		if (action == UseAction.CROSSBOW) {
			// 上弦时让弩臂露在快捷栏上方。
			matrices.translate(side * -0.4785682F, 0.04F, 0.05731531F);
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(9.0F));
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 65.3F));
			pull = elapsed / CrossbowItem.getPullTime(item);
		} else if (action == UseAction.BOW) {
			matrices.translate(side * -0.2785682F, 0.18344387F, 0.15731531F);
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-13.935F));
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 35.3F));
			pull = elapsed / 20.0F;
			pull = (pull * pull + pull * 2.0F) / 3.0F;
		} else {
			matrices.translate(side * -0.5F, 0.7F, 0.1F);
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-55.0F));
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 35.3F));
			pull = elapsed / 10.0F;
		}
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -9.785F));
		pull = Math.min(pull, 1.0F);
		if (pull > 0.1F) {
			float shake = MathHelper.sin((elapsed - 0.1F) * 1.3F) * (pull - 0.1F);
			matrices.translate(0.0F, shake * 0.004F, 0.0F);
		}
		matrices.translate(0.0F, 0.0F, pull * (action == UseAction.SPEAR ? 0.2F : 0.04F));
		matrices.scale(1.0F, 1.0F, 1.0F + pull * 0.2F);
		matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(side * 45.0F));
	}
}
