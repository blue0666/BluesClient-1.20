package com.blue.bluesclient.modmixins.tooltipoverhaul;

import com.blue.bluesclient.feat.tooltip.TooltipScrollerHandler;
import dev.xylonity.tooltipoverhaul.client.layer.ITooltipLayer;
import dev.xylonity.tooltipoverhaul.client.render.TooltipRenderer;
import dev.xylonity.tooltipoverhaul.client.util.TooltipScrollState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = TooltipScrollState.class,
        remap = false
)
public abstract class TooltipScrollStateMixin {

    @Inject(
            method = "shouldCaptureScroll()Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void bluesclient$allowTooltipScroll(
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (TooltipScrollerHandler.shouldHandleScroll()) {
            cir.setReturnValue(false);
        }
    }
}
