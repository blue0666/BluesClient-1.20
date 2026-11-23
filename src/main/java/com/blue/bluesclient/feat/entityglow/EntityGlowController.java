package com.blue.bluesclient.feat.entityglow;

import com.blue.bluesclient.config.BCConfig;
import com.kettle.simpledifficultyreforged.network.BlightCapability;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@SuppressWarnings("removal")
public final class EntityGlowController {
    private static final TagKey<EntityType<?>> BOSSES =
            TagKey.of(RegistryKeys.ENTITY_TYPE, new Identifier("forge", "bosses"));
    private static final List<Predicate<Entity>> ENTRIES = new ArrayList<>();

    static {
        register(BCConfig.DragonGlow, EntityGlowController::isDragon);
        register(BCConfig.PixieGlow, entity -> hasType(entity, "iceandfire:pixie"));
        register(BCConfig.BossGlow, EntityGlowController::isBoss);
        register(BCConfig.BlightGlow, "simple_difficulty", EntityGlowController::isBlight);
        ENTRIES.add(entity -> entity instanceof VillagerEntity villager
                && VillagerGlowSettings.shouldGlow(villager));
        register(BCConfig.EntityGlow, EntityGlowController::isInList);
    }

    private EntityGlowController() {}

    public static boolean shouldGlow(Entity entity) {
        return ENTRIES.stream().anyMatch(entry -> entry.test(entity));
    }

    private static void register(ConfigBoolean config, Predicate<Entity> predicate) {
        ENTRIES.add(entity -> config.getBooleanValue() && predicate.test(entity));
    }

    private static void register(ConfigBoolean config, String modId, Predicate<Entity> predicate) {
        ENTRIES.add(entity -> config.getBooleanValue() && ModList.get().isLoaded(modId)
                && predicate.test(entity));
    }

    private static boolean isDragon(Entity entity) {
        return hasType(entity, "iceandfire:firedragon")
                || hasType(entity, "iceandfire:icedragon")
                || hasType(entity, "iceandfire:lightningdragon");
    }

    private static boolean isBoss(Entity entity) {
        return entity instanceof EnderDragonEntity || entity instanceof WitherEntity
                || entity.getType().isIn(BOSSES);
    }

    private static boolean isBlight(Entity entity) {
        return entity instanceof LivingEntity living
                && living.getCapability(BlightCapability.INSTANCE)
                .map(cap -> cap.isBlight()).orElse(false);
    }

    private static boolean isInList(Entity entity) {
        String type = Registries.ENTITY_TYPE.getId(entity.getType()).toString();
        return BCConfig.EntityGlowList.getStrings().stream()
                .map(String::trim)
                .anyMatch(type::equals);
    }

    private static boolean hasType(Entity entity, String key) {
        Identifier type = Registries.ENTITY_TYPE.getId(entity.getType());
        return key.equals(type.toString());
    }
}
