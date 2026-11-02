package com.blue.bluesclient.modmixins.tooltipoverhaul;

import com.blue.bluesclient.feat.tooltip.TooltipScrollerHandler;
import dev.xylonity.tooltipoverhaul.client.render.TooltipContext;
import dev.xylonity.tooltipoverhaul.client.render.TooltipRenderer;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = TooltipRenderer.class,
        remap = false
)
public abstract class TooltipRendererMixin {

    @Shadow(remap = false)
    @Final
    private TooltipContext context;

    @Unique
    private Vec2f bluesclient$originalPosition;

    @Inject(
            method = "render()Z",
            at = @At("HEAD"),
            remap = false
    )
    private void bluesclient$applyScroll(
            CallbackInfoReturnable<Boolean> cir
    ) {
        bluesclient$originalPosition = null;

        if (context == null || !context.isMainTooltip()) return;
        if (context.getStack().isEmpty()) return;

        int offset = TooltipScrollerHandler.getOffsetY();
        if (offset == 0) return;

        Vec2f position = context.getTooltipPosition();
        if (position == null) return;

        bluesclient$originalPosition = position;
        context.setTooltipPosition(
                new Vec2f(position.x, position.y + offset)
        );
    }

    @Inject(
            method = "render()Z",
            at = @At("RETURN"),
            remap = false
    )
    private void bluesclient$restorePosition(
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (bluesclient$originalPosition != null) {
            context.setTooltipPosition(bluesclient$originalPosition);
            bluesclient$originalPosition = null;
        }
    }
}
