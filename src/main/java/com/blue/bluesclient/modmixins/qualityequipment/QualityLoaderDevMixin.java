package com.blue.bluesclient.modmixins.qualityequipment;

import com.kettle.qualityequipment.data.QualityLoader;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = QualityLoader.class, remap = false)
public abstract class QualityLoaderDevMixin {
    //仅用于开发环境，因为Qualitytool的获取品质类型forName方法在Loom中不会被自动重定向，而找不到各种Minecraft的原版类
    @Redirect(
            method = "apply(Ljava/util/Map;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/Class;forName(Ljava/lang/String;)Ljava/lang/Class;",
                    remap = false
            ),
            remap = false
    )
    private Class<?> bluesclient$resolveItemClass(String className)
            throws ClassNotFoundException {

        return switch (className) {
            case "net.minecraft.world.item.ArmorItem" -> ArmorItem.class;
            case "net.minecraft.world.item.SwordItem" -> SwordItem.class;
            case "net.minecraft.world.item.DiggerItem" -> MiningToolItem.class;
            case "net.minecraft.world.item.ShieldItem" -> ShieldItem.class;
            case "net.minecraft.world.item.BowItem" -> BowItem.class;
            case "net.minecraft.world.item.CrossbowItem" -> CrossbowItem.class;
            default -> Class.forName(className);
        };
    }
}
