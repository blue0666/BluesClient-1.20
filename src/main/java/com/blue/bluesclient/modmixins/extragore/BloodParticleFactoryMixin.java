package com.blue.bluesclient.modmixins.extragore;

import com.blue.bluesclient.config.BCConfig;
import com.eruannie_9.extragore.particle.ModFactories;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModFactories.Provider.class, remap = false)
public abstract class BloodParticleFactoryMixin {
    // Extra Gore 的两种血液粒子共用这个工厂。
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void bluesclient$skipBloodParticle(CallbackInfoReturnable<Particle> cir) {
        if (BCConfig.NoGore.getBooleanValue()) {
            cir.setReturnValue(null);
        }
    }
}
