package com.blue.bluesclient.modmixins.pml;

import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.blue.bluesclient.feat.damagepipeline.PMLDamageReport.Kind;
import com.kettle.pml.core.DamageControl;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DamageControl.class, remap = false)
public abstract class DamageControlMixin {
    // Record the effective factor after PML's clamp.
    @ModifyExpressionValue(method = "SetWeaponDamage", at = @At(value = "INVOKE",
            target = "Ljava/lang/Math;max(FF)F"), require = 0)
    private float bluesclient$weapon(float factor) {
        if (DamageTrace.active()) DamageTrace.pml().add(this, Kind.WEAPON, factor);
        return factor;
    }

    @Inject(method = "addBaseFlatBonus", at = @At("RETURN"), require = 0)
    private void bluesclient$baseFlat(float value, CallbackInfo ci) {
        if (DamageTrace.active()) DamageTrace.pml().add(this, Kind.BASE_FLAT, value);
    }

    @Inject(method = "addBasePercentBonus", at = @At("RETURN"), require = 0)
    private void bluesclient$basePercent(float value, CallbackInfo ci) {
        if (DamageTrace.active()) DamageTrace.pml().add(this, Kind.BASE_PERCENT, value);
    }

    @Inject(method = "addFlatBonus", at = @At("RETURN"), require = 0)
    private void bluesclient$flat(float value, CallbackInfo ci) {
        if (DamageTrace.active()) DamageTrace.pml().add(this, Kind.FLAT, value);
    }

    @Inject(method = "addPercentBonus", at = @At("RETURN"), require = 0)
    private void bluesclient$percent(float value, CallbackInfo ci) {
        if (DamageTrace.active()) DamageTrace.pml().add(this, Kind.PERCENT, value);
    }

    @Inject(method = "addSpecialReduction", at = @At("RETURN"), require = 0)
    private void bluesclient$reduction(float value, CallbackInfo ci) {
        if (DamageTrace.active()) DamageTrace.pml().add(this, Kind.REDUCTION, value);
    }

    @Inject(method = "setSpecialReduction", at = @At("RETURN"), require = 0)
    private void bluesclient$replaceReduction(float value, CallbackInfo ci) {
        if (DamageTrace.active()) DamageTrace.pml().replaceReduction(this, value);
    }

    @Inject(method = "resetBonuses", at = @At("RETURN"), require = 0)
    private void bluesclient$reset(CallbackInfo ci) {
        if (DamageTrace.active()) DamageTrace.pml().reset(this);
    }
}
