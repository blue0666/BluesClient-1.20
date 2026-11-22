package com.blue.bluesclient.feat.autoreforge;

import com.blue.bluesclient.config.BCConfig;
import com.kettle.qualityequipment.client.ClientQuality;
import com.kettle.qualityequipment.events.ClientEvents;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.util.Map;

public final class ReforgeTargetMatcher {
    private ReforgeTargetMatcher() {}

    public static ClientQuality getQuality(ItemStack stack) {
        if (stack.isEmpty()) return null;
        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains("tool_quality")) return null;
        Map<Integer, ClientQuality> qualities = ClientEvents.CLIENT_QUALITIES;
        return qualities == null ? null : qualities.get(nbt.getInt("tool_quality"));
    }

    public static boolean matches(ItemStack stack) {
        ClientQuality quality = getQuality(stack);
        if (quality == null) return false;

        String key = quality.getName();
        if (BCConfig.ReforgeQualityWhitelist.getStrings().contains(key)) return true;

        String displayName = I18n.translate(key);
        if (displayName.length() < 2 || displayName.charAt(0) != '§') return false;
        ReforgeColorLevel level = (ReforgeColorLevel) BCConfig.ReforgeColor.getOptionListValue();
        return level.acceptsColorCode(displayName.charAt(1));
    }
}
