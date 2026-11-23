package com.blue.bluesclient.modmixins.firstaid;

import com.blue.bluesclient.feat.damagedisplay.IncomingDamageDisplayHandler;
import ichttt.mods.firstaid.common.SynchedEntityDataWrapper;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SynchedEntityDataWrapper.class, remap = false)
public abstract class SynchedEntityDataWrapperMixin {
    @Shadow @Final private PlayerEntity player;

    @Inject(method = "set", at = @At("HEAD"), remap = true, require = 1)
    private <T> void bluesclient$watchSetHealth(TrackedData<T> key, T value, CallbackInfo ci) {
        if (key == LivingEntityHealthAccessor.bluesclient$getHealthData() && value instanceof Float health && player != null) {
            IncomingDamageDisplayHandler.onSetHealth(player, health);
        }
    }
}
