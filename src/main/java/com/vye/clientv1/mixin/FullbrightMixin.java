package com.vye.clientv1.mixin;

import com.vye.clientv1.VyeClientMod;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LightmapTextureManager.class)
public class FullbrightMixin {
    @ModifyVariable(method = "update", at = @At("HEAD"), ordinal = 0)
    private float forceBright(float gamma) {
        if (VyeClientMod.fullbright) {
            return 10.0f;
        }
        return gamma;
    }
}
