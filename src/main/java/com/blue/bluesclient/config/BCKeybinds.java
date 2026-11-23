package com.blue.bluesclient.config;

import com.blue.bluesclient.config.gui.BCConfigScreen;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import net.minecraft.client.MinecraftClient;

import java.util.List;

public final class BCKeybinds implements IKeybindProvider {
    public static final BCKeybinds INSTANCE = new BCKeybinds();

    private BCKeybinds() {}

    public static void init() {
        BCConfig.OPEN_WINDOW.getKeybind().setCallback((action, keybind) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.setScreen(new BCConfigScreen(mc.currentScreen));
            return true;
        });
        BCConfig.TOGGLE_ENTITY_GLOW.getKeybind().setCallback((action, keybind) -> {
            BCConfig.EntityGlow.toggleBooleanValue();
            BCConfigHandler.INSTANCE.save();
            return true;
        });
        BCConfig.TOGGLE_CONTAINER_GLOW.getKeybind().setCallback((action, keybind) -> {
            BCConfig.ContainerGlow.toggleBooleanValue();
            BCConfigHandler.INSTANCE.save();
            return true;
        });

        InputEventHandler.getKeybindManager().registerKeybindProvider(INSTANCE);
    }

    @Override
    public void addKeysToMap(IKeybindManager manager) {
        manager.addKeybindToMap(BCConfig.OPEN_WINDOW.getKeybind());
        manager.addKeybindToMap(BCConfig.TOGGLE_ENTITY_GLOW.getKeybind());
        manager.addKeybindToMap(BCConfig.TOGGLE_CONTAINER_GLOW.getKeybind());
    }

    @Override
    public void addHotkeys(IKeybindManager manager) {
        manager.addHotkeysForCategory("BluesClient", "热键", BCConfig.HOTKEYS);
    }
}
