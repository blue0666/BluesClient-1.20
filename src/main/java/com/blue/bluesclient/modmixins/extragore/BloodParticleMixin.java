package com.blue.bluesclient.modmixins.extragore;

import com.blue.bluesclient.config.BCConfig;
import com.eruannie_9.extragore.particle.BloodParticle;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BloodParticle.class, remap = false)
public abstract class BloodParticleMixin {
    // 暂停时也立即隐藏已有血迹，恢复更新后由原版粒子管理器清理。
    @Inject(method = {"tick", "buildGeometry"}, at = @At("HEAD"), cancellable = true, remap = true, require = 2)
    private void bluesclient$removeExistingBlood(CallbackInfo ci) {
        if (BCConfig.NoGore.getBooleanValue()) {
            ((Particle) (Object) this).markDead();
            ci.cancel();
        }
    }
}
