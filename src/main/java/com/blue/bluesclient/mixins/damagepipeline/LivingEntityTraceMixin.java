package com.blue.bluesclient.mixins.damagepipeline;

import com.blue.bluesclient.feat.damagepipeline.DamageReport;
import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityTraceMixin {
    @WrapMethod(method = "damage")
    private boolean bluesclient$traceHit(DamageSource source, float amount, Operation<Boolean> original) {
        LivingEntity target = (LivingEntity) (Object) this;
        try (DamageTrace ignored = DamageTrace.hit(target, source, amount)) {
            boolean accepted = original.call(source, amount);
            if (DamageTrace.targets(target)) DamageTrace.report().finishAttack(accepted);
            return accepted;
        }
    }

    @ModifyExpressionValue(method = "damage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;isInvulnerableTo(Lnet/minecraft/entity/damage/DamageSource;)Z"))
    private boolean bluesclient$traceImmunity(boolean immune) {
        if (immune && DamageTrace.targets((LivingEntity) (Object) this)) {
            DamageTrace.report().rejected("伤害免疫");
        }
        return immune;
    }

    @ModifyExpressionValue(method = "damage", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/entity/LivingEntity;hasStatusEffect(Lnet/minecraft/entity/effect/StatusEffect;)Z"))
    private boolean bluesclient$traceFireResistance(boolean immune) {
        if (immune && DamageTrace.targets((LivingEntity) (Object) this)) {
            DamageTrace.report().rejected("抗火");
        }
        return immune;
    }

    // Forge 第一次读取格挡量用于统计，第二次才从当前伤害中扣除。
    @ModifyExpressionValue(method = "damage", at = @At(value = "INVOKE", ordinal = 1, remap = false,
            target = "Lnet/minecraftforge/event/entity/living/ShieldBlockEvent;getBlockedDamage()F"))
    private float bluesclient$traceShield(float blocked, DamageSource source, float amount) {
        if (DamageTrace.targets((LivingEntity) (Object) this) && DamageTrace.showReduction(amount, amount - blocked)) {
            DamageTrace.line("盾牌格挡：" + DamageTrace.number(amount) + " -> " + DamageTrace.number(amount - blocked));
        }
        return blocked;
    }

    // 只有真正进入无敌帧比较的攻击才读取此字段，此时 LivingAttackEvent 已处理完毕。
    @ModifyExpressionValue(method = "damage", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, ordinal = 0,
            target = "Lnet/minecraft/entity/LivingEntity;lastDamageTaken:F"))
    private float bluesclient$traceCooldown(float previous, DamageSource source, float amount) {
        LivingEntity target = (LivingEntity) (Object) this;
        if (DamageTrace.targets(target)) DamageTrace.report().iframe(amount, target.timeUntilRegen, previous);
        return previous;
    }

    // 同时覆盖完整伤害和无敌帧内只传入差额的两条分支。
    @WrapOperation(method = "damage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"))
    private void bluesclient$traceAppliedDamage(LivingEntity target, DamageSource source, float amount,
                                                 Operation<Void> original, @Local(argsOnly = true) float before) {
        if (!DamageTrace.targets(target)) {
            original.call(target, source, amount);
            return;
        }
        DamageReport report = DamageTrace.report();
        report.accepted(before, amount);
        try {
            original.call(target, source, amount);
        } finally {
            report.finishDamage();
        }
    }

    @ModifyExpressionValue(method = "applyDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;applyArmorToDamage(Lnet/minecraft/entity/damage/DamageSource;F)F"))
    private float bluesclient$traceArmor(float result, DamageSource source, float before) {
        if (DamageTrace.targets((LivingEntity) (Object) this) && DamageTrace.showReduction(before, result)) {
            DamageTrace.line("护甲减伤：" + DamageTrace.number(before) + " -> " + DamageTrace.number(result));
        }
        return result;
    }

    @ModifyExpressionValue(method = "modifyAppliedDamage", at = @At(value = "INVOKE",
            target = "Ljava/lang/Math;max(FF)F", remap = false))
    private float bluesclient$traceResistance(float result, DamageSource source, float before) {
        LivingEntity target = (LivingEntity) (Object) this;
        if (DamageTrace.targets(target) && DamageTrace.showReduction(before, result)) {
            StatusEffectInstance effect = target.getStatusEffect(StatusEffects.RESISTANCE);
            String level = effect == null ? "" : " " + DamageTrace.level(effect.getAmplifier() + 1);
            DamageTrace.line("抗性提升" + level + "：" + DamageTrace.number(before) + " -> " + DamageTrace.number(result));
        }
        return result;
    }

    @WrapOperation(method = "modifyAppliedDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/DamageUtil;getInflictedDamage(FF)F"))
    private float bluesclient$traceProtection(float damage, float points, Operation<Float> original) {
        float result = original.call(damage, points);
        if (DamageTrace.targets((LivingEntity) (Object) this)) {
            DamageTrace.report().protectionResult(damage, result, points);
        }
        return result;
    }

    @ModifyExpressionValue(method = "applyDamage", at = @At(value = "INVOKE",
            target = "Ljava/lang/Math;max(FF)F", remap = false))
    private float bluesclient$traceAbsorption(float result, DamageSource source, float before) {
        if (DamageTrace.targets((LivingEntity) (Object) this)) {
            DamageTrace.report().damageResult(result);
            if (DamageTrace.showReduction(before, result)) {
                DamageTrace.line("伤害吸收：" + DamageTrace.number(before) + " -> " + DamageTrace.number(result));
            }
        }
        return result;
    }
}
