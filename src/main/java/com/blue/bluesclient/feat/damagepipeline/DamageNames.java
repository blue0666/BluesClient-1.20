package com.blue.bluesclient.feat.damagepipeline;

import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import net.minecraft.util.Language;

/** 仅处理伤害报告中的显示名，保留物品自定义名称和附魔等级。 */
public final class DamageNames {
    private DamageNames() {}

    public static String display(Text text) {
        String name = text.getString();
        if (text.getContent() instanceof TranslatableTextContent translated) {
            String key = translated.getKey();
            if (name.startsWith(key) && !Language.getInstance().hasTranslation(key)) {
                return shortName(key) + name.substring(key.length());
            }
        }
        return name;
    }

    static String modifier(String raw, String attributeId) {
        Language language = Language.getInstance();
        if (language.hasTranslation(raw)) return Formatting.strip(language.get(raw));

        // 有些修饰器在物品翻译键后附加属性 ID，或在品质翻译键前附加模组名。
        String suffix = "." + attributeId;
        String key = raw.endsWith(suffix) ? raw.substring(0, raw.length() - suffix.length()) : raw;
        String left = key;
        String right = key;
        while (left.contains(".")) {
            if (language.hasTranslation(left)) return Formatting.strip(language.get(left));
            if (language.hasTranslation(right)) return Formatting.strip(language.get(right));
            left = left.substring(0, left.lastIndexOf('.'));
            right = right.substring(right.indexOf('.') + 1);
        }
        return shortName(key);
    }

    static String shortName(String name) {
        return name.substring(Math.max(name.lastIndexOf('.'), name.lastIndexOf(':')) + 1);
    }
}
