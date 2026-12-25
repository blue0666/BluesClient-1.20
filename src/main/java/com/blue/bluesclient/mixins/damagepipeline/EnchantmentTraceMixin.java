package com.blue.bluesclient.mixins.damagepipeline;

import com.blue.bluesclient.feat.damagepipeline.DamageNames;
import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentTraceMixin {
    // Forge 扩展了附魔伤害接口，此 lambda 在开发包和发布包中同名。
    @ModifyArg(method = "lambda$getDamageBonus$3", remap = false, index = 0,
            at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/mutable/MutableFloat;add(F)V", remap = false))
    private static float bluesclient$bonus(float value, @Local(argsOnly = true) MutableFloat total,
            @Local(argsOnly = true) Enchantment enchantment, @Local(argsOnly = true) int level) {
        if (value != 0 && DamageTrace.active()) {
            float before = total.floatValue();
            DamageTrace.report().bonusLine(DamageNames.display(enchantment.getName(level)) + "："
                    + DamageTrace.number(before) + " -> " + DamageTrace.number(before + value));
        }
        return value;
    }
}
