package com.blue.bluesclient.modmixins.xenon;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.embeddedt.embeddium.extras.ExtrasTools;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ExtrasTools.class, remap = false)
public abstract class XenonBlockEntityDistanceMixin {
    @Inject(target = @Desc(value = "isEntityWithinDistance", ret = boolean.class,
            args = {BlockPos.class, Vec3d.class, int.class, int.class}),
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void bluesclient$disableBlockEntityDistanceCulling(
            BlockPos pos, Vec3d camera, int maxY, int maxX,
            CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
