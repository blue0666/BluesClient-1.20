package com.blue.bluesclient.mixins.entityglow.fix;

import net.minecraft.client.gl.GlBlendState;
import net.minecraft.client.gl.PostEffectPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PostEffectPass.class)
public abstract class PostEffectPassMixin {
    @Unique private static final GlBlendState bluesclient$noBlend = new GlBlendState();

    @Shadow public abstract String getName();

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gl/JsonEffectShaderProgram;enable()V",
            shift = At.Shift.AFTER))
    private void bluesclient$preserveOutlineColor(float time, CallbackInfo ci) {
        String name = getName();
        if ("entity_outline".equals(name) || "minecraft:entity_outline".equals(name)) {
            // 后续模糊也会采样透明像素的 RGB。用原版状态对象关闭混合，保持其缓存同步。
            bluesclient$noBlend.enable();
        }
    }
}
