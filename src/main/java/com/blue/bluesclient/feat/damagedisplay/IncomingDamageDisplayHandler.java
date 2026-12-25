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
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class IncomingDamageDisplayHandler {
    private static final float DANGER_THRESHOLD = 15.0F;
    private record RawHit(UUID player, long tick, float amount) {}
    // First Aid 分配时沿用同一个 DamageSource，避免同一 tick 的不同攻击串值。
    private static final Map<DamageSource, RawHit> PENDING_HITS = new WeakHashMap<>();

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
        if (!(event.getEntity() instanceof PlayerEntity player) || !isTracking(player)) return;
        float amount = event.getAmount();
        if (amount <= 0) return;

        DamageSource source = event.getSource();
        if (BCConfig.DangerTracker.getBooleanValue()) {
            PENDING_HITS.put(source, new RawHit(player.getUuid(), player.getWorld().getTime(), amount));
        }
        if (!BCConfig.DamageDisplayHurt.getBooleanValue()) return;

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
        if (!isTracking(player)) return;

        DamageSource source = event.getSource();
        RawHit hit = PENDING_HITS.remove(source);
        boolean debug = BCConfig.DamageDisplayHurt.getBooleanValue();
        boolean warn = BCConfig.DangerTracker.getBooleanValue() && hit != null
                && hit.player().equals(player.getUuid()) && hit.tick() == player.getWorld().getTime();
        if (!debug && !warn) return;
        AbstractPlayerDamageModel before = event.getBeforeDamage();
        AbstractPlayerDamageModel after = event.getAfterDamage();
        float taken = 0;
        List<Text> parts = debug ? new ArrayList<>() : List.of();
        for (EnumPlayerPart part : EnumPlayerPart.VALUES) {
            AbstractDamageablePart oldPart = before.getFromEnum(part);
            AbstractDamageablePart newPart = after.getFromEnum(part);
            if (oldPart == null || newPart == null) continue;
            float delta = oldPart.currentHealth - newPart.currentHealth;
            if (delta > 0) taken += delta;
            if (debug && delta > 0.001F) {
                parts.add(Text.literal(part.name() + ":")
                        .append(Text.literal(String.format(Locale.ROOT, "%.1f", delta)).formatted(Formatting.GRAY)));
            }
        }

        if (warn && taken > DANGER_THRESHOLD) {
            player.sendMessage(Text.literal(describeSource(source)).formatted(Formatting.WHITE)
                    .append(" (").append(dangerNumber(hit.amount())).append(") 造成了 (")
                    .append(dangerNumber(taken)).append(") 点结算伤害"), false);
        }
        if (!debug) return;

        send(player, "结算伤害", damageDetails(taken, source.getName())
                .append(" | 未分摊:").append(number(event.getUndistributedDamage()))
                .append(" | 各部位:").append(parts.isEmpty() ? Text.literal("-") : Texts.join(parts, Text.literal(", ")))
                .append(" | 来源:" + describeSource(source)));
        shownActual = true;
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof PlayerEntity player) || !shouldShowDebug(player)) return;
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
        if (!shouldShowDebug(player)) return;
        float original = player.getHealth();
        float delta = target - original;
        if (Math.abs(delta) < 0.001F) return;
        shownActual = false;
        lastHurtPlayer = null;
        send(player, "setHealth", Text.literal(" 目标:").append(number(target))
                .append(" | 原血:").append(number(original))
                .append(" | 数值:").append(incomingNumber(delta, "%+.2f")));
    }

    private static boolean shouldShowDebug(PlayerEntity player) {
        return BCConfig.DamageDisplayHurt.getBooleanValue() && isTracking(player);
    }

    private static boolean isTracking(PlayerEntity player) {
        if (player.getWorld().isClient()) return false;
        if (!BCConfig.DamageDisplayHurt.getBooleanValue() && !BCConfig.DangerTracker.getBooleanValue()) return false;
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

    private static Text dangerNumber(float value) {
        return Text.literal(String.format(Locale.ROOT, "%.2f", value)).formatted(Formatting.RED);
    }

    private static void send(PlayerEntity player, String tag, Text details) {
        player.sendMessage(Text.empty().formatted(Formatting.DARK_GRAY)
                .append(Text.literal("[" + tag + "]").formatted(Formatting.RED))
                .append(details), false);
    }
}
