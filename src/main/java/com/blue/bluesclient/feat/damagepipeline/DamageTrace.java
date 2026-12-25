package com.blue.bluesclient.feat.damagepipeline;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Language;

import java.lang.ref.WeakReference;

/** 一次攻击的作用域。主目标复用攻击面板，横扫、反伤和事件中产生的伤害单独入栈。 */
public final class DamageTrace implements AutoCloseable {
    private static final ThreadLocal<DamageTrace> CURRENT = new ThreadLocal<>();
    private static WeakReference<Entity> lastTarget = new WeakReference<>(null);
    private static long startTick;

    private final DamageTrace parent;
    private final ServerPlayerEntity viewer;
    private final Entity target;
    private final DamageReport report;
    private PMLDamageReport pml;
    private DamageSource primary, sweep;
    private float primaryAmount, sweepAmount;
    DamageEventTrace.Listener listener;

    private DamageTrace(DamageTrace parent, ServerPlayerEntity viewer, Entity target) {
        this.parent = parent;
        this.viewer = viewer;
        this.target = target;
        if (viewer == null) {
            // 无关的嵌套攻击也要隔离，不能把它的附魔、护甲等数据记在父攻击上。
            report = null;
        } else {
            long now = target.getWorld().getTime();
            if (parent == null && lastTarget.get() != target) {
                lastTarget = new WeakReference<>(target);
                startTick = now;
            }
            report = new DamageReport(now - startTick, Formatting.strip(target.getName().getString()));
        }
        CURRENT.set(this);
    }

    public static DamageTrace begin(PlayerEntity player, Entity target) {
        return open(player, target, CURRENT.get());
    }

    private static DamageTrace open(Entity attacker, Entity target, DamageTrace parent) {
        if (target == null || target.getWorld().isClient()) return null;
        if (target instanceof LivingEntity && !(target instanceof PlayerEntity)
                && attacker instanceof ServerPlayerEntity player && BCConfig.DamageDisplayPipeline.getBooleanValue()) {
            MinecraftServer server = player.getServer();
            if (server != null && !server.isDedicated() && server.isHost(player.getGameProfile())) {
                return new DamageTrace(parent, player, target);
            }
        }
        return parent == null ? null : new DamageTrace(parent, null, target);
    }

    public static void outgoing(DamageSource source, float amount, boolean sweeping) {
        DamageTrace trace = current();
        if (trace == null) return;
        if (sweeping) {
            trace.sweep = source;
            trace.sweepAmount = amount;
        } else {
            trace.primary = source;
            trace.primaryAmount = amount;
            trace.report.source(sourceId(source), false);
        }
    }

    public static DamageTrace hit(LivingEntity target, DamageSource source, float amount) {
        DamageTrace parent = CURRENT.get();
        if (parent == null && (target.getWorld().isClient() || !BCConfig.DamageDisplayPipeline.getBooleanValue())) {
            return null;
        }
        if (parent != null && parent.report != null && parent.primary == source && parent.target == target
                && parent.listener == null) {
            parent.primary = null;
            parent.report.attack(parent.primaryAmount, amount);
            return null;
        }
        DamageTrace trace = open(source.getAttacker(), target, parent);
        if (trace != null && trace.report != null) {
            boolean sweeping = parent != null && parent.sweep == source && parent.listener == null;
            trace.report.source(sourceId(source), sweeping);
            trace.report.attack(sweeping ? parent.sweepAmount : amount, amount);
            if (sweeping) parent.sweep = null;
        }
        return trace;
    }

    // 有些生物会在自己的 damage 中直接返回，不调用 LivingEntity.damage。
    public static void finishPrimary(boolean accepted) {
        DamageTrace trace = current();
        if (trace == null || trace.primary == null) return;
        trace.primary = null;
        if (!accepted) {
            trace.report.attack(trace.primaryAmount, trace.primaryAmount);
            trace.report.rejected("目标提前返回（未进入 LivingEntity.damage）");
            trace.report.finishAttack(false);
        }
    }

    private static String sourceId(DamageSource source) {
        return source.getTypeRegistryEntry().getKey().map(key -> key.getValue().toString()).orElseGet(source::getName);
    }

    static DamageTrace current() {
        DamageTrace trace = CURRENT.get();
        return trace != null && trace.report != null ? trace : null;
    }

    public static boolean active() { return current() != null; }
    public static boolean targets(Entity entity) {
        DamageTrace trace = current();
        return trace != null && trace.target == entity;
    }

    public static DamageReport report() { return CURRENT.get().report; }
    public static void line(String text) { report().line(text); }
    public static String number(double value) { return DamageReport.number(value); }
    public static boolean showReduction(double before, double after) {
        return active() && DamageReport.changed(before, after);
    }

    public static String level(int level) {
        return Language.getInstance().get("enchantment.level." + level, Integer.toString(level));
    }

    public static PMLDamageReport pml() {
        DamageTrace trace = CURRENT.get();
        if (trace.pml == null) trace.pml = new PMLDamageReport();
        return trace.pml;
    }

    void cancelPendingBonuses() {
        if (pml != null) pml.cancelled();
    }

    public static String listenerName() {
        DamageTrace trace = current();
        return trace == null || trace.listener == null ? "" : trace.listener.name();
    }

    public static void listenerDetailed() {
        DamageTrace trace = current();
        if (trace != null && trace.listener != null) trace.listener.detailed = true;
    }

    @Override
    public void close() {
        if (parent == null) CURRENT.remove();
        else CURRENT.set(parent);
        if (viewer == null) return;

        DamageTrace caller = parent;
        while (caller != null && caller.report == null) caller = caller.parent;
        if (caller != null) {
            caller.report.nested(caller.listener == null ? "" : caller.listener.name(), report);
        } else {
            String message = report.render();
            if (!message.isEmpty()) viewer.sendMessage(Text.literal(message), false);
        }
    }
}
