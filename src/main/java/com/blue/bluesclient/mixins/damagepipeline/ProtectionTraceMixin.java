package com.blue.bluesclient.mixins.damagepipeline;

import com.blue.bluesclient.feat.damagepipeline.DamageNames;
import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import org.apache.commons.lang3.mutable.MutableInt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EnchantmentHelper.class)
public abstract class ProtectionTraceMixin {
    // getProtectionAmount 的合成方法对 javac 不可见。完整签名供 refmap 映射，逐项读取实际 EPF。
    @SuppressWarnings("target")
    @ModifyArg(method = "method_8212(Lorg/apache/commons/lang3/mutable/MutableInt;Lnet/minecraft/entity/damage/DamageSource;Lnet/minecraft/enchantment/Enchantment;I)V", index = 0,
            at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/mutable/MutableInt;add(I)V", remap = false))
    private static int bluesclient$protection(int points, @Local(argsOnly = true) MutableInt total,
            @Local(argsOnly = true) Enchantment enchantment, @Local(argsOnly = true) int level) {
        if (points != 0 && DamageTrace.active()) {
            int before = total.intValue();
            DamageTrace.report().protectionLine(DamageNames.display(enchantment.getName(level))
                    + "：EPF " + before + " -> " + (before + points));
        }
        return points;
    }
}
