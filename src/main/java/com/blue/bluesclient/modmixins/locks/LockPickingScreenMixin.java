package com.blue.bluesclient.modmixins.locks;

import com.blue.bluesclient.feat.autounlock.AutoUnlock;
import com.max.lock.common.menu.LockPickingMenu;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
        value = com.max.lock.client.gui.LockPickingScreen.class,
        remap = false
)
public abstract class LockPickingScreenMixin {

    @Inject(
            method = "<init>",
            at = @At("RETURN"),
            remap = false
    )
    private void bluesclient$autoUnlock(
            LockPickingMenu menu,
            PlayerInventory inventory,
            Text title,
            CallbackInfo ci
    ) {
        AutoUnlock.onOpened(menu);
    }
}
