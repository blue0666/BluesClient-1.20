package com.blue.bluesclient.modmixins.locks;

import com.blue.bluesclient.feat.autounlock.AutoUnlock;
import com.max.lock.common.menu.LockPickingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
        value = LockPickingMenu.class,
        remap = false
)
public abstract class LockPickingMenuMixin {

    @Inject(
            method = "handlePin(ZI)V",
            at = @At("RETURN"),
            remap = false
    )
    private void bluesclient$closeAfterUnlock(
            boolean success,
            int resetCount,
            CallbackInfo ci
    ) {
        AutoUnlock.onResult((LockPickingMenu) (Object) this);
    }
}
