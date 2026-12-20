package com.blue.bluesclient.modmixins.burnt;

import com.blue.bluesclient.feat.burnt.BurntProtectionHandler;
import net.pixelbank.burnt.configuration.BurntBasicConfigConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BurntBasicConfigConfiguration.ConfigValue.class, remap = false)
public abstract class BurntConfigValueMixin {
    @Inject(method = "get()Ljava/lang/Object;", at = @At("HEAD"), cancellable = true)
    private void bluesclient$disableWildfire(CallbackInfoReturnable<Object> cir) {
        // 飞烬可能先于总开关生成，小火球只检查 VANILLA_BURN。
        Object option = this;
        if ((option == BurntBasicConfigConfiguration.BURNT_ON
                || option == BurntBasicConfigConfiguration.EMBER_SPREAD
                || option == BurntBasicConfigConfiguration.VANILLA_BURN)
                && BurntProtectionHandler.isDisabled()) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
