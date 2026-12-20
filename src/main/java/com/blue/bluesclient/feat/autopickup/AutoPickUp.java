package com.blue.bluesclient.feat.autopickup;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.ClientConnection;
import net.minecraft.util.Hand;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import team.creative.itemphysic.ItemPhysic;
import team.creative.itemphysic.common.CommonPhysic;
import team.creative.itemphysic.common.packet.PickupPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AutoPickUp {
    private static final int MAX_PER_TICK = 10;
    private static final int RETRY_TICKS = 5;
    private static final Map<UUID, Long> RETRY_AFTER = new HashMap<>();

    private AutoPickUp() {}

    public static void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (!BCConfig.AutoPickUp.getBooleanValue() || client.world == null || player == null) {
            RETRY_AFTER.clear();
            return;
        }
        if (client.currentScreen != null || client.isPaused() || client.interactionManager == null
                || !player.isAlive() || !ItemPhysic.CONFIG.pickup.canPickup(player)) return;

        ClientConnection connection = player.networkHandler.getConnection();
        if (!connection.isLocal() && !ItemPhysic.NETWORK.instance.isRemotePresent(connection)) return;

        double reach = CommonPhysic.getReachDistance(player);
        if (reach <= 0 || !Double.isFinite(reach)) return;

        long tick = client.world.getTime();
        RETRY_AFTER.values().removeIf(until -> until <= tick);
        Vec3d eyes = player.getEyePos();
        double margin = ItemPhysic.CONFIG.pickup.hitboxIncrease;
        Box area = new Box(eyes, eyes).expand(reach + margin);
        PlayerInventory inventory = player.getInventory();
        boolean hasSpace = inventory.getEmptySlot() >= 0;
        List<ItemEntity> targets = new ArrayList<>();
        client.world.collectEntitiesByType(TypeFilter.instanceOf(ItemEntity.class), area,
                item -> item.isAlive() && !item.getStack().isEmpty()
                        && !RETRY_AFTER.containsKey(item.getUuid())
                        && (hasSpace || inventory.getOccupiedSlotWithRoomForStack(item.getStack()) >= 0)
                        && item.getBoundingBox().expand(margin).squaredMagnitude(eyes) <= reach * reach
                        && player.canSee(item),
                targets, MAX_PER_TICK);
        if (targets.isEmpty()) return;

        // ItemPhysic 的右键拾取包直接指定掉落物，无需改变玩家视角。
        player.swingHand(Hand.MAIN_HAND);
        for (ItemEntity item : targets) {
            UUID id = item.getUuid();
            ItemPhysic.NETWORK.sendToServer(new PickupPacket(id, true));
            RETRY_AFTER.put(id, tick + RETRY_TICKS);
        }
    }
}
