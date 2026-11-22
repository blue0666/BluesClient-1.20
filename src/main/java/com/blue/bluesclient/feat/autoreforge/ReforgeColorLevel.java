package com.blue.bluesclient.feat.autoreforge;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;

import java.util.Locale;

public enum ReforgeColorLevel implements IConfigOptionListEntry {
    BLUE("蓝色"),
    AQUA("青色"),
    LIGHT_PURPLE("紫色"),
    NO_COLOR("仅白名单");

    private final String displayName;

    ReforgeColorLevel(String displayName) {
        this.displayName = displayName;
    }

    public boolean acceptsColorCode(char code) {
        char color = Character.toLowerCase(code);
        return switch (this) {
            case BLUE -> color == '9' || color == 'b' || color == 'd' || color == '6';
            case AQUA -> color == 'b' || color == 'd' || color == '6';
            case LIGHT_PURPLE -> color == 'd' || color == '6';
            case NO_COLOR -> false;
        };
    }

    @Override
    public String getStringValue() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public ReforgeColorLevel cycle(boolean forward) {
        ReforgeColorLevel[] levels = values();
        int step = forward ? 1 : levels.length - 1;
        return levels[(ordinal() + step) % levels.length];
    }

    @Override
    public ReforgeColorLevel fromString(String value) {
        for (ReforgeColorLevel level : values()) {
            if (level.getStringValue().equalsIgnoreCase(value)) return level;
        }
        return BLUE;
    }
}
