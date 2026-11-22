package com.blue.bluesclient.mixins.forge;

import com.blue.bluesclient.feat.damagedisplay.OutgoingDamageDisplayHandler;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ForgeHooks.class, remap = false)
public abstract class ForgeHooksOutgoingDamageMixin {

    @Inject(
            method = "onLivingHurt",
            at = @At("HEAD"),
            remap = false
    )
    private static void bluesclient$beforeHurt(
            LivingEntity target,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Float> cir
    ) {
        OutgoingDamageDisplayHandler.onRaw(target, source, amount);
    }

    @Inject(
            method = "onLivingDamage",
            at = @At("RETURN"),
            remap = false
    )
    private static void bluesclient$afterDamage(
            LivingEntity target,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Float> cir
    ) {
        OutgoingDamageDisplayHandler.onFinal(
                target, source, cir.getReturnValueF()
        );
    }
}