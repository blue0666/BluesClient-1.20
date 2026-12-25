package com.blue.bluesclient.mixins.forge;

import com.blue.bluesclient.feat.damagepipeline.DamageEventTrace;
import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ForgeHooks.class, remap = false)
public abstract class ForgeHooksTraceMixin {
    @WrapOperation(method = {"onPlayerAttackTarget", "getCriticalHit", "onLivingAttack", "onShieldBlock",
            "onLivingHurt", "onLivingDamage"}, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Z",
            remap = false))
    private static boolean bluesclient$traceEvent(IEventBus bus, Event event, Operation<Boolean> original) {
        if (!DamageTrace.active() || !DamageEventTrace.tracks(event)) return original.call(bus, event);
        return DamageEventTrace.post(bus, event);
    }

    @Inject(method = "getCriticalHit", at = @At("RETURN"), remap = false)
    private static void bluesclient$criticalResult(PlayerEntity player, Entity target, boolean critical,
                                                   float multiplier, CallbackInfoReturnable<CriticalHitEvent> cir) {
        if (!DamageTrace.targets(target)) return;
        CriticalHitEvent result = cir.getReturnValue();
        DamageTrace.report().multiplier(result == null ? 1 : result.getDamageModifier());
    }
}
