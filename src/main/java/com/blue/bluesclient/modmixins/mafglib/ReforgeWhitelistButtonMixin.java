package com.blue.bluesclient.modmixins.mafglib;

import com.blue.bluesclient.config.BCConfig;
import com.blue.bluesclient.feat.autoreforge.gui.ReforgeWhitelistScreen;
import fi.dy.masa.malilib.config.IConfigStringList;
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
        if (config != BCConfig.ReforgeQualityWhitelist) return;
        MinecraftClient client = MinecraftClient.getInstance();
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        client.setScreen(new ReforgeWhitelistScreen(client.currentScreen));
        cir.setReturnValue(true);
    }

    @Inject(method = "updateDisplayString", at = @At("TAIL"), remap = false)
    private void bluesclient$showSelectedNames(CallbackInfo ci) {
        if (config != BCConfig.ReforgeQualityWhitelist) return;
        ButtonBase button = (ButtonBase) (Object) this;
        List<String> names = config.getStrings().stream()
                .map(I18n::translate)
                .map(name -> name.replaceAll("§[0-9a-fk-or]", ""))
                .toList();
        String label = "无";
        if (!names.isEmpty()) {
            StringBuilder summary = new StringBuilder();
            int shown = 0;
            for (String name : names) {
                if (shown == 3) break;
                String candidate = summary.isEmpty() ? name : summary + ";" + name;
                String suffix = shown + 1 < names.size() ? "..." : "";
                if (StringUtils.getStringWidth(candidate + suffix) > button.getWidth() - 10) break;
                summary = new StringBuilder(candidate);
                shown++;
            }
            label = summary.isEmpty() ? names.get(0) : summary.toString();
            if (shown < names.size()) label += "...";
        }
        button.setDisplayString(label);
    }
}
