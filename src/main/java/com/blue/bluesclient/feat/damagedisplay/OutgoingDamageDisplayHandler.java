package com.blue.bluesclient.feat.damagedisplay;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

public final class OutgoingDamageDisplayHandler {
    private static final Map<LivingEntity, Long> START_TICKS =
            new WeakHashMap<>();

    private OutgoingDamageDisplayHandler() {}

    public static void onRaw(
            LivingEntity target,
            DamageSource source,
            float amount
    ) {
        print(target, source, amount, "原始伤害");
    }

    public static void onFinal(
            LivingEntity target,
            DamageSource source,
            float amount
    ) {
        print(target, source, amount, "结算伤害");
    }

    private static void print(
            LivingEntity target,
            DamageSource source,
            float amount,
            String stage
    ) {
        if (!BCConfig.DamageDisplayAttack.getBooleanValue()) {
            START_TICKS.clear();
            return;
        }

        if (target.getWorld().isClient()) return;
        if (target instanceof PlayerEntity) return;

        if (!(source.getAttacker() instanceof ServerPlayerEntity attacker)) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getServer() == null || client.player == null) return;
        if (!client.player.getUuid().equals(attacker.getUuid())) return;

        long now = target.getWorld().getTime();
        long start = START_TICKS.computeIfAbsent(target, ignored -> now);
        long tick = now - start;

        Text text = Text.empty().formatted(Formatting.DARK_GRAY)
                .append(Text.literal("[" + stage + "]").formatted(Formatting.GREEN))
                .append(" tick").append(Text.literal(Long.toString(tick)).formatted(Formatting.GRAY))
                .append(" | 数值: ").append(Text.literal(String.format(Locale.ROOT, "%.2f", amount)).formatted(Formatting.GRAY))
                .append(" | 类型: " + source.getName() + " | 目标: " + Formatting.strip(target.getName().getString()));

        attacker.sendMessage(text, false);
    }
}
