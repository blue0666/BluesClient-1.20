package com.blue.bluesclient.mixins.entityglow;

import com.blue.bluesclient.feat.entityglow.VillagerGlowSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class VillagerGlowColorMixin {
    @Inject(method = "getTeamColorValue", at = @At("RETURN"), cancellable = true)
    private void bluesclient$villagerGlowColor(CallbackInfoReturnable<Integer> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity.getWorld().isClient() && entity instanceof VillagerEntity villager
                && VillagerGlowSettings.shouldGlow(villager)) {
            cir.setReturnValue(VillagerGlowSettings.color(villager));
        }
    }
}
