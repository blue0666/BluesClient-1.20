package com.blue.bluesclient.modmixins.burnt;

import com.blue.bluesclient.feat.burnt.BurntProtectionHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.pixelbank.burnt.init.BurntModBlocks;
import net.pixelbank.burnt.procedures.SmolderingCaveVinesPlantUpdateTickProcedure;
import net.pixelbank.burnt.util.BurntBlockUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SmolderingCaveVinesPlantUpdateTickProcedure.class, remap = false)
public abstract class SmolderingCaveVinesPlantMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void bluesclient$stopVineSpread(WorldAccess world, double x, double y, double z, CallbackInfo ci) {
        if (!BurntProtectionHandler.isDisabled()) return;

        // 只有阴燃的藤蔓茎跳过了 BurntProtection，按模组的灭火方式转为焦藤。
        BlockPos pos = BlockPos.ofFloored(x, y, z);
        BlockState state = world.getBlockState(pos);
        if (state.isOf(BurntModBlocks.SMOLDERING_CAVE_VINES_PLANT)) {
            BlockState burnt = BurntModBlocks.BURNT_CAVE_VINES_PLANT.getDefaultState();
            world.setBlockState(pos, BurntBlockUtil.copyProperties(state, burnt), Block.NOTIFY_ALL);
        }
        ci.cancel();
    }
}
