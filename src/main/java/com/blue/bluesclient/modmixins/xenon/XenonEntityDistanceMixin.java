package com.blue.bluesclient.modmixins.xenon;

import net.minecraft.entity.Entity;
import org.embeddedt.embeddium.extras.ExtrasTools;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ExtrasTools.class, remap = false)
public abstract class XenonEntityDistanceMixin {
    @Inject(target = @Desc(value = "isEntityWithinDistance", ret = boolean.class,
            args = {Entity.class, double.class, double.class, double.class, int.class, int.class}),
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void bluesclient$disableEntityDistanceCulling(
            Entity entity, double x, double y, double z, int maxY, int maxX,
            CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
