package com.blue.bluesclient.feat.damagepipeline;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.blue.bluesclient.feat.damagepipeline.DamageTrace.number;

public final class AttackPanel {
    private AttackPanel() {}

    public static void record(PlayerEntity player, float attackDamage) {
        DamageReport report = DamageTrace.report();
        report.panel(attackDamage);
        EntityAttributeInstance attribute = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (attribute == null) return;

        Map<UUID, String> sources = sources(player);
        String attributeId = Registries.ATTRIBUTE.getId(attribute.getAttribute()).toString();
        double running = attribute.getBaseValue();
        report.panelLine("伤害基值：" + number(running));
        // MULTIPLY_BASE 使用加算后的同一个基数，MULTIPLY_TOTAL 才会逐项连乘。
        for (EntityAttributeModifier.Operation operation : EntityAttributeModifier.Operation.values()) {
            double base = running;
            for (EntityAttributeModifier modifier : attribute.getModifiers(operation)) {
                double before = running;
                double value = modifier.getValue();
                running = switch (operation) {
                    case ADDITION -> running + value;
                    case MULTIPLY_BASE -> running + base * value;
                    case MULTIPLY_TOTAL -> running * (1.0D + value);
                };
                if (before == running) continue;
                String name = sources.get(modifier.getId());
                if (name == null) name = DamageNames.modifier(modifier.getName(), attributeId);
                report.panelLine(name + "：" + number(before) + " -> " + number(running));
            }
        }
        // 属性上限和其他模组可能改变读取结果，合计以 attack 实际拿到的值为准。
        if (DamageTrace.showReduction((float) running, attackDamage)) {
            report.panelLine("实际攻击属性：" + number(running) + " -> " + number(attackDamage));
        }
    }

    private static Map<UUID, String> sources(PlayerEntity player) {
        Map<UUID, String> names = new HashMap<>();
        for (StatusEffectInstance effect : player.getStatusEffects()) {
            EntityAttributeModifier modifier = effect.getEffectType().getAttributeModifiers()
                    .get(EntityAttributes.GENERIC_ATTACK_DAMAGE);
            if (modifier != null) {
                names.put(modifier.getId(), DamageNames.display(effect.getEffectType().getName())
                        + " " + DamageTrace.level(effect.getAmplifier() + 1));
            }
        }
        // 这里只匹配来源。直接读取物品声明的修饰器，避免为调试再次派发 ItemAttributeModifierEvent。
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            for (EntityAttributeModifier modifier : stack.getItem().getAttributeModifiers(slot, stack)
                    .get(EntityAttributes.GENERIC_ATTACK_DAMAGE)) {
                names.putIfAbsent(modifier.getId(), DamageNames.display(stack.getName()));
            }
        }
        return names;
    }
}
