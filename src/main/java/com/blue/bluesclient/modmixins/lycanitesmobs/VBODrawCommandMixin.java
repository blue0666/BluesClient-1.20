package com.blue.bluesclient.modmixins.lycanitesmobs;

import com.blue.bluesclient.feat.entityglow.fix.LycanitesOutlineShader;
import com.lycanitesmobs.client.renderer.util.VBOBatcher;
import net.minecraft.client.gl.ShaderProgram;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = VBOBatcher.VBODrawCommand.class, remap = false)
public abstract class VBODrawCommandMixin implements LycanitesOutlineShader.Command {
    @Unique private boolean bluesclient$outline;

    @Override
    public void bluesclient$markOutline() {
        bluesclient$outline = true;
    }

    // Lycanites 在 draw 内会按顶点格式重新选着色器，因此只在最终提交时替换描边程序。
    @ModifyArg(method = "draw(Z)V", index = 2, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/client/gl/VertexBuffer;draw(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/gl/ShaderProgram;)V"))
    private ShaderProgram bluesclient$outlineShader(ShaderProgram original) {
        return bluesclient$outline ? LycanitesOutlineShader.getOrDefault(original) : original;
    }
}
