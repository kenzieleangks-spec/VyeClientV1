package com.vye.clientv1;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public class EspRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;
            MatrixStack matrices = context.matrixStack();
            if (matrices == null) return;

            // 1. Player & Mob ESP
            for (Entity entity : mc.world.getEntities()) {
                if (entity == mc.player || entity.isInvisible()) continue;
                if (entity instanceof PlayerEntity) {
                    drawBox(matrices, context.consumers(), entity.getBoundingBox(), 0xFFFF3333);
                } else if (entity instanceof MobEntity) {
                    drawBox(matrices, context.consumers(), entity.getBoundingBox(), 0xFFFFAA00);
                } else if (entity instanceof ItemEntity) {
                    drawBox(matrices, context.consumers(), entity.getBoundingBox(), 0xFF00E5FF);
                }
            }

            // 2. Stash & Spawner ESP (radius 3 chunk sekitar)
            BlockPos origin = mc.player.getBlockPos();
            int cr = 3;
            int cpx = origin.getX() >> 4;
            int cpz = origin.getZ() >> 4;

            for (int cx = cpx - cr; cx <= cpx + cr; cx++) {
                for (int cz = cpz - cr; cz <= cpz + cr; cz++) {
                    WorldChunk chunk = mc.world.getChunk(cx, cz);
                    if (chunk == null) continue;
                    for (int x = 0; x < 16; x++) {
                        for (int z = 0; z < 16; z++) {
                            for (int y = mc.world.getBottomY(); y < mc.world.getTopY(); y++) {
                                BlockPos pos = new BlockPos((cx << 4) + x, y, (cz << 4) + z);
                                var state = chunk.getBlockState(pos);
                                if (state.isOf(Blocks.CHEST) || state.isOf(Blocks.BARREL)
                                        || state.isOf(Blocks.SHULKER_BOX) || state.isOf(Blocks.TRAPPED_CHEST)
                                        || state.isOf(Blocks.ENDER_CHEST)) {
                                    drawBox(matrices, context.consumers(),
                                            new Box(pos).expand(0.1), 0xFFFF00FF);
                                } else if (state.isOf(Blocks.SPAWNER)) {
                                    drawBox(matrices, context.consumers(),
                                            new Box(pos).expand(0.1), 0xFFFFCC00);
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    private static void drawBox(MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider consumers,
                                Box box, int color) {
        if (consumers == null) return;
        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLines());
        WorldRenderer.drawBox(matrices, vc,
                box.minX, box.minY, box.minZ,
                box.maxX, box.maxY, box.maxZ,
                (color >> 16 & 0xFF) / 255f,
                (color >> 8 & 0xFF) / 255f,
                (color & 0xFF) / 255f,
                1.0f);
    }
}
