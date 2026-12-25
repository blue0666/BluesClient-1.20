package com.blue.bluesclient.feat.damagepipeline;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.IEventListener;

import java.util.HashMap;
import java.util.Map;

/** 仅在当前目标的 Forge 战斗事件中使用 EventBus 自带的逐监听器分发接口。 */
public final class DamageEventTrace {
    private DamageEventTrace() {}

    public static boolean tracks(Event event) {
        if (event instanceof AttackEntityEvent attack) return DamageTrace.targets(attack.getTarget());
        if (event instanceof CriticalHitEvent hit) return DamageTrace.targets(hit.getTarget());
        return event instanceof LivingEvent living && DamageTrace.targets(living.getEntity())
                && (event instanceof LivingAttackEvent || event instanceof LivingHurtEvent
                || event instanceof LivingDamageEvent || event instanceof ShieldBlockEvent);
    }

    public static boolean post(IEventBus bus, Event event) {
        DamageReport report = DamageTrace.report();
        Class<?> type = event.getClass();
        String name = (type.isAnonymousClass() ? type.getSuperclass() : type).getSimpleName();
        boolean critical = event instanceof CriticalHitEvent;
        if (critical) report.critical(name);
        else report.event(name);

        boolean cancelled = bus.post(event, DamageEventTrace::invoke);
        if (event instanceof LivingHurtEvent || event instanceof LivingDamageEvent) {
            if (cancelled && event instanceof LivingHurtEvent) DamageTrace.current().cancelPendingBonuses();
            // ForgeHooks 返回零，即使取消事件时保留了原有的 amount。
            report.endDamageEvent(cancelled ? 0 : value(event));
        } else if (!critical) {
            if (cancelled && event instanceof LivingAttackEvent) report.attackCancelled();
            report.endEvent();
        }
        // 暴击段还需等待 Forge 的最终判定及 Player.attack 的实际合计。
        return cancelled;
    }

    private static float value(Event event) {
        if (event instanceof LivingHurtEvent hurt) return hurt.getAmount();
        if (event instanceof LivingDamageEvent damage) return damage.getAmount();
        if (event instanceof CriticalHitEvent critical) return critical.getDamageModifier();
        if (event instanceof ShieldBlockEvent shield) return shield.getBlockedDamage();
        return 0;
    }

    private static void invoke(IEventListener handler, Event event) {
        DamageTrace trace = DamageTrace.current();
        if (trace == null || handler instanceof EventPriority) {
            handler.invoke(event);
            return;
        }
        float before = value(event);
        boolean wasCancelled = event.isCanceled();
        Event.Result oldResult = event.getResult();
        int ticks = event instanceof LivingAttackEvent attack ? attack.getEntity().timeUntilRegen : 0;
        Listener previous = trace.listener;
        Listener listener = new Listener(handler, before);
        trace.listener = listener;
        try {
            handler.invoke(event);
        } finally {
            trace.listener = previous;
        }
        float after = value(event);
        if (event instanceof LivingAttackEvent attack) {
            int remaining = attack.getEntity().timeUntilRegen;
            if (ticks != remaining) {
                DamageTrace.line(listener.name() + "：无敌帧 " + ticks + "t -> " + remaining + "t");
            }
        }
        boolean statusChanged = wasCancelled != event.isCanceled() || oldResult != event.getResult();
        if (!statusChanged && (listener.detailed || !DamageReport.changed(before, after))) return;
        String label = listener.name() + "：";
        if (event instanceof CriticalHitEvent) {
            DamageTrace.line(label + DamageTrace.number(before) + " " + oldResult + " -> "
                    + DamageTrace.number(after) + " " + event.getResult());
        } else if (wasCancelled != event.isCanceled()) {
            DamageTrace.line(label + (event.isCanceled() ? Formatting.RED + "CANCELED" : "恢复事件"));
        } else {
            DamageTrace.line(label + DamageReport.change(before, after));
        }
    }

    public static void remember(int key, Enchantment enchantment, int level) {
        Listener listener = DamageTrace.current().listener;
        if (listener == null) return;
        if (listener.enchantments == null) listener.enchantments = new HashMap<>();
        listener.enchantments.merge(key, new Effect(enchantment, level), (a, b) ->
                a.enchantment == b.enchantment ? new Effect(enchantment, 0) : Effect.UNKNOWN);
    }

    public static String enchantment(int key) {
        Listener listener = DamageTrace.current().listener;
        if (listener == null || listener.enchantments == null) return null;
        Effect effect = listener.enchantments.get(key);
        if (effect == null || effect == Effect.UNKNOWN) return null;
        // 多件装备共用一个读取点时，只显示附魔名，不能用最后一件的等级代替总等级。
        return DamageNames.display(effect.level == 0 ? Text.translatable(effect.enchantment.getTranslationKey())
                : effect.enchantment.getName(effect.level));
    }

    public static void written(LivingEvent event, String name) {
        Listener listener = DamageTrace.current().listener;
        if (listener == null) return;
        float amount = value(event);
        if (DamageReport.changed(listener.amount, amount)) {
            DamageTrace.line((name == null ? listener.name() : name) + "：" + DamageReport.change(listener.amount, amount));
            listener.detailed = true;
        }
        listener.amount = amount;
    }

    private record Effect(Enchantment enchantment, int level) {
        static final Effect UNKNOWN = new Effect(null, 0);
    }

    static final class Listener {
        private final IEventListener handler;
        private Map<Integer, Effect> enchantments;
        private float amount;
        boolean detailed;

        Listener(IEventListener handler, float amount) {
            this.handler = handler;
            this.amount = amount;
        }

        String name() {
            String raw = handler.toString();
            int descriptor = raw.indexOf('(');
            if (raw.startsWith("ASM: ") && descriptor > 5) {
                String[] parts = raw.substring(5, descriptor).split(" +");
                if (parts.length > 1) {
                    String owner = parts[parts.length - 2].split("@", 2)[0];
                    return DamageNames.shortName(owner) + "." + parts[parts.length - 1];
                }
            }
            String name = handler.listenerName();
            int lambda = name.indexOf("$$Lambda");
            return DamageNames.shortName(lambda < 0 ? name : name.substring(0, lambda));
        }
    }
}
