package com.blue.bluesclient.modmixins.burnt;

import com.blue.bluesclient.feat.burnt.BurntProtectionHandler;
import net.pixelbank.burnt.procedures.SmolderingCobwebOnTickUpdateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = SmolderingCobwebOnTickUpdateProcedure.class, remap = false)
public abstract class SmolderingCobwebMixin {
    // 六个方向分别判定 random() <= 0.1，保留原网自身 5% 的燃尽判定。
    @ModifyConstant(method = "execute", constant = @Constant(doubleValue = 0.1D))
    private static double bluesclient$disableCobwebSpread(double chance) {
        return BurntProtectionHandler.isDisabled() ? -1.0D : chance;
    }
}
