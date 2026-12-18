package com.vye.clientv1;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VyeClientMod implements ClientModInitializer {
    public static boolean fullbright = true;
    public static KeyBinding chunkSusKey;
    public static KeyBinding freeCamKey;

    @Override
    public void onInitializeClient() {
        HudRenderer.register();
        EspRenderer.register();

        chunkSusKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.vyeclientv1.chunksus",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "category.vyeclientv1"
        ));

        freeCamKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.vyeclientv1.freecam",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_F6,
            "category.vyeclientv1"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (chunkSusKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ChunkSusScreen());
                }
            }
            while (freeCamKey.wasPressed()) {
                FreeCam.toggle(client);
            }
            FreeCam.tick(client);
        });

        System.out.println("[VyeClientV1] Loaded!");
    }
}
