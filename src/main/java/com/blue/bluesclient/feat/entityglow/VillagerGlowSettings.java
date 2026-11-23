package com.blue.bluesclient.feat.entityglow;

import com.blue.bluesclient.config.BCConfig;
import com.blue.bluesclient.config.BCConfigHandler;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Formatting;
import net.minecraft.village.VillagerProfession;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class VillagerGlowSettings {
    public enum Color implements IConfigOptionListEntry {
        BLACK(Formatting.BLACK), DARK_BLUE(Formatting.DARK_BLUE), DARK_GREEN(Formatting.DARK_GREEN),
        DARK_AQUA(Formatting.DARK_AQUA), DARK_RED(Formatting.DARK_RED), DARK_PURPLE(Formatting.DARK_PURPLE),
        GOLD(Formatting.GOLD), GRAY(Formatting.GRAY), DARK_GRAY(Formatting.DARK_GRAY),
        BLUE(Formatting.BLUE), GREEN(Formatting.GREEN), AQUA(Formatting.AQUA), RED(Formatting.RED),
        LIGHT_PURPLE(Formatting.LIGHT_PURPLE), YELLOW(Formatting.YELLOW), WHITE(Formatting.WHITE);

        private final Formatting formatting;
        Color(Formatting formatting) { this.formatting = formatting; }
        public Formatting formatting() { return formatting; }
        public int rgb() { return formatting.getColorValue(); }
        @Override public String getStringValue() { return name(); }
        @Override public String getDisplayName() { return name(); }
        @Override public IConfigOptionListEntry cycle(boolean forward) {
            Color[] values = values();
            return values[Math.floorMod(ordinal() + (forward ? 1 : -1), values.length)];
        }
        @Override public IConfigOptionListEntry fromString(String value) {
            try { return Color.valueOf(value.toUpperCase(Locale.ROOT)); }
            catch (IllegalArgumentException e) { return WHITE; }
        }
    }

    public record Setting(boolean enabled, Color color) {}
    private VillagerGlowSettings() {}

    public static String key(VillagerProfession profession) {
        return Registries.VILLAGER_PROFESSION.getId(profession).getPath();
    }

    public static Setting get(VillagerProfession profession) {
        String prefix = key(profession) + ":";
        for (String row : BCConfig.VillagerGlowList.getStrings()) {
            if (!row.startsWith(prefix)) continue;
            String[] parts = row.split(":", 3);
            if (parts.length != 3) break;
            return new Setting(Boolean.parseBoolean(parts[1]), (Color) Color.WHITE.fromString(parts[2]));
        }
        return new Setting(false, Color.WHITE);
    }

    public static void set(VillagerProfession profession, boolean enabled, Color color) {
        String prefix = key(profession) + ":";
        List<String> rows = new ArrayList<>(BCConfig.VillagerGlowList.getStrings());
        rows.removeIf(row -> row.startsWith(prefix));
        rows.add(prefix + enabled + ":" + color.name());
        BCConfig.VillagerGlowList.setStrings(rows);
        BCConfigHandler.INSTANCE.save();
    }

    public static boolean shouldGlow(VillagerEntity villager) {
        return BCConfig.VillagerGlow.getBooleanValue() && get(villager.getVillagerData().getProfession()).enabled();
    }

    public static int color(VillagerEntity villager) {
        return get(villager.getVillagerData().getProfession()).color().rgb();
    }
}
