package com.blue.bluesclient.mixins.entityglow;

import com.blue.bluesclient.feat.blockesp.ContainerGlowRenderer;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererModelOutlineMixin {
    @ModifyVariable(
            method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/OutlineVertexConsumerProvider;draw()V",
                    shift = At.Shift.AFTER),
            index = 23
    )
    private boolean bluesclient$processBlockOutlines(boolean vanillaOutlines) {
        return vanillaOutlines || ContainerGlowRenderer.hasModelOutlines();
    }
}
