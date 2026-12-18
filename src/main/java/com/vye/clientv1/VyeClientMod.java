package com.vye.clientv1;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class VyeClientMod implements ClientModInitializer {
    public static boolean fullbright = true;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Tick logic nanti ditambah di sini
        });
        System.out.println("[VyeClientV1] Loaded!");
    }
}
