package com.blue.bluesclient.modmixins.jlme;

import com.blue.bluesclient.feat.damagepipeline.DamageEventTrace;
import com.blue.bluesclient.feat.damagepipeline.DamageTrace;
import com.kettle.jlme.events.DamageHandlerEvents;
import com.kettle.pml.core.DamageControl;
import net.minecraft.enchantment.Enchantment;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** 两个调用点由 EnchantmentSources 在 postApply 中按实际计算表达式关联。 */
@Mixin(value = DamageHandlerEvents.class, remap = false)
public abstract class EnchantmentSourceMixin {
    @Unique
    private static int bluesclient$level(Object enchantment, int level, int key) {
        if (level > 0 && DamageTrace.active() && enchantment instanceof Enchantment effect) {
            DamageEventTrace.remember(key, effect, level);
        }
        return level;
    }

    @Unique
    private static void bluesclient$source(Object receiver, int key) {
        if (!DamageTrace.active()) return;
        String name = DamageEventTrace.enchantment(key);
        if (receiver instanceof DamageControl control && name != null) {
            DamageTrace.pml().nameNext(control, name);
        } else if (receiver instanceof LivingEvent event && DamageTrace.targets(event.getEntity())) {
            DamageEventTrace.written(event, name);
        }
    }
}
