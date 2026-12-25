package com.blue.bluesclient.mixins.damagepipeline;

import com.blue.bluesclient.feat.damagepipeline.AttackPanel;
import com.blue.bluesclient.feat.damagepipeline.DamageReport;
import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityTraceMixin {
    @WrapMethod(method = "attack")
    private void bluesclient$attack(Entity target, Operation<Void> original) {
        try (DamageTrace ignored = DamageTrace.begin((PlayerEntity) (Object) this, target)) {
            original.call(target);
        }
    }

    // 原版对生物和其他目标分别调用一次 getAttackDamage，两个分支共用同一份面板。
    @WrapOperation(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;getAttackDamage(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityGroup;)F"))
    private float bluesclient$beforeCooldown(ItemStack stack, EntityGroup group, Operation<Float> original,
            @Local(ordinal = 0) float base,
            @Share("base") LocalFloatRef rawBase, @Share("bonus") LocalFloatRef rawBonus) {
        if (!DamageTrace.active()) return original.call(stack, group);
        AttackPanel.record((PlayerEntity) (Object) this, base);
        float bonus = original.call(stack, group);
        rawBase.set(base);
        rawBonus.set(bonus);
        return bonus;
    }

    // 此时两项伤害已经按冷却分别缩放，暴击事件还未派发。
    @Inject(method = "attack", at = @At(value = "FIELD",
            target = "Lnet/minecraft/entity/attribute/EntityAttributes;GENERIC_ATTACK_KNOCKBACK:Lnet/minecraft/entity/attribute/EntityAttribute;"))
    private void bluesclient$afterCooldown(Entity target, CallbackInfo ci,
            @Local(ordinal = 0) float base, @Local(ordinal = 1) float bonus, @Local(ordinal = 2) float progress,
            @Share("base") LocalFloatRef rawBase, @Share("bonus") LocalFloatRef rawBonus) {
        if (!DamageTrace.targets(target)) return;
        DamageReport report = DamageTrace.report();
        report.cooldown(progress, rawBase.get(), rawBonus.get(), base, bonus);
        report.attackTotal(base, bonus);
    }

    @Inject(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;getFireAspect(Lnet/minecraft/entity/LivingEntity;)I"))
    private void bluesclient$afterCritical(Entity target, CallbackInfo ci, @Local(ordinal = 0) float combined) {
        if (DamageTrace.targets(target)) DamageTrace.report().criticalResult(combined);
    }

    @WrapOperation(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
    private boolean bluesclient$primary(Entity target, DamageSource source, float amount, Operation<Boolean> original) {
        DamageTrace.outgoing(source, amount, false);
        boolean accepted = original.call(target, source, amount);
        DamageTrace.finishPrimary(accepted);
        return accepted;
    }

    @WrapOperation(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
    private boolean bluesclient$sweep(LivingEntity target, DamageSource source, float amount, Operation<Boolean> original) {
        DamageTrace.outgoing(source, amount, true);
        return original.call(target, source, amount);
    }
}
