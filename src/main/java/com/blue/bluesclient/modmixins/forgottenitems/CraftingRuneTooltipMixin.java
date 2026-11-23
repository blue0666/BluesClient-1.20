package com.blue.bluesclient.modmixins.forgottenitems;

import com.blue.bluesclient.config.BCConfig;
import com.mx.forgottenitems.client.ClientHooks;
import com.mx.forgottenitems.items.CraftingRuneItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = CraftingRuneItem.class, remap = false)
public abstract class CraftingRuneTooltipMixin {
    @Redirect(method = "appendTooltip",
            at = @At(value = "INVOKE",
                    target = "Lcom/mx/forgottenitems/client/ClientHooks;isLocalPlayerCreative()Z",
                    remap = false), remap = true)
    private boolean bluesclient$showRuneOutput() {
        return BCConfig.RuneFunction.getBooleanValue() || ClientHooks.isLocalPlayerCreative();
    }
}
