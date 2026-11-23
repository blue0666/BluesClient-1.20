package com.blue.bluesclient.modmixins.mafglib;

import com.blue.bluesclient.config.BCConfig;
import com.blue.bluesclient.feat.autoreforge.gui.ReforgeWhitelistScreen;
import com.blue.bluesclient.feat.entityglow.gui.VillagerGlowScreen;
import fi.dy.masa.malilib.config.IConfigStringList;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ConfigButtonStringList;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = ConfigButtonStringList.class, remap = false)
public abstract class ReforgeWhitelistButtonMixin {
    @Shadow @Final private IConfigStringList config;

    @Inject(method = "onMouseClickedImpl", at = @At("HEAD"), cancellable = true, remap = false)
    private void bluesclient$openWhitelist(int mouseX, int mouseY, int mouseButton,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (config == BCConfig.VillagerGlowList) {
            MinecraftClient client = MinecraftClient.getInstance();
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            client.setScreen(new VillagerGlowScreen(client.currentScreen));
            cir.setReturnValue(true);
            return;
        }
        if (config != BCConfig.ReforgeQualityWhitelist) return;
        MinecraftClient client = MinecraftClient.getInstance();
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        client.setScreen(new ReforgeWhitelistScreen(client.currentScreen));
        cir.setReturnValue(true);
    }

    @Inject(method = "updateDisplayString", at = @At("TAIL"), remap = false)
    private void bluesclient$villagerSummary(CallbackInfo ci) {
        if (config != BCConfig.VillagerGlowList) return;
        long selected = config.getStrings().stream().filter(row -> row.contains(":true:")).count();
        ((ButtonBase) (Object) this).setDisplayString(selected == 0 ? "无" : selected + " 个职业");
    }

}
