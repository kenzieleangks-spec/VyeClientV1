package com.vye.clientv1;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;

public class HudRenderer {
    public static void register() {
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;

            TextRenderer tr = mc.textRenderer;
            StaffAlert.tick(mc);

            // Staff Alert di pojok kanan atas
            if (!StaffAlert.staffOnline.isEmpty()) {
                int right = mc.getWindow().getScaledWidth() - 10;
                int y = 10;
                int maxWidth = 0;
                for (String s : StaffAlert.staffOnline) {
                    maxWidth = Math.max(maxWidth, tr.getWidth(s));
                }
                int boxW = Math.min(maxWidth + 16, 180);
                int boxH = 14 + StaffAlert.staffOnline.size() * 10;

                int x = right - boxW;
                ctx.fill(x, y, right, y + boxH, 0xCC0B0F14);
                ctx.fill(x, y, right, y + 1, 0xFFFF3333);
                ctx.drawText(tr, "⚠ STAFF ONLINE (" + StaffAlert.staffOnline.size() + ")",
                        x + 4, y + 3, 0xFFFF3333, true);

                int lineY = y + 14;
                for (String s : StaffAlert.staffOnline) {
                    String cut = tr.getWidth(s) > boxW - 10
                            ? tr.trimToWidth(s, boxW - 10) + "..."
                            : s;
                    ctx.drawText(tr, cut, x + 4, lineY, 0xFFFFFFFF, true);
                    lineY += 10;
                }
            }
        });
    }
}
