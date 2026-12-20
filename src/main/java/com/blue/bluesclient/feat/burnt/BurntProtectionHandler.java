package com.blue.bluesclient.feat.burnt;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.pixelbank.burnt.util.BurntProtection;

public final class BurntProtectionHandler {
    // 配置在客户端修改，野火的计划刻在集成服务端执行。
    private static volatile boolean disabled;

    private BurntProtectionHandler() {}

    public static void register() {
        disabled = BCConfig.NoBurntBasic.getBooleanValue();
        BCConfig.NoBurntBasic.setValueChangeCallback(option -> disabled = option.getBooleanValue());
        BurntProtection.register((world, from, to) -> isDisabled());
    }

    public static boolean isDisabled() {
        if (!disabled) return false;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        // 集成服务端对局域网开放后，isRemote() 为 true。
        return server != null && server.isOnThread() && server.isSingleplayer() && !server.isRemote();
    }
}
