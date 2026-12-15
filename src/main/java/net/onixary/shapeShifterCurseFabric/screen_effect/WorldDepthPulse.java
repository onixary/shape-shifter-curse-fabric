package net.onixary.shapeShifterCurseFabric.screen_effect;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.HashMap;
import java.util.Map;

/** A one-shot world-space pulse. Shaders share a depth snapshot, inverse view-projection,
 * camera-relative origin and growing radius; only the surface shading is effect-specific. */
public final class WorldDepthPulse {
    private static final Map<Identifier, ShaderProgram> shaders = new HashMap<>();
    private static final Matrix4f inverseViewProjection = new Matrix4f();
    private static Framebuffer depth;
    private static boolean captured;
    private static Pulse pulse;

    private record Pulse(ClientWorld world, Vec3d origin, Identifier shader, long start, int ticks, float range) {}

    public static void register() {
        CoreShaderRegistrationCallback.EVENT.register(ctx -> {
            Identifier scan = ShapeShifterCurseFabric.identifier("depth_scan");
            ctx.register(scan, VertexFormats.POSITION, shader -> shaders.put(scan, shader));
        });
        WorldRenderEvents.START.register(ctx -> {
            captured = false;
            if (pulse == null) return;
            if (pulse.world != ctx.world() || ctx.world().getTime() - pulse.start >= pulse.ticks) {
                pulse = null;
                return;
            }
            inverseViewProjection.set(ctx.projectionMatrix()).mul(ctx.matrixStack().peek().getPositionMatrix()).invert();
        });
        WorldRenderEvents.END.register(ctx -> {
            if (pulse != null) capture(MinecraftClient.getInstance().getFramebuffer());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            pulse = null;
            captured = false;
            if (depth != null) depth.delete();
            depth = null;
        });
    }

    public static void start(Entity owner, Identifier shader, int ticks, float range) {
        if (owner == MinecraftClient.getInstance().player) startAt(owner.getPos(), shader, ticks, range);
    }

    public static void startAt(Vec3d origin, Identifier shader, int ticks, float range) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || !shaders.containsKey(shader) || ticks <= 0 || range <= 0) return;
        pulse = new Pulse(client.world, origin, shader, client.world.getTime(), ticks, range);
    }

    private static void capture(Framebuffer main) {
        int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        try {
            if (depth == null) {
                depth = new SimpleFramebuffer(main.textureWidth, main.textureHeight, true, MinecraftClient.IS_SYSTEM_MAC);
            } else if (depth.textureWidth != main.textureWidth || depth.textureHeight != main.textureHeight) {
                depth.resize(main.textureWidth, main.textureHeight, MinecraftClient.IS_SYSTEM_MAC);
            }
            depth.copyDepthFrom(main);
            captured = true;
        } finally {
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
        }
    }

    /** Called after GameRenderer.renderWorld, before the HUD. Never sample an attached draw texture. */
    public static void render(float delta) {
        if (!captured || pulse == null) return;
        captured = false;
        MinecraftClient client = MinecraftClient.getInstance();
        ShaderProgram shader = shaders.get(pulse.shader);
        Vec3d origin = pulse.origin.subtract(client.gameRenderer.getCamera().getPos());
        shader.getUniform("InvViewProj").set(inverseViewProjection);
        shader.getUniform("Origin").set((float) origin.x, (float) origin.y, (float) origin.z);
        shader.getUniform("Radius").set(pulse.range * ((client.world.getTime() - pulse.start) + delta) / pulse.ticks);

        client.getFramebuffer().beginWrite(true);
        var previousShader = RenderSystem.getShader();
        int previousTexture = RenderSystem.getShaderTexture(0);
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, depth.getDepthAttachment());
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            BufferBuilder b = Tessellator.getInstance().getBuffer();
            b.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION);
            b.vertex(-1, -1, 0).next();
            b.vertex(3, -1, 0).next();
            b.vertex(-1, 3, 0).next();
            BufferRenderer.drawWithGlobalProgram(b.end());
        } finally {
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.setShaderTexture(0, previousTexture);
            RenderSystem.setShader(() -> previousShader);
        }
    }
}
