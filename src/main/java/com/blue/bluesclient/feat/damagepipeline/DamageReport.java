package com.blue.bluesclient.feat.damagepipeline;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.minecraft.util.Formatting.*;

/** 只负责排版。每次命中独立编号，子命中留在触发它的监听器处。 */
public final class DamageReport {
    private static final String INDENT = "  ";
    private final String header;
    private String source = "";
    private final Section root = new Section(null, null);
    private Section current = root;
    private Section weapon, bonus, critical, attack, damage, protection;
    private float base, extra, multiplier = 1;
    private float attackInput, damageInput, damageOutput;
    private boolean rejected;
    private int remainingTicks;
    private float iframeInput, lastDamage;

    DamageReport(long tick, String target) {
        header = GOLD.toString() + BOLD + "<tick " + tick + "> 目标：" + target;
    }

    void source(String id, boolean sweep) {
        source = " | " + id + (sweep ? " | 横扫" : "");
    }

    static String number(double value) {
        if (value == (long) value) return Long.toString((long) value);
        String text = String.format(Locale.ROOT, "%.2f", value);
        if ("-0.00".equals(text)) return "0";
        return text.endsWith(".00") ? text.substring(0, text.length() - 3) : text;
    }

    static boolean changed(double before, double after) {
        return Math.abs(before - after) >= 0.001;
    }

    static String change(double before, double after) {
        return number(before) + "->" + number(after);
    }

    public void line(String text) { current.step(text); }
    public void summary(String text) { current.total = text; }
    public void rejected(String reason) {
        rejected = true;
        line(RED + reason + "，伤害被拒绝");
    }

    public void panel(double value) {
        base = (float) value;
        Section panel = current.child(BOLD + "-ATTACK_DAMAGE-");
        weapon = panel.child("可暴击合计：" + GOLD + number(value));
        weapon.showEmpty = true;
        bonus = panel.child(null);
    }

    public void panelLine(String text) {
        if (weapon != null) weapon.step(text);
    }

    public void bonusLine(String text) {
        if (bonus != null) bonus.step(text);
    }

    public void cooldown(float progress, float rawBase, float rawBonus, float scaledBase, float scaledBonus) {
        if (progress >= 1) return;
        String label = "攻击冷却 " + number(progress * 100) + "%：";
        if (changed(rawBase, scaledBase)) panelLine(label + change(rawBase, scaledBase));
        if (changed(rawBonus, scaledBonus)) bonusLine(label + change(rawBonus, scaledBonus));
    }

    public void attackTotal(float base, float extra) {
        if (weapon == null) panel(base);
        this.base = base;
        this.extra = extra;
        weapon.title = "可暴击合计：" + GOLD + number(base);
        bonus.title = "不可暴击合计：" + GOLD + number(extra);
        bonus.showEmpty = extra != 0;
        weapon = bonus = null;
    }

    void critical(String name) {
        critical = current = current.child("-" + name + "-");
        multiplier = 1;
    }

    public void multiplier(float value) { multiplier = value; }

    public void criticalResult(float combined) {
        if (critical == null) return;
        String factor = number(multiplier);
        if (factor.contains(".") && factor.endsWith("0")) factor = factor.substring(0, factor.length() - 1);
        critical.total = "合计：" + GRAY + number(base) + WHITE + "*" + GRAY + factor
                + WHITE + "+" + GRAY + number(extra) + WHITE + "=" + GRAY + number(combined)
                + WHITE + " (*" + GRAY + factor + WHITE + ")";
        current = critical.parent;
        critical = null;
    }

    void attack(float sent, float received) {
        attackInput = sent;
        attack = current = current.child(BOLD + "-damage-");
        if (changed(sent, received)) line("目标收到伤害：" + change(sent, received));
    }

    public void iframe(float before, int ticks, float previous) {
        iframeInput = before;
        remainingTicks = ticks;
        lastDamage = previous;
    }

    private void closeAttack(float output) {
        if (remainingTicks > 0 && changed(iframeInput, output)) {
            attack.step("无敌帧减免：" + change(iframeInput, output)
                    + "（剩余 " + remainingTicks + "t，上次伤害 " + number(lastDamage) + "）");
        }
        attack.finish(attackInput, output);
        current = attack.parent;
        attack = null;
    }

