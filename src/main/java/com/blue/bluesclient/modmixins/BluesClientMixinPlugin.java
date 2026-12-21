package com.blue.bluesclient.modmixins;

import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class BluesClientMixinPlugin implements IMixinConfigPlugin {

    private static final String DEV_MIXIN =
            "com.blue.bluesclient.modmixins.qualityequipment.QualityLoaderDevMixin";

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (DEV_MIXIN.equals(mixinClassName)) {
            return !FMLLoader.isProduction();
        }
        if (mixinClassName.startsWith("com.blue.bluesclient.modmixins.kubejs.")) {
            return FMLLoader.getLoadingModList().getModFileById("kubejs") != null
                    && FMLLoader.getLoadingModList().getModFileById("jei") != null;
        }
        if (mixinClassName.startsWith("com.blue.bluesclient.modmixins.xenon.")) {
            return FMLLoader.getLoadingModList().getModFileById("xenon") != null;
        }
        if (mixinClassName.startsWith("com.blue.bluesclient.modmixins.lycanitesmobs.")) {
            return FMLLoader.getLoadingModList().getModFileById("lycanitesmobs") != null;
        }
        if (mixinClassName.startsWith("com.blue.bluesclient.modmixins.forgottenitems.")) {
            return FMLLoader.getLoadingModList().getModFileById("forgottenitems") != null;
        }
        if (mixinClassName.startsWith("com.blue.bluesclient.modmixins.burnt.")) {
            return FMLLoader.getLoadingModList().getModFileById("burnt") != null;
        }
        if (mixinClassName.startsWith("com.blue.bluesclient.modmixins.extragore.")) {
            return FMLLoader.getLoadingModList().getModFileById("extragore") != null;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo
    ) {}

    @Override
    public void postApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo
    ) {}
}
