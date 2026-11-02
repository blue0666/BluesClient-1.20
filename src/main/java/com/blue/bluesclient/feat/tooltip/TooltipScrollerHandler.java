package com.blue.bluesclient.feat.tooltip;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class TooltipScrollerHandler {
    private static final float STEP = 20f;
    private static final float LERP = 0.35f;

    private static float offsetY;
    private static float targetY;
    private static ItemStack lastStack = ItemStack.EMPTY;

    private TooltipScrollerHandler() {}


    public static int getOffsetY() {
        return isHoveringItem() ? Math.round(offsetY) : 0;
    }

    @SubscribeEvent
    public static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!shouldHandleScroll()) return;

        targetY -= (float) Math.signum(event.getScrollDelta()) * STEP;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onTooltip(RenderTooltipEvent.Pre event) {
        if (!BCConfig.ToolTipScroller.getBooleanValue()) return;

        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        if (!ItemStack.areItemsEqual(lastStack, stack)) {
            offsetY = 0;
            targetY = 0;
            lastStack = stack.copy();
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        offsetY = 0;
        targetY = 0;
        lastStack = ItemStack.EMPTY;
    }

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (!BCConfig.ToolTipScroller.getBooleanValue()) return;

        float distance = targetY - offsetY;
        if (Math.abs(distance) < 0.5f) {
            offsetY = targetY;
        } else {
            offsetY += distance * LERP;
        }
    }

    public static boolean isHoveringItem() {
        if (!BCConfig.ToolTipScroller.getBooleanValue()) return false;

        Screen current = MinecraftClient.getInstance().currentScreen;
        if (!(current instanceof HandledScreen<?> screen)) return false;

        Slot slot = screen.getSlotUnderMouse();
        return slot != null && slot.hasStack();
    }

    public static boolean shouldHandleScroll() {
        return isHoveringItem() && Screen.hasShiftDown();
    }
}
