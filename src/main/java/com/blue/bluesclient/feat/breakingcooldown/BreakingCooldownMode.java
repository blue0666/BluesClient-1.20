package com.blue.bluesclient.feat.breakingcooldown;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;

import java.util.Locale;

public enum BreakingCooldownMode implements IConfigOptionListEntry {
    NORMAL("正常"),
    DISABLE("禁用"),
    FORCE("强制");

    private final String displayName;

    BreakingCooldownMode(String displayName) {
        this.displayName = displayName;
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
    public BreakingCooldownMode cycle(boolean forward) {
        BreakingCooldownMode[] modes = values();
        return modes[Math.floorMod(ordinal() + (forward ? 1 : -1), modes.length)];
    }

    @Override
    public BreakingCooldownMode fromString(String value) {
        for (BreakingCooldownMode mode : values()) {
            if (mode.getStringValue().equalsIgnoreCase(value)) return mode;
        }
        return NORMAL;
    }
}
