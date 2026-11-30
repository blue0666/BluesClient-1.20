package com.blue.bluesclient.feat.tooltip;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class MoreToolTips {
    private MoreToolTips() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!BCConfig.MoreToolTips.getBooleanValue()) return;
        if (!Screen.hasShiftDown()) return;

        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        int penalty = stack.getRepairCost();
        if (penalty > 0) {
            int operations = 0;
            int value = penalty;
            while (value > 0) {
                value = (value - 1) / 2;
                operations++;
            }
            event.getToolTip().add(
                    Text.literal("铁砧惩罚:" + penalty + "级(" + operations + "次操作)")
                            .formatted(Formatting.GRAY)
            );
        }

        if (!stack.isOf(Items.ENCHANTED_BOOK)) return;

        Map<Enchantment, Integer> enchantments = EnchantmentHelper.get(stack);

        int cost = 0;
        for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
            int costPerLevel = switch (entry.getKey().getRarity()) {
                case COMMON, UNCOMMON -> 1;
                case RARE -> 2;
                case VERY_RARE -> 4;
            };
            cost += costPerLevel * entry.getValue();
        }
        event.getToolTip().add(Text.literal("附魔成本: " + cost + "级"));

        if (enchantments.size() != 1) return;

        Enchantment selected = enchantments.keySet().iterator().next();
        List<String> conflicts = Registries.ENCHANTMENT.stream()
                .filter(other -> other != selected)
                .filter(other -> !selected.canCombine(other))
                .map(other -> Text.translatable(other.getTranslationKey()).getString())
                .collect(Collectors.toList());

        if (!conflicts.isEmpty()) {
            event.getToolTip().add(
                    Text.literal("冲突附魔:" + String.join(",", conflicts))
                            .formatted(Formatting.GRAY)
            );
        }
    }
}
