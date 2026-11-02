package com.blue.bluesclient.feat.autounlock;

import com.blue.bluesclient.config.BCConfig;
import com.max.lock.client.gui.LockPickingScreen;
import com.max.lock.common.menu.LockPickingMenu;
import com.max.lock.common.network.TryPinPacket;
import net.minecraft.client.MinecraftClient;

import java.util.Random;

public final class AutoUnlock {
    private static LockPickingMenu pendingMenu;

    private AutoUnlock() {}

    public static void onOpened(LockPickingMenu menu) {
        pendingMenu = null;
        if (!BCConfig.AutoUnlock.getBooleanValue()) return;
        if (menu.isOpen()) return;

        int length = menu.lockable.lock.getLength();
        if (length <= 0 || length > 127) return;

        int[] combination = compute(menu.lockable.lock.id, length);
        pendingMenu = menu;

        for (int pin : combination) {
            TryPinPacket.send((byte) pin);
        }
    }

    public static void onResult(LockPickingMenu menu) {
        if (pendingMenu != menu) return;
        if (!menu.isOpen()) return;

        pendingMenu = null;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (client.player.currentScreenHandler != menu) return;
        if (!(client.currentScreen instanceof LockPickingScreen)) return;

        client.player.closeHandledScreen();
    }

    private static int[] compute(int id, int length) {
        Random random = new Random(id);
        int[] result = new int[length];

        for (int i = 0; i < length; i++) {
            result[i] = i;
        }

        for (int i = length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int value = result[j];
            result[j] = result[i];
            result[i] = value;
        }

        return result;
    }
}
