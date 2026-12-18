package com.vye.clientv1;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

public class FreeCam {
    public static boolean enabled = false;
    public static double camX, camY, camZ;
    public static float camYaw, camPitch;

    public static void toggle(MinecraftClient mc) {
        if (mc.player == null) return;
        enabled = !enabled;
        if (enabled) {
            camX = mc.player.getX();
            camY = mc.player.getEyeY();
            camZ = mc.player.getZ();
            camYaw = mc.player.getYaw();
            camPitch = mc.player.getPitch();
        }
    }

    public static void tick(MinecraftClient mc) {
        if (!enabled || mc.player == null || mc.options == null) return;

        double speed = 0.5;
        double forward = 0, strafe = 0, up = 0;

        if (mc.options.forwardKey.isPressed()) forward += 1;
        if (mc.options.backKey.isPressed()) forward -= 1;
        if (mc.options.leftKey.isPressed()) strafe += 1;
        if (mc.options.rightKey.isPressed()) strafe -= 1;
        if (mc.options.jumpKey.isPressed()) up += 1;
        if (mc.options.sneakKey.isPressed()) up -= 1;

        double yaw = Math.toRadians(camYaw);
        camX += (-Math.sin(yaw) * forward + Math.cos(yaw) * strafe) * speed;
        camZ += (Math.cos(yaw) * forward + Math.sin(yaw) * strafe) * speed;
        camY += up * speed;
    }
}
