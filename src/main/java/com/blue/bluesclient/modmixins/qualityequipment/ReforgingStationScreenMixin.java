package com.blue.bluesclient.modmixins.qualityequipment;

import com.blue.bluesclient.config.BCConfig;
import com.blue.bluesclient.feat.autoreforge.AutoReforgeController;
import com.kettle.qualityequipment.menu.ReforgingStationScreen;
import com.kettle.qualityequipment.menu.ReforgingStationMenu;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ReforgingStationScreen.class, remap = false)
public abstract class ReforgingStationScreenMixin extends HandledScreen<ReforgingStationMenu> {
    @Unique private AutoReforgeController bluesclient$controller;
    @Unique private ButtonWidget bluesclient$autoButton;

    protected ReforgingStationScreenMixin(ReforgingStationMenu handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"), remap = true, require = 1)
    private void bluesclient$addAutoButton(CallbackInfo ci) {
        if (!BCConfig.AutoReforge.getBooleanValue()) return;
        if (bluesclient$controller == null) bluesclient$controller = new AutoReforgeController(handler);
        bluesclient$autoButton = ButtonWidget.builder(Text.literal("自动"), ignored -> bluesclient$controller.toggle())
                .dimensions(x + backgroundWidth - 40, y + 60, 30, 16)
                .build();
        bluesclient$autoButton.active = bluesclient$controller.canStart();
        addDrawableChild(bluesclient$autoButton);
    }

    @Inject(method = "handledScreenTick", at = @At("TAIL"), remap = true)
    private void bluesclient$tickAutoReforge(CallbackInfo ci) {
        if (bluesclient$controller == null || bluesclient$autoButton == null) return;
        if (!BCConfig.AutoReforge.getBooleanValue()) bluesclient$controller.stop();
        bluesclient$controller.tick();
        bluesclient$autoButton.setMessage(Text.literal(bluesclient$controller.isRunning() ? "停止" : "自动"));
        bluesclient$autoButton.active = bluesclient$controller.isRunning() || bluesclient$controller.canStart();
    }
}
