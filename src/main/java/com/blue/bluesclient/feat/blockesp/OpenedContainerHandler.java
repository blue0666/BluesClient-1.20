package com.blue.bluesclient.feat.blockesp;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.LinkedHashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = "bluesclient", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class OpenedContainerHandler {
    private static final Set<BlockPos> OPENED = new LinkedHashSet<>();
    private static BlockPos pending;
    private static int pendingAge;
    private OpenedContainerHandler() {}

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!BCConfig.ContainerGlowSkipOpened.getBooleanValue()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || event.getEntity() != client.player) return;
        BlockPos pos = event.getPos();
        if (client.world.getBlockEntity(pos) == null) return;
        pending = pos.toImmutable();
        pendingAge = 0;
    }

    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Opening event) {
        if (!BCConfig.ContainerGlowSkipOpened.getBooleanValue() || pending == null) return;
        if (!(event.getNewScreen() instanceof HandledScreen<?>)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null && client.world.getBlockEntity(pending) != null) {
            addOpened(client.world, pending);
        }
        pending = null;
        pendingAge = 0;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pending == null) return;
        if (++pendingAge > 40) {
            pending = null;
            pendingAge = 0;
        }
    }

    private static void addOpened(ClientWorld world, BlockPos pos) {
        OPENED.add(pos.toImmutable());
        BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock) || !state.contains(ChestBlock.CHEST_TYPE)) return;
        ChestType type = state.get(ChestBlock.CHEST_TYPE);
        if (type == ChestType.SINGLE) return;
        BlockPos other = pos.offset(ChestBlock.getFacing(state));
        BlockState otherState = world.getBlockState(other);
        if (otherState.getBlock() == state.getBlock()
                && otherState.contains(ChestBlock.CHEST_TYPE)
                && otherState.get(ChestBlock.CHEST_TYPE) == type.getOpposite()
                && otherState.get(ChestBlock.FACING) == state.get(ChestBlock.FACING)) {
            OPENED.add(other.toImmutable());
        }
    }

    public static boolean shouldHide(BlockPos pos, ContainerGlowController.Highlight color) {
        return BCConfig.ContainerGlowSkipOpened.getBooleanValue()
                && color.equals(new ContainerGlowController.Highlight(1, 1, 1))
                && OPENED.contains(pos);
    }

    public static void clear() {
        OPENED.clear();
        pending = null;
        pendingAge = 0;
    }
}
