package com.blue.bluesclient.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.JsonUtils;

import java.io.File;

public final class BCConfigHandler implements IConfigHandler {
    public static final BCConfigHandler INSTANCE = new BCConfigHandler();
    private static final File FILE = new File(FileUtils.getConfigDirectory(), "bluesclient.json");

    private BCConfigHandler() {}

    @Override
    public void load() {
        JsonElement element = JsonUtils.parseJsonFile(FILE);
        if (element == null || !element.isJsonObject()) return;
        JsonObject root = element.getAsJsonObject();
        ConfigUtils.readConfigBase(root, "features", BCConfig.FEATURES);
        ConfigUtils.readConfigBase(root, "glow", BCConfig.GLOW);
        ConfigUtils.readConfigBase(root, "lists", BCConfig.LISTS);
        ConfigUtils.readConfigBase(root, "misc", BCConfig.MISC);
        // MaFglib 从 JSON 重载布尔值时不会触发回调，同步集成服务端使用的开关。
        BCConfig.NoBurntBasic.onValueChanged();
        ConfigUtils.readConfigBase(root, "debug", BCConfig.DEBUG);
        ConfigUtils.readConfigBase(root, "hotkeys", BCConfig.HOTKEYS);
    }

    @Override
    public void save() {
        JsonObject root = new JsonObject();
        ConfigUtils.writeConfigBase(root, "features", BCConfig.FEATURES);
        ConfigUtils.writeConfigBase(root, "glow", BCConfig.GLOW);
        ConfigUtils.writeConfigBase(root, "lists", BCConfig.LISTS);
        ConfigUtils.writeConfigBase(root, "misc", BCConfig.MISC);
        ConfigUtils.writeConfigBase(root, "debug", BCConfig.DEBUG);
        ConfigUtils.writeConfigBase(root, "hotkeys", BCConfig.HOTKEYS);
        JsonUtils.writeJsonToFile(root, FILE);
    }
}
