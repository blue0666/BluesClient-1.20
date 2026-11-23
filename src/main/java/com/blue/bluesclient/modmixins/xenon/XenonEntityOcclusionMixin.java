package com.blue.bluesclient.modmixins.xenon;

import me.jellysquid.mods.sodium.client.render.SodiumWorldRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SodiumWorldRenderer.class, remap = false)
public abstract class XenonEntityOcclusionMixin {
    @Inject(method = "isEntityVisible", at = @At("HEAD"), cancellable = true, remap = false)
    private void bluesclient$disableEntityOcclusionCulling(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
