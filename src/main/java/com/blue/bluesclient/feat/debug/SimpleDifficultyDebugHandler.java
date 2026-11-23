package com.blue.bluesclient.feat.debug;

import com.blue.bluesclient.config.BCConfig;
import com.kettle.simpledifficultyreforged.SimpleDifficultyConfig;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class SimpleDifficultyDebugHandler {
    private static boolean initialized;
    private static boolean configuredHideCoordinates;

    private SimpleDifficultyDebugHandler() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        if (!initialized) {
            configuredHideCoordinates = SimpleDifficultyConfig.hide_coordinates;
            initialized = true;
        }
        SimpleDifficultyConfig.hide_coordinates = configuredHideCoordinates
                && !BCConfig.DisableReducedDebugInfo.getBooleanValue();
    }
}
