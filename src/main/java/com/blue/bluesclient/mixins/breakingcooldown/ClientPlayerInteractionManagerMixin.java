package com.blue.bluesclient.mixins.breakingcooldown;

import com.blue.bluesclient.config.BCConfig;
import com.blue.bluesclient.feat.breakingcooldown.BreakingCooldownMode;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.world.GameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @Shadow private GameMode gameMode;
    @Shadow private int blockBreakingCooldown;

    @Inject(method = "updateBlockBreakingProgress", at = @At("HEAD"))
    private void bluesclient$disableBreakingCooldown(CallbackInfoReturnable<Boolean> cir) {
        if (gameMode == GameMode.SURVIVAL
                && BCConfig.BreakingCooldown.getOptionListValue() == BreakingCooldownMode.DISABLE) {
            blockBreakingCooldown = 0;
        }
    }

    @Inject(method = "breakBlock", at = @At("RETURN"))
    private void bluesclient$forceBreakingCooldown(CallbackInfoReturnable<Boolean> cir) {
        if (gameMode == GameMode.SURVIVAL && cir.getReturnValueZ()
                && BCConfig.BreakingCooldown.getOptionListValue() == BreakingCooldownMode.FORCE) {
            blockBreakingCooldown = 5;
        }
    }
}
