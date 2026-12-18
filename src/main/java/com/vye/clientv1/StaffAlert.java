package com.vye.clientv1;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

import java.util.ArrayList;
import java.util.List;

public class StaffAlert {
    private static final String[] KEYWORDS = {
        "ADMIN", "OWNER", "OP", "MOD", "HELPER", "STAFF", "DEV"
    };

    public static final List<String> staffOnline = new ArrayList<>();

    public static void tick(MinecraftClient mc) {
        staffOnline.clear();
        if (mc.getNetworkHandler() == null || mc.player == null) return;

        for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
            String text = entry.getDisplayName() != null
                    ? entry.getDisplayName().getString()
                    : entry.getProfile().getName();

            String upper = text.toUpperCase();
            for (String kw : KEYWORDS) {
                if (upper.contains(kw)) {
                    staffOnline.add(text);
                    break;
                }
            }
        }
    }
}
