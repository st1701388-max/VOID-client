package com.voidclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class VOIDClient implements ClientModInitializer {
    public static final Settings SETTINGS = new Settings();
    private static KeyMapping openGui;
    private static int scanClock;
    private static final List<MarkedBlock> MARKED = new ArrayList<>();

    @Override public void onInitializeClient() {
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.voidclient.open_gui", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) client.setScreen(new ClickGuiScreen());
            if (++scanClock >= 10) { scanClock = 0; scan(client); }
        });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> render(context.matrices(), context.consumers()));
    }

    private static void scan(Minecraft client) {
        if (client.level == null || client.player == null) { MARKED.clear(); return; }
        MARKED.clear();
        BlockPos origin = client.player.blockPosition();
        int radius = SETTINGS.range;
        BlockPos.betweenClosedStream(origin.offset(-radius, -radius, -radius), origin.offset(radius, radius, radius))
                .forEach(pos -> {
                    BlockState state = client.level.getBlockState(pos);
                    boolean chest = state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST) || state.is(Blocks.BARREL);
                    boolean shulker = state.getBlock() instanceof net.minecraft.world.level.block.ShulkerBoxBlock;
                    boolean dropper = state.is(Blocks.DROPPER) || state.is(Blocks.DISPENSER);
                    boolean storage = (SETTINGS.chests && chest) || (SETTINGS.shulkers && shulker)
                            || (SETTINGS.droppers && dropper);
                    boolean spawner = state.is(Blocks.SPAWNER);
                    if ((SETTINGS.storageEnabled && storage) || (SETTINGS.spawnerEnabled && spawner)) {
                        MARKED.add(new MarkedBlock(pos.immutable(), spawner));
                    }
                });
    }

    private static void render(com.mojang.blaze3d.vertex.PoseStack matrices,
                               net.minecraft.client.renderer.MultiBufferSource buffers) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null || buffers == null) return;
        Vec3 camera = client.gameRenderer.getMainCamera().position();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        for (MarkedBlock marked : MARKED) {
            Settings.Color color = marked.spawner ? SETTINGS.spawnerColor : SETTINGS.storageColor;
            int alpha = (int)(255 * (marked.spawner ? SETTINGS.spawnerOpacity : SETTINGS.storageOpacity));
            AABB box = new AABB(marked.pos);
            LevelRenderer.renderLineBox(matrices, lines, box,
                    color.r / 255f, color.g / 255f, color.b / 255f, alpha / 255f);
        }
        matrices.popPose();
    }

    public record MarkedBlock(BlockPos pos, boolean spawner) {}

    public static final class Settings {
        public boolean storageEnabled = true, spawnerEnabled = true;
        public boolean chests = true, shulkers = true, droppers = true;
        public int range = 32;
        public float storageOpacity = 0.85f, spawnerOpacity = 0.95f;
        public Color storageColor = new Color(255, 55, 75), spawnerColor = new Color(255, 180, 45);
        public enum Mode { OUTLINE, FILLED, BOTH }
        public Mode storageMode = Mode.OUTLINE, spawnerMode = Mode.OUTLINE;
        public static final class Color {
            public int r, g, b;
            public Color(int r, int g, int b) { this.r=r; this.g=g; this.b=b; }
        }
    }
}
