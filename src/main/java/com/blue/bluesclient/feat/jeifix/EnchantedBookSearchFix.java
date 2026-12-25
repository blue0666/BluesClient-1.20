package com.blue.bluesclient.feat.jeifix;

import com.blue.bluesclient.config.BCConfig;
import com.seniors.talents.registry.RegistryCapabilities;
import com.seniors.talents.registry.RegistrySkills;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public final class EnchantedBookSearchFix {
    private final IIngredientManager ingredients;
    private ClientPlayerEntity lastPlayer;
    private boolean lastScholarEnabled;

    EnchantedBookSearchFix(IIngredientManager ingredients) {
        this.ingredients = ingredients;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (
                !BCConfig.JeiSearchFix.getBooleanValue() ||
                        client.world == null ||
                        client.player == null ||
                        RegistrySkills.SCHOLAR == null ||
                        !RegistrySkills.SCHOLAR.isPresent() ||
                        !client.player.isAlive() ||
                        !client.player.getCapability(RegistryCapabilities.APTITUDE).isPresent()) {
            lastPlayer = null;
            return;
        }

        // JEI 首次建立索引时，Talents 可能还没有同步玩家的学者技能。
        boolean scholarEnabled = RegistrySkills.SCHOLAR.get().isEnabled();
        if (lastPlayer == client.player && lastScholarEnabled == scholarEnabled) return;

        List<ItemStack> books = ingredients.getAllItemStacks().stream()
                .filter(stack -> stack.isOf(Items.ENCHANTED_BOOK))
                .toList();
        ingredients.refreshIngredientsAtRuntime(VanillaTypes.ITEM_STACK, books);
        lastPlayer = client.player;
        lastScholarEnabled = scholarEnabled;
    }
}