    public void accepted(float before, float after) {
        if (attack == null) return;
        if (remainingTicks == 0 && changed(before, after)) line("实际传入伤害：" + change(before, after));
        closeAttack(after);
        damageInput = damageOutput = after;
        damage = current = current.child(BOLD + "-applyDamage-");
    }

    public void finishAttack(boolean success) {
        if (attack == null) return;
        if (!success && remainingTicks == 0 && !rejected) rejected("目标未接受攻击");
        closeAttack(success ? attackInput : 0);
    }

    void event(String name) {
        current = current.child("-" + name + "-");
    }

    void endEvent() { current = current.parent; }

    void attackCancelled() { rejected = true; }

    void endDamageEvent(float after) {
        endEvent();
        damageResult(after);
    }

    public void protectionLine(String text) {
        // 监听器可能会自行预估保护值，只收录减伤阶段真正使用的那一次。
        if (damage == null || current != damage) return;
        if (protection == null) protection = current.child(null);
        protection.step(text);
    }

    public void protectionResult(float before, float after, float points) {
        if (protection != null && !changed(before, after)) protection.rows.clear();
        protection = null;
        if (changed(before, after)) line("保护附魔 EPF " + number(points) + "：" + change(before, after));
    }

    public void damageResult(float value) { damageOutput = value; }

    public void finishDamage() {
        if (damage == null) return;
        damage.finish(damageInput, damageOutput);
        current = damage.parent;
        damage = protection = null;
    }

    void nested(String caller, DamageReport child) {
        current.rows.add((out, indent) -> {
            List<String> nested = child.render(indent + INDENT, indent + "└─ ");
            if (nested.isEmpty()) return;
            if (!caller.isEmpty()) out.step(indent, caller);
            out.lines.addAll(nested);
        });
    }

    String render() {
        return String.join("\n", render("", ""));
    }

    private List<String> render(String indent, String prefix) {
        Output out = new Output();
        root.append(out, indent);
        if (!out.lines.isEmpty()) out.lines.add(0, prefix + header + source + RESET);
        return out.lines;
    }

    private interface Row { void append(Output out, String indent); }

    private static final class Section implements Row {
        final Section parent;
        final List<Row> rows = new ArrayList<>();
        String title, total;
        boolean showEmpty;

        Section(Section parent, String title) {
            this.parent = parent;
            this.title = title;
        }

        Section child(String title) {
            Section child = new Section(this, title);
            rows.add(child);
            return child;
        }

        void step(String text) { rows.add((out, indent) -> out.step(indent, text)); }

        void finish(float before, float after) {
            if (changed(before, after)) total = "合计：" + GOLD + number(before) + WHITE + "->" + GOLD + number(after);
        }

        @Override
        public void append(Output out, String indent) {
            int start = out.lines.size();
            // 标题与合计对齐，只有带标题的阶段才将正文向内缩进一级。
            String bodyIndent = title == null ? indent : indent + INDENT;
            for (Row row : rows) row.append(out, bodyIndent);
            if (total != null) out.lines.add(indent + WHITE + total + RESET);
            if (title != null && (showEmpty || start < out.lines.size())) {
                out.lines.add(start, indent + WHITE + title + RESET);
            }
        }
    }

    private static final class Output {
        private static final Pattern VALUE = Pattern.compile("->|[+-]?\\d+(?:\\.\\d+)?%?");
        final List<String> lines = new ArrayList<>();
        int step;

        void step(String indent, String text) {
            StringBuilder row = new StringBuilder(indent).append(DARK_GRAY).append(++step).append(". ");
            text = text.replace(" -> ", "->");
            int split = text.lastIndexOf('：');
            if (split < 0) split = Math.max(text.lastIndexOf(':'), text.lastIndexOf('='));
            int offset = 0;
            if (split >= 0) {
                Matcher matcher = VALUE.matcher(text).region(split + 1, text.length());
                while (matcher.find()) {
                    row.append(text, offset, matcher.start()).append("->".equals(matcher.group()) ? WHITE : GRAY)
                            .append(matcher.group()).append(DARK_GRAY);
                    offset = matcher.end();
                }
            }
            lines.add(row.append(text, offset, text.length()).append(RESET).toString());
        }
    }
}
