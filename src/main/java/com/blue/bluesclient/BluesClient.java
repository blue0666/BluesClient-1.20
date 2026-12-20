package com.blue.bluesclient;

import com.blue.bluesclient.config.BCKeybinds;
import com.blue.bluesclient.config.BCConfigHandler;
import com.blue.bluesclient.config.gui.BCConfigScreen;
import com.blue.bluesclient.feat.autopickup.AutoPickUp;
import com.blue.bluesclient.feat.burnt.BurntProtectionHandler;
import com.blue.bluesclient.feat.debug.SimpleDifficultyDebugHandler;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.event.TickHandler;
import org.thinkingstudio.mafglib.util.ForgePlatformUtils;
import com.blue.bluesclient.feat.tooltip.MoreToolTips;
import com.blue.bluesclient.feat.tooltip.TooltipScrollerHandler;
import com.blue.bluesclient.feat.damagedisplay.IncomingDamageDisplayHandler;
import net.minecraft.client.MinecraftClient;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("bluesclient")
public class BluesClient {

    public static final Logger LOGGER = LogManager.getLogger();

    public BluesClient() {

        ForgePlatformUtils.getInstance().registerModConfigScreen("bluesclient", BCConfigScreen::new);

        // This is our mod's event bus, used for things like registry or lifecycle events
        @SuppressWarnings("removal")
        IEventBus MOD_BUS = FMLJavaModLoadingContext.get().getModEventBus();

        // This listener is fired on both client and server during setup.
        MOD_BUS.addListener(this::commonSetup);
        // This listener is only fired during client setup, so we can use client-side methods here.
        MOD_BUS.addListener(this::clientSetup);

        // Most other events are fired on Forge's bus.
        // If we want to use annotations to register event listeners,
        // we need to register our object like this!
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(MoreToolTips.class);
        MinecraftForge.EVENT_BUS.register(TooltipScrollerHandler.class);
        MinecraftForge.EVENT_BUS.register(IncomingDamageDisplayHandler.class);
        // For more information on how to deal with events in Forge,
        // like automatically subscribing an entire class to an event bus
        // or using static methods to listen to events,
        // feel free to check out the Forge wiki!
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Hello from common setup! This is *after* registries are done, so we can do this:");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("Hey, we're on Minecraft version {}!", MinecraftClient.getInstance().getGameVersion());
        event.enqueueWork(() -> {
            ConfigManager.getInstance().registerConfigHandler("bluesclient", BCConfigHandler.INSTANCE);
            BCConfigHandler.INSTANCE.load();
            BCKeybinds.init();
            if (ModList.get().isLoaded("itemphysic")) {
                TickHandler.getInstance().registerClientTickHandler(AutoPickUp::onTick);
            }
            if (ModList.get().isLoaded("simple_difficulty")) {
                MinecraftForge.EVENT_BUS.register(SimpleDifficultyDebugHandler.class);
            }
            if (ModList.get().isLoaded("burnt")) {
                BurntProtectionHandler.register();
            }
        });
    }

}
