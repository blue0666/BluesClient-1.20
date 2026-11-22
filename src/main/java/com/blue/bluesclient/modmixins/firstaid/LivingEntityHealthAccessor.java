package com.blue.bluesclient.modmixins.firstaid;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.TrackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityHealthAccessor {
    @Accessor("HEALTH")
    static TrackedData<Float> bluesclient$getHealthData() {
        throw new AssertionError();
    }
}
