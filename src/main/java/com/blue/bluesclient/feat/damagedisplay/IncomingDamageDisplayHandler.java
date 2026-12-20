package com.blue.bluesclient.feat.damagedisplay;

import com.blue.bluesclient.config.BCConfig;
import ichttt.mods.firstaid.api.CapabilityExtendedHealthSystem;
import ichttt.mods.firstaid.api.damagesystem.AbstractDamageablePart;
import ichttt.mods.firstaid.api.damagesystem.AbstractPlayerDamageModel;
import ichttt.mods.firstaid.api.enums.EnumPlayerPart;
import ichttt.mods.firstaid.api.event.FirstAidLivingDamageEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Formatting;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class IncomingDamageDisplayHandler {
    private static float lastRawAmount;
    private static float lastPartHealth;
    private static String lastType = "unknown";
    private static String lastFrom = "-";
    private static boolean shownActual;
    private static UUID lastHurtPlayer;
    private static long lastHurtTick = -1;

    private IncomingDamageDisplayHandler() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof PlayerEntity player) || !shouldShow(player)) return;
        float amount = event.getAmount();
        if (amount <= 0) return;

        DamageSource source = event.getSource();
        lastRawAmount = amount;
        lastHurtPlayer = player.getUuid();
        lastHurtTick = player.getWorld().getTime();
        lastPartHealth = sumPartHealth(player);
        lastType = source.getName();
        lastFrom = describeSource(source);
        shownActual = false;

        send(player, "原始伤害", damageDetails(amount, lastType).append(" | 来源:" + lastFrom));

        // FirstAid's instant-kill branch may skip its part-damage event.
        if (amount == Float.MAX_VALUE || Float.isNaN(amount) || amount == Float.POSITIVE_INFINITY) {
            send(player, "实际伤害", damageDetails(lastPartHealth, lastType)
                    .append(" | 未分摊:- | 各部位:ALL | 来源:" + lastFrom));
            shownActual = true;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFirstAidLivingDamage(FirstAidLivingDamageEvent event) {
        PlayerEntity player = event.getEntity();
        if (!shouldShow(player)) return;

        AbstractPlayerDamageModel before = event.getBeforeDamage();
        AbstractPlayerDamageModel after = event.getAfterDamage();
        float taken = 0;
        List<Text> parts = new ArrayList<>();
        for (EnumPlayerPart part : EnumPlayerPart.VALUES) {
            AbstractDamageablePart oldPart = before.getFromEnum(part);
            AbstractDamageablePart newPart = after.getFromEnum(part);
            if (oldPart == null || newPart == null) continue;
            float delta = oldPart.currentHealth - newPart.currentHealth;
            if (delta > 0.001F) {
                taken += delta;
                parts.add(Text.literal(part.name() + ":")
                        .append(Text.literal(String.format(Locale.ROOT, "%.1f", delta)).formatted(Formatting.GRAY)));
            }
        }

        DamageSource source = event.getSource();
        send(player, "结算伤害", damageDetails(taken, source.getName())
                .append(" | 未分摊:").append(number(event.getUndistributedDamage()))
                .append(" | 各部位:").append(parts.isEmpty() ? Text.literal("-") : Texts.join(parts, Text.literal(", ")))
                .append(" | 来源:" + describeSource(source)));
        shownActual = true;
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof PlayerEntity player) || !shouldShow(player)) return;
        if (shownActual || !player.getUuid().equals(lastHurtPlayer)
                || player.getWorld().getTime() != lastHurtTick) return;
        float actual = Math.max(0, Math.min(lastRawAmount, lastPartHealth));
        DamageSource source = event.getSource();
        String from = describeSource(source);
        send(player, "结算伤害", damageDetails(actual, source == null ? lastType : source.getName())
                .append(" | 未分摊:- | 各部位:- | 来源:" + ("-".equals(from) ? lastFrom : from)));
        shownActual = true;
    }

    public static void onSetHealth(PlayerEntity player, float target) {
        if (!shouldShow(player)) return;
        float original = player.getHealth();
        float delta = target - original;
        if (Math.abs(delta) < 0.001F) return;
        shownActual = false;
        lastHurtPlayer = null;
        send(player, "setHealth", Text.literal(" 目标:").append(number(target))
                .append(" | 原血:").append(number(original))
                .append(" | 数值:").append(incomingNumber(delta, "%+.2f")));
    }

    private static boolean shouldShow(PlayerEntity player) {
        if (!BCConfig.DamageDisplayHurt.getBooleanValue() || player.getWorld().isClient()) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        return client.getServer() != null && client.player != null
                && client.player.getUuid().equals(player.getUuid());
    }

    private static float sumPartHealth(PlayerEntity player) {
        AbstractPlayerDamageModel model = player.getCapability(CapabilityExtendedHealthSystem.INSTANCE)
                .orElse(null);
        if (model == null) return player.getHealth();
        float sum = 0;
        for (EnumPlayerPart part : EnumPlayerPart.VALUES) {
            AbstractDamageablePart damageable = model.getFromEnum(part);
            if (damageable != null) sum += damageable.currentHealth;
        }
        return sum;
    }

    private static String describeSource(DamageSource source) {
        if (source == null) return "-";
        Entity attacker = source.getAttacker();
        if (attacker != null) return Formatting.strip(attacker.getName().getString());
        Entity direct = source.getSource();
        return direct == null ? source.getName() : Formatting.strip(direct.getName().getString());
    }

    private static MutableText damageDetails(float amount, String type) {
        return Text.literal(" 数值:").append(incomingNumber(amount, "%.2f")).append(" | 类型:" + type);
    }

    private static Text incomingNumber(float value, String format) {
        return Text.literal(String.format(Locale.ROOT, format, value))
                .formatted(value > 299F ? Formatting.RED : Formatting.GRAY);
    }

    private static Text number(float value) {
        return Text.literal(String.format(Locale.ROOT, "%.2f", value)).formatted(Formatting.GRAY);
    }

    private static void send(PlayerEntity player, String tag, Text details) {
        player.sendMessage(Text.empty().formatted(Formatting.DARK_GRAY)
                .append(Text.literal("[" + tag + "]").formatted(Formatting.RED))
                .append(details), false);
    }
}
