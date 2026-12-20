package com.blue.bluesclient.modmixins.lycanitesmobs;

import com.blue.bluesclient.feat.entityglow.fix.LycanitesOutlineShader;
import com.lycanitesmobs.client.renderer.util.CustomRenderStates;
import com.lycanitesmobs.client.renderer.util.VBOBatcher;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VBOBatcher.class, remap = false)
public abstract class VBOBatcherMixin {
    @Inject(method = {"queue", "queueDeferred"}, at = @At("HEAD"))
    private void bluesclient$prepareOutline(RenderLayer layer, VBOBatcher.VBODrawCommand command, CallbackInfo ci) {
        if (layer != CustomRenderStates.OBJ_OUTLINE_RENDER_TYPE) return;

        // 即使资源包导致描边着色器不可用，也不要把描边当成受伤模型。
        command.setOverlayOffset(0.0F, false).setLightOffset(LightmapTextureManager.MAX_LIGHT_COORDINATE);
        ((LycanitesOutlineShader.Command) command).bluesclient$markOutline();
    }
}
