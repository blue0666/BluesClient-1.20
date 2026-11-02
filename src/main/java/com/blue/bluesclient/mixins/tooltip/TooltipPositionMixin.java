package com.blue.bluesclient.mixins.tooltip;

import com.blue.bluesclient.feat.tooltip.TooltipScrollerHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipPositioner;
import org.joml.Vector2i;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DrawContext.class)
public abstract class TooltipPositionMixin {
    @Redirect(
            method = "drawTooltip(Lnet/minecraft/client/font/TextRenderer;"
                    + "Ljava/util/List;IILnet/minecraft/client/gui/tooltip/TooltipPositioner;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/tooltip/TooltipPositioner;"
                            + "getPosition(IIIIII)Lorg/joml/Vector2ic;"
            )
    )
    private Vector2ic bluesclient$moveAfterBoundaryCheck(
            TooltipPositioner positioner,
            int screenWidth,
            int screenHeight,
            int mouseX,
            int mouseY,
            int tooltipWidth,
            int tooltipHeight
    ) {
        Vector2ic position = positioner.getPosition(
                screenWidth, screenHeight,
                mouseX, mouseY,
                tooltipWidth, tooltipHeight
        );

        return new Vector2i(
                position.x(),
                position.y() + TooltipScrollerHandler.getOffsetY()
        );
    }
}
