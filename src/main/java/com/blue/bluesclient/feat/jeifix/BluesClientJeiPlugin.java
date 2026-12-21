package com.blue.bluesclient.feat.jeifix;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.util.Identifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;

@JeiPlugin
public final class BluesClientJeiPlugin implements IModPlugin {
    private EnchantedBookSearchFix searchFix;

    @Override
    public Identifier getPluginUid() {
        return Identifier.of("bluesclient", "jei_search_fix");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        if (!ModList.get().isLoaded("talents")) return;
        searchFix = new EnchantedBookSearchFix(runtime.getIngredientManager());
        MinecraftForge.EVENT_BUS.register(searchFix);
    }

    @Override
    public void onRuntimeUnavailable() {
        if (searchFix != null) {
            MinecraftForge.EVENT_BUS.unregister(searchFix);
            searchFix = null;
        }
    }
}
