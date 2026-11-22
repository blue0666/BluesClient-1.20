package com.blue.bluesclient.feat.autoreforge;

import com.blue.bluesclient.config.BCConfig;
import com.kettle.qualityequipment.events.ClientEvents;
import com.kettle.qualityequipment.menu.ReforgingStationMenu;
import com.kettle.qualityequipment.network.NetworkManager;
import com.kettle.qualityequipment.network.ReforgeButtonPressedPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public final class AutoReforgeController {
    private static final int RESPONSE_TIMEOUT_TICKS = 100;
    private final ReforgingStationMenu menu;
    private boolean running;
    private boolean awaitingResponse;
    private int materialCountBefore;
    private int waitTicks;
    private Item reforgedItem;

    public AutoReforgeController(ReforgingStationMenu menu) {
        this.menu = menu;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean canStart() {
        if (!menu.isReadyToReforge() || ClientEvents.CLIENT_QUALITIES == null
                || ClientEvents.CLIENT_QUALITIES.isEmpty()) return false;
        return BCConfig.ReforgeColor.getOptionListValue() != ReforgeColorLevel.NO_COLOR
                || !BCConfig.ReforgeQualityWhitelist.getStrings().isEmpty();
    }

    public void toggle() {
        if (running) {
            stop();
        } else if (canStart()) {
            running = true;
            sendNext();
        }
    }

    public void stop() {
        running = false;
        awaitingResponse = false;
    }

    public void tick() {
        if (!running) return;
        ItemStack item = menu.getSlot(0).getStack();
        if (item.isEmpty() || item.getItem() != reforgedItem) {
            stop();
            return;
        }

        if (awaitingResponse) {
            if (++waitTicks > RESPONSE_TIMEOUT_TICKS) {
                stop();
                return;
            }
            ItemStack material = menu.getSlot(1).getStack();
            if (material.getCount() >= materialCountBefore) return;
            awaitingResponse = false;
        }

        if (ReforgeTargetMatcher.getQuality(item) == null) {
            stop();
            return;
        }
        if (ReforgeTargetMatcher.matches(item) || !menu.isReadyToReforge()) {
            stop();
            return;
        }
        sendNext();
    }

    private void sendNext() {
        if (!menu.isReadyToReforge() || ClientEvents.CLIENT_QUALITIES == null
                || ClientEvents.CLIENT_QUALITIES.isEmpty()) {
            stop();
            return;
        }
        reforgedItem = menu.getSlot(0).getStack().getItem();
        materialCountBefore = menu.getSlot(1).getStack().getCount();
        waitTicks = 0;
        awaitingResponse = true;
        NetworkManager.sendToServer(new ReforgeButtonPressedPacket(menu.syncId));
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null && client.player != null) {
            client.world.playSound(client.player, client.player.getBlockPos(),
                    SoundEvents.BLOCK_ANVIL_USE, SoundCategory.AMBIENT);
        }
    }
}
