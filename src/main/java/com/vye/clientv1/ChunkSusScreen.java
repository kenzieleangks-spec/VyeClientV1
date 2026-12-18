package com.vye.clientv1;

import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public class ChunkSusScreen extends Screen {
    private static final int GRID = 7; // 7x7 chunk di sekitar player
    private static final int CELL = 26;

    public ChunkSusScreen() {
        super(Text.literal("Chunk SUS Finder"));
    }

    private int scoreChunk(WorldChunk chunk) {
        int score = 0;
        int torches = 0, chests = 0, cobble = 0;

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int topY = chunk.getHeightmap(net.minecraft.world.Heightmap.Type.WORLD_SURFACE).get(x, z);
                BlockPos pos = new BlockPos(chunk.getPos().getStartX() + x, topY - 1, chunk.getPos().getStartZ() + z);
                var state = chunk.getBlockState(pos);

                if (state.isOf(Blocks.TORCH) || state.isOf(Blocks.LANTERN)
                        || state.isOf(Blocks.CAMPFIRE)) torches++;
                if (state.isOf(Blocks.CHEST) || state.isOf(Blocks.BARREL)
                        || state.isOf(Blocks.SHULKER_BOX)) chests++;
                if (state.isOf(Blocks.COBBLESTONE) || state.isOf(Blocks.OAK_PLANKS)
                        || state.isOf(Blocks.STONE_BRICKS)) cobble++;
            }
        }

        if (torches >= 3) score += 20;
        if (torches >= 8) score += 15;
        if (chests >= 1) score += 30;
        if (cobble >= 20) score += 25;
        if (cobble >= 60) score += 10;

        return Math.min(score, 100);
    }

    private int colorFor(int score) {
        if (score >= 61) return 0xFFFF3333; // Merah SUS
        if (score >= 31) return 0xFFFFAA00; // Kuning Curiga
        return 0xFF33FF66;                  // Hijau Aman
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xDD0B0F14);

        ctx.fill(0, 0, width, 28, 0xFF000000);
        ctx.drawText(textRenderer, "VYE CLIENT - CHUNK SUS FINDER", 10, 10, 0xFF00E5FF, true);
        ctx.drawText(textRenderer, "C / ESC = Tutup", width - 110, 10, 0xFF888888, true);

        if (client == null || client.player == null || client.world == null) return;

        int cpx = client.player.getBlockPos().getX() >> 4;
        int cpz = client.player.getBlockPos().getZ() >> 4;

        int gridPixels = GRID * CELL;
        int startX = width / 2 - gridPixels / 2;
        int startY = height / 2 - gridPixels / 2;

        for (int cz = -GRID / 2; cz <= GRID / 2; cz++) {
            for (int cx = -GRID / 2; cx <= GRID / 2; cx++) {
                int chunkX = cpx + cx;
                int chunkZ = cpz + cz;
                WorldChunk chunk = client.world.getChunk(chunkX, chunkZ);
                int score = chunk != null ? scoreChunk(chunk) : 0;

                int px = startX + (cx + GRID / 2) * CELL;
                int py = startY + (cz + GRID / 2) * CELL;

                ctx.fill(px + 1, py + 1, px + CELL - 1, py + CELL - 1, colorFor(score));
                ctx.fill(px, py, px + CELL, py + 1, 0xFF000000);
            }
        }

        // Marker player di tengah
        int centerX = startX + (GRID / 2) * CELL + CELL / 2;
        int centerY = startY + (GRID / 2) * CELL + CELL / 2;
        ctx.fill(centerX - 2, centerY - 2, centerX + 2, centerY + 2, 0xFFFFFFFF);

        // Legend
        int ly = startY + gridPixels + 12;
        ctx.drawText(textRenderer, "🟩 Aman   🟨 Curiga   🟥 SUS (Kemungkinan Base/Stash)",
                startX, ly, 0xFFFFFFFF, true);

        ctx.drawText(textRenderer,
                "Chunk kamu: (" + cpx + ", " + cpz + ")",
                startX, ly + 12, 0xFFAAAAAA, true);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
