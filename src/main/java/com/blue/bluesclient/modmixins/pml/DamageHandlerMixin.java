package com.blue.bluesclient.modmixins.pml;

import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.kettle.pml.core.DamageControl;
import com.kettle.pml.events.DamageHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = DamageHandler.class, remap = false)
public abstract class DamageHandlerMixin {
    @WrapOperation(method = "onLivingHurt", at = @At(value = "INVOKE",
            target = "Lcom/kettle/pml/core/DamageControl;calculateFinalDamage(F)F"), require = 0)
    private static float bluesclient$settle(DamageControl control, float amount, Operation<Float> original,
                                             LivingHurtEvent event) {
        float result = original.call(control, amount);
        if (DamageTrace.active() && DamageTrace.targets(event.getEntity())) {
            DamageTrace.pml().finish(control, amount, result, control.getBaseFlatBonus(),
                    control.getBasePercentBonus(), control.getFlatBonus(), control.getPercentBonus(),
                    control.getSpecialReduction());
        }
        return result;
    }
}
