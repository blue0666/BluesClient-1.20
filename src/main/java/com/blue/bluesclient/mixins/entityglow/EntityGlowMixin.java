package com.blue.bluesclient.mixins.entityglow;

import com.blue.bluesclient.feat.entityglow.EntityGlowController;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityGlowMixin {
    @Inject(method = "isGlowing", at = @At("RETURN"), cancellable = true)
    private void bluesclient$highlightConfiguredEntity(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity.getWorld().isClient() && EntityGlowController.shouldGlow(entity)) {
            cir.setReturnValue(true);
        }
    }
}
