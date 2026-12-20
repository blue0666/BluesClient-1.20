package com.blue.bluesclient.modmixins.burnt;

import com.blue.bluesclient.feat.burnt.BurntProtectionHandler;
import net.pixelbank.burnt.procedures.ArrowBurnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ArrowBurnProcedure.class, remap = false)
public abstract class ArrowBurnMixin {
    // 火星和已经排队的火矢任务可以绕过 BURNT_ON 直接点燃目标方块。
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void bluesclient$skipIgnition(CallbackInfo ci) {
        if (BurntProtectionHandler.isDisabled()) ci.cancel();
    }
}
