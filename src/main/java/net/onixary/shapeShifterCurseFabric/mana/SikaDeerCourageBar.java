package net.onixary.shapeShifterCurseFabric.mana;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.util.UIPositionUtils;

@Environment(EnvType.CLIENT)
public final class SikaDeerCourageBar implements IManaRender {
    private static final Identifier TEXTURE = ShapeShifterCurseFabric.identifier("textures/gui/deer_courage.png");

    @Override
    public void render(DrawContext context, float tickDelta) {
        var client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.player == null) return;

        var pos = UIPositionUtils.getManaBarPosition();
        int x = pos.getLeft();
        int y = pos.getRight();
        int fill = (int) (ManaUtils.getPlayerManaPercent(client.player, 0d) * 71);
        // 鹿角 8px + 间隔 1px + 条身 71px，与红狐魔力条同宽。
        context.drawTexture(TEXTURE, x, y - 2, 73, 8, 8, 8);
        context.drawTexture(TEXTURE, x + 9, y, 0, 0, 71, 5);
        context.drawTexture(TEXTURE, x + 9, y - 2, 0, 8, fill, 8);
    }
}
