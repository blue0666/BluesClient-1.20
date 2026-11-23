package com.blue.bluesclient.feat.blockesp;

import com.blue.bluesclient.config.BCConfig;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ContainerGlowController {
    public record Highlight(float red, float green, float blue) {}
    private record Entry(Predicate<BlockEntity> predicate, Highlight color) {}
    private static final List<Entry> ENTRIES = new ArrayList<>();

    static {
        register(BCConfig.WitherSpawnerGlow, spawner("minecraft:wither"), new Highlight(1, 1, 0));
        register(BCConfig.GorgonSpawnerGlow, spawner("iceandfire:gorgon"), new Highlight(1, 0, 0));
        register(BCConfig.ElderGuardianSpawnerGlow, spawner("minecraft:elder_guardian"), new Highlight(1, 1, 0));
        register(BCConfig.ContainerGlow, ContainerGlowController::inList, new Highlight(1, 1, 1));
    }

    private ContainerGlowController() {}

    private static void register(ConfigBoolean config, Predicate<BlockEntity> predicate, Highlight color) {
        ENTRIES.add(new Entry(blockEntity -> config.getBooleanValue() && predicate.test(blockEntity), color));
    }

    public static Highlight getHighlight(BlockEntity blockEntity) {
        for (Entry entry : ENTRIES) {
            if (entry.predicate().test(blockEntity)) return entry.color();
        }
        return null;
    }

    public static boolean isActive() {
        return BCConfig.ContainerGlow.getBooleanValue() || BCConfig.WitherSpawnerGlow.getBooleanValue()
                || BCConfig.GorgonSpawnerGlow.getBooleanValue()
                || BCConfig.ElderGuardianSpawnerGlow.getBooleanValue();
    }

    private static boolean inList(BlockEntity blockEntity) {
        Identifier id = Registries.BLOCK.getId(blockEntity.getCachedState().getBlock());
        return BCConfig.ContainerGlowList.getStrings().stream()
                .map(String::trim).anyMatch(id.toString()::equals);
    }

    private static Predicate<BlockEntity> spawner(String entityKey) {
        return blockEntity -> {
            if (!(blockEntity instanceof MobSpawnerBlockEntity spawner)) return false;
            World world = spawner.getWorld();
            if (world == null) return false;
            Entity rendered = spawner.getLogic().getRenderedEntity(world, world.random, spawner.getPos());
            return rendered != null && entityKey.equals(Registries.ENTITY_TYPE.getId(rendered.getType()).toString());
        };
    }
}
