package com.blue.bluesclient.mixins.debug;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientReducedDebugMixin {
    @Inject(method = "hasReducedDebugInfo", at = @At("HEAD"), cancellable = true)
    private void bluesclient$disableReducedDebugInfo(CallbackInfoReturnable<Boolean> cir) {
        if (BCConfig.DisableReducedDebugInfo.getBooleanValue()) {
            cir.setReturnValue(false);
        }
    }
}
