package com.blue.bluesclient.feat.damagepipeline;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.blue.bluesclient.feat.damagepipeline.DamageTrace.number;
import static net.minecraft.util.Formatting.GOLD;

/** 单次命中的加成按 DamageSource 所持有的控制器隔离。 */
public final class PMLDamageReport {
    public enum Kind {
        WEAPON, BASE_FLAT, BASE_PERCENT, FLAT, PERCENT, REDUCTION
    }

    private record Entry(Kind kind, String source, float amount) {
        String describe() {
            String value = switch (kind) {
                case WEAPON -> "武器 ×" + number(amount);
                case BASE_FLAT -> "基础 " + signed(amount);
                case BASE_PERCENT -> "基础倍率 " + signed(amount * 100) + "%";
                case FLAT -> "固定 " + signed(amount);
                case PERCENT -> "倍率 " + signed(amount * 100) + "%";
                case REDUCTION -> "特殊减伤 " + signed(-amount);
            };
            return source + "：" + value;
        }
    }

    private static final class Changes {
        final List<Entry> entries = new ArrayList<>();
        String source;
        DamageEventTrace.Listener sourceListener;
        float weapon = 1;

        void print(String title, String total) {
            DamageReport report = DamageTrace.report();
            report.event(title);
            try {
                // 各阶段按 PML 的结算顺序排列，同一阶段保留原始提交顺序。
                entries.sort(Comparator.comparing(Entry::kind));
                for (Entry entry : entries) report.line(entry.describe());
                if (total != null) report.summary(total);
            } finally {
                report.endEvent();
            }
        }
    }

    private final Map<Object, Changes> pending = new IdentityHashMap<>();

    /** 名称只对当前监听器的下一笔提交有效，具体数值始终取自 DamageControl。 */
    public void nameNext(Object control, String name) {
        Changes changes = pending.computeIfAbsent(control, ignored -> new Changes());
        changes.source = name;
        changes.sourceListener = DamageTrace.current().listener;
    }

    public void add(Object control, Kind kind, float value) {
        Changes changes = pending.computeIfAbsent(control, ignored -> new Changes());
        String name = changes.sourceListener == DamageTrace.current().listener ? changes.source : null;
        changes.source = null;
        changes.sourceListener = null;
        if (value == (kind == Kind.WEAPON ? 1 : 0)) return;
        if (kind == Kind.WEAPON) changes.weapon *= value;
        if (name == null) name = DamageTrace.listenerName();
        changes.entries.add(new Entry(kind, name.isEmpty() ? "DamageControl" : name, value));
    }

    public void replaceReduction(Object control, float amount) {
        Changes changes = pending.get(control);
        if (changes != null) changes.entries.removeIf(entry -> entry.kind == Kind.REDUCTION);
        add(control, Kind.REDUCTION, amount);
    }

    public void reset(Object control) {
        pending.remove(control);
    }

    public void cancelled() {
        for (Changes changes : pending.values()) {
            if (!changes.entries.isEmpty()) changes.print("PML（未结算）", null);
        }
        pending.clear();
    }

    /** 只在 DamageHandler 正式结算时调用，忽略其他模组为预测伤害而执行的临时计算。 */
    public void finish(Object control, float input, float result, float baseFlat, float basePercent,
                       float flat, float percent, float reduction) {
        Changes changes = pending.remove(control);
        if (changes == null || changes.entries.isEmpty()) return;
        String expression = multiply(number(input), changes.weapon);
        expression = multiply(plus(expression, baseFlat), basePercent);
        expression = multiply(plus(expression, flat), percent);
        expression = plus(expression, -reduction);
        changes.print("PML", "合计：" + expression + " = " + GOLD + number(result));
        DamageTrace.listenerDetailed();
    }

    private static String signed(float value) {
        return (value >= 0 ? "+" : "") + number(value);
    }

    private static String plus(String expression, float value) {
        if (value == 0) return expression;
        return expression + (value < 0 ? " - " : " + ") + number(Math.abs(value));
    }

    private static String multiply(String expression, float value) {
        if (value == 1) return expression;
        if (expression.contains(" + ") || expression.contains(" - ")) expression = "(" + expression + ")";
        return expression + " × " + number(value);
    }
}
