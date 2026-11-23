package com.blue.bluesclient.feat.blockesp;

import com.blue.bluesclient.config.BCConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockRenderType;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = "bluesclient", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ContainerGlowRenderer {
    private record Mark(BlockPos pos, ContainerGlowController.Highlight color, boolean blockEntity) {}
    private static final List<Mark> MARKS = new ArrayList<>();
    private static boolean modelOutlinesSubmitted;
    private ContainerGlowRenderer() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null
                || (!ContainerGlowController.isActive() && !VillagerPoiGlowController.isActive())) {
            MARKS.clear();
            return;
        }
        MARKS.clear();
        modelOutlinesSubmitted = false;
        ClientWorld world = client.world;
        BlockPos origin = client.player.getBlockPos();
        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;
        int range = BCConfig.ContainerGlowDistance.getIntegerValue();
        int rangeSq = range * range;
        int chunkRadius = (range + 15) / 16;
        List<VillagerPoiGlowController.Workstation> workstations =
                VillagerPoiGlowController.enabledWorkstations();
        for (int x = chunkX - chunkRadius; x <= chunkX + chunkRadius; x++) {
            for (int z = chunkZ - chunkRadius; z <= chunkZ + chunkRadius; z++) {
                if (!world.isChunkLoaded(x, z)) continue;
                WorldChunk chunk = world.getChunk(x, z);
                if (ContainerGlowController.isActive()) {
                    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        BlockPos pos = blockEntity.getPos();
                        if (pos.getSquaredDistance(origin) > rangeSq) continue;
                        ContainerGlowController.Highlight color = ContainerGlowController.getHighlight(blockEntity);
                        if (color != null && !OpenedContainerHandler.shouldHide(pos, color)) {
                            MARKS.add(new Mark(pos.toImmutable(), color, true));
                        }
                    }
                }
                if (!workstations.isEmpty()) scanWorkstations(chunk, origin, rangeSq, workstations);
            }
        }
    }

    private static void scanWorkstations(WorldChunk chunk, BlockPos origin, int rangeSq,
                                         List<VillagerPoiGlowController.Workstation> workstations) {
        ChunkSection[] sections = chunk.getSectionArray();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            ChunkSection section = sections[sectionIndex];
            if (section == null || !section.hasAny(state ->
                    VillagerPoiGlowController.colorFor(state, workstations) != null)) continue;
            int baseY = chunk.sectionIndexToCoord(sectionIndex) << 4;
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        ContainerGlowController.Highlight color =
                                VillagerPoiGlowController.colorFor(state, workstations);
                        if (color == null) continue;
                        mutable.set(chunk.getPos().getStartX() + x, baseY + y,
                                chunk.getPos().getStartZ() + z);
                        if (mutable.getSquaredDistance(origin) <= rangeSq) {
                            MARKS.add(new Mark(mutable.toImmutable(), color, false));
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            submitModelOutlines(event);
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || MARKS.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || (!ContainerGlowController.isActive()
                && !VillagerPoiGlowController.isActive())) return;
        Vec3d camera = event.getCamera().getPos();
        RenderSystem.getModelViewStack().push();
        RenderSystem.getModelViewStack().multiplyPositionMatrix(
                event.getPoseStack().peek().getPositionMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.lineWidth(3.0F);
        BufferBuilder vertices = Tessellator.getInstance().getBuffer();
        vertices.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
        MatrixStack geometry = new MatrixStack();
        for (Mark mark : MARKS) {
            if (modelOutlinesSubmitted && canRenderModel(mark, client)) continue;
            if (mark.blockEntity() && client.world.getBlockEntity(mark.pos()) == null) continue;
            ContainerGlowController.Highlight color = mark.color();
            var state = client.world.getBlockState(mark.pos());
            var outline = state.getOutlineShape(client.world, mark.pos());
            if (outline.isEmpty()) continue;
            Box box = outline.getBoundingBox().offset(mark.pos()).expand(0.002);
            WorldRenderer.drawBox(geometry, vertices,
                    box.offset(-camera.x, -camera.y, -camera.z),
                    color.red(), color.green(), color.blue(),
                    1.0F);
        }
        BufferRenderer.drawWithGlobalProgram(vertices.end());
        RenderSystem.lineWidth(1.0F);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.getModelViewStack().pop();
        RenderSystem.applyModelViewMatrix();
    }

    public static boolean hasModelOutlines() {
        return modelOutlinesSubmitted;
    }

    public static boolean isMarkedWithinDistance(BlockEntity blockEntity, Vec3d camera) {
        int range = BCConfig.ContainerGlowDistance.getIntegerValue();
        if (Vec3d.ofCenter(blockEntity.getPos()).squaredDistanceTo(camera) > (double) range * range) return false;
        return MARKS.stream().anyMatch(mark -> mark.blockEntity() && mark.pos().equals(blockEntity.getPos()));
    }

    private static boolean canRenderModel(Mark mark, MinecraftClient client) {
        if (client.world == null) return false;
        BlockState state = client.world.getBlockState(mark.pos());
        return state.getRenderType() == BlockRenderType.MODEL
                || state.getRenderType() == BlockRenderType.ENTITYBLOCK_ANIMATED
                && client.world.getBlockEntity(mark.pos()) != null;
    }

    private static void submitModelOutlines(RenderLevelStageEvent event) {
        MinecraftClient client = MinecraftClient.getInstance();
        modelOutlinesSubmitted = false;
        if (client.world == null || MARKS.isEmpty() || !client.worldRenderer.canDrawEntityOutlines()) return;
        OutlineVertexConsumerProvider outline = client.getBufferBuilders().getOutlineVertexConsumers();
        VertexConsumerProvider outlineOnly = layer -> outline.getBuffer(
                layer.getAffectedOutline().orElseGet(() ->
                        RenderLayer.getOutline(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)));
        Vec3d camera = event.getCamera().getPos();
        MatrixStack matrices = event.getPoseStack();
        for (Mark mark : MARKS) {
            if (!canRenderModel(mark, client)) continue;
            BlockState state = client.world.getBlockState(mark.pos());
            outline.setColor((int) (mark.color().red() * 255),
                    (int) (mark.color().green() * 255),
                    (int) (mark.color().blue() * 255), 255);
            matrices.push();
            matrices.translate(mark.pos().getX() - camera.x,
                    mark.pos().getY() - camera.y, mark.pos().getZ() - camera.z);
            if (state.getRenderType() == BlockRenderType.MODEL) {
                client.getBlockRenderManager().renderBlockAsEntity(state, matrices,
                        outlineOnly, 0xF000F0, OverlayTexture.DEFAULT_UV);
            } else {
                client.getBlockEntityRenderDispatcher().render(
                        client.world.getBlockEntity(mark.pos()), event.getPartialTick(), matrices, outlineOnly);
            }
            matrices.pop();
            modelOutlinesSubmitted = true;
        }
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ClientWorld) {
            MARKS.clear();
            OpenedContainerHandler.clear();
        }
    }
}
