package net.onixary.shapeShifterCurseFabric.screen_effect;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static net.onixary.shapeShifterCurseFabric.additional_power.EntityMarkerAction.MAX_SLOT;

/** Render model IDs against a private depth buffer: marked models occlude each other, terrain never does. */
public final class EntityMarkers {
    private static final EntityMarkerPalette palette = new EntityMarkerPalette();
    private static final EntityMarkerState markers = new EntityMarkerState();
    private static ClientWorld world;
    private static final Matrix4f vp = new Matrix4f();
    private static Frustum frustum;
    private static ShaderProgram ids, overlay;
    private static Framebuffer mask;
    private static final Map<Identifier, BufferBuilder> batches = new LinkedHashMap<>();
    private static final ArrayList<BufferBuilder> pool = new ArrayList<>();

    public static void register() {
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(palette);
        CoreShaderRegistrationCallback.EVENT.register(ctx -> {
            ctx.register(ShapeShifterCurseFabric.identifier("entity_marker_id"), VertexFormats.POSITION_COLOR_TEXTURE, p -> ids = p);
            ctx.register(ShapeShifterCurseFabric.identifier("entity_marker_overlay"), VertexFormats.POSITION, p -> overlay = p);
        });
        ClientTickEvents.END_WORLD_TICK.register(current -> {
            if (current == world && markers.active()) markers.tick();
        });
        WorldRenderEvents.START.register(ctx -> {
            if (world != null && world != ctx.world()) reset();
            if (!markers.active()) return;
            var view = ctx.matrixStack().peek().getPositionMatrix();
            vp.set(ctx.projectionMatrix()).mul(view);
            frustum = new Frustum(view, ctx.projectionMatrix());
            var eye = ctx.camera().getPos();
            frustum.setPosition(eye.x, eye.y, eye.z);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            reset();
            if (mask != null) mask.delete();
            mask = null;
            pool.clear();
        });
    }

    private static void reset() {
        markers.clear();
        world = null;
        frustum = null;
    }

    public static void show(ClientWorld current, int slot, int ticks) {
        if (current == null || slot < 1 || slot > MAX_SLOT || ticks <= 0) return;
        if (current != world) reset();
        world = current;
        markers.show(slot, ticks);
    }

    public static void showTarget(ClientWorld current, UUID target, int mask, int ticks) {
        if (current == null || mask <= 0 || mask >= (1 << MAX_SLOT) || ticks <= 0) return;
        if (current != world) reset();
        world = current;
        markers.showTarget(target, mask, ticks);
    }

    public static void render(float delta) {
        if (!markers.active() || frustum == null) return;
        var client = MinecraftClient.getInstance();
        var eye = client.gameRenderer.getCamera().getPos();
        var dispatcher = client.getEntityRenderDispatcher();
        for (Entity e : world.getEntities()) {
            int matches = markers.matches(e.getUuid(), palette.slots(e.getType()));
            if (matches == 0 || (e == client.getCameraEntity() && client.options.getPerspective().isFirstPerson())) continue;
            if (!dispatcher.shouldRender(e, frustum, eye.x, eye.y, eye.z)) continue;
            collect(client, e, eye, delta, Integer.numberOfTrailingZeros(matches) + 1);
        }
        if (!batches.isEmpty()) draw(client);
        frustum = null;
    }

    private static void collect(MinecraftClient client, Entity e, Vec3d eye, float delta, int slot) {
        var renderer = client.getEntityRenderDispatcher().getRenderer(e);
        var pos = e.getLerpedPos(delta).subtract(eye).add(renderer.getPositionOffset(e, delta));
        MatrixStack matrices = new MatrixStack();
        matrices.translate(pos.x, pos.y, pos.z);
        renderer.render(e, MathHelper.lerp(delta, e.prevYaw, e.getYaw()), delta, matrices, layer -> {
            // Like vanilla glowing, only model layers with an outline contribute; not labels, shadows or glint.
            if (!(layer instanceof RenderLayer.MultiPhase model) || (!layer.isOutline() && layer.getAffectedOutline().isEmpty())
                    || layer.getDrawMode() != VertexFormat.DrawMode.QUADS) return DiscardVertices.INSTANCE;
            var texture = model.getPhases().texture.getId();
            if (texture.isEmpty()) return DiscardVertices.INSTANCE;
            var buffer = batches.computeIfAbsent(texture.get(), key -> {
                int index = batches.size();
                if (index == pool.size()) pool.add(new BufferBuilder(4096));
                BufferBuilder b = pool.get(index);
                b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR_TEXTURE);
                return b;
            });
            return new OutlineVertexConsumerProvider.OutlineVertexConsumer(buffer, slot, 0, 0, 255);
        }, LightmapTextureManager.MAX_LIGHT_COORDINATE);
    }

    private static void draw(MinecraftClient client) {
        Framebuffer main = client.getFramebuffer();
        ShaderProgram previous = RenderSystem.getShader();
        int texture0 = RenderSystem.getShaderTexture(0), texture1 = RenderSystem.getShaderTexture(1);
        try {
            if (mask == null) mask = new SimpleFramebuffer(main.textureWidth, main.textureHeight, true, MinecraftClient.IS_SYSTEM_MAC);
            else if (mask.textureWidth != main.textureWidth || mask.textureHeight != main.textureHeight)
                mask.resize(main.textureWidth, main.textureHeight, MinecraftClient.IS_SYSTEM_MAC);
            RenderSystem.depthMask(true);
            mask.setClearColor(0, 0, 0, 0);
            mask.clear(MinecraftClient.IS_SYSTEM_MAC);
            mask.beginWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            RenderSystem.setShader(() -> ids);
            ids.getUniform("WorldVP").set(vp);
            batches.forEach((texture, builder) -> {
                var data = builder.endNullable();
                if (data != null) {
                    RenderSystem.setShaderTexture(0, texture);
                    BufferRenderer.drawWithGlobalProgram(data);
                }
            });

            main.beginWrite(true);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(() -> overlay);
            RenderSystem.setShaderTexture(0, mask.getColorAttachment());
            RenderSystem.setShaderTexture(1, palette.textureId());
            var b = Tessellator.getInstance().getBuffer();
            b.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION);
            b.vertex(-1, -1, 0).next(); b.vertex(3, -1, 0).next(); b.vertex(-1, 3, 0).next();
            BufferRenderer.drawWithGlobalProgram(b.end());
        } finally {
            batches.clear();
            main.beginWrite(true);
            RenderSystem.setShaderTexture(0, texture0);
            RenderSystem.setShaderTexture(1, texture1);
            RenderSystem.setShader(() -> previous);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    private enum DiscardVertices implements VertexConsumer {
        INSTANCE;
        public VertexConsumer vertex(double x,double y,double z) { return this; }
        public VertexConsumer color(int r,int g,int b,int a) { return this; }
        public VertexConsumer texture(float u,float v) { return this; }
        public VertexConsumer overlay(int u,int v) { return this; }
        public VertexConsumer light(int u,int v) { return this; }
        public VertexConsumer normal(float x,float y,float z) { return this; }
        public void next() {}
        public void fixedColor(int r,int g,int b,int a) {}
        public void unfixColor() {}
    }
}
