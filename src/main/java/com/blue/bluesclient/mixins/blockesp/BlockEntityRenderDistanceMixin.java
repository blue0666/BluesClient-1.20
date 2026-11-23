package com.blue.bluesclient.mixins.blockesp;

import com.blue.bluesclient.feat.blockesp.ContainerGlowRenderer;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDistanceMixin {
    @Redirect(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/block/entity/BlockEntityRenderer;isInRenderDistance(Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/util/math/Vec3d;)Z"))
    private <T extends BlockEntity> boolean bluesclient$allowHighlightedBlockEntityOutline(
            BlockEntityRenderer<T> renderer, T blockEntity, Vec3d camera) {
        return renderer.isInRenderDistance(blockEntity, camera)
                || ContainerGlowRenderer.isMarkedWithinDistance(blockEntity, camera);
    }
}
