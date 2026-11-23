package com.blue.bluesclient.feat.blockesp;

import com.blue.bluesclient.config.BCConfig;
import com.blue.bluesclient.feat.entityglow.VillagerGlowSettings;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.poi.PointOfInterestType;
import net.minecraft.world.poi.PointOfInterestTypes;
import net.minecraft.village.VillagerProfession;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public final class VillagerPoiGlowController {
    public record Workstation(Predicate<RegistryEntry<PointOfInterestType>> matches,
                              ContainerGlowController.Highlight color) {}
    private VillagerPoiGlowController() {}

    public static boolean isActive() {
        return BCConfig.VillagerGlow.getBooleanValue() && BCConfig.VillagerPoiGlow.getBooleanValue();
    }

    public static List<Workstation> enabledWorkstations() {
        if (!isActive()) return List.of();
        return Registries.VILLAGER_PROFESSION.stream()
                .filter(profession -> "minecraft".equals(
                        Registries.VILLAGER_PROFESSION.getId(profession).getNamespace()))
                .filter(profession -> VillagerGlowSettings.get(profession).enabled())
                .map(VillagerPoiGlowController::workstation)
                .toList();
    }

    private static Workstation workstation(VillagerProfession profession) {
        int rgb = VillagerGlowSettings.get(profession).color().rgb();
        return new Workstation(profession.heldWorkstation(),
                new ContainerGlowController.Highlight(
                        ((rgb >> 16) & 255) / 255.0F,
                        ((rgb >> 8) & 255) / 255.0F,
                        (rgb & 255) / 255.0F));
    }

    public static ContainerGlowController.Highlight colorFor(BlockState state, List<Workstation> enabled) {
        Optional<RegistryEntry<PointOfInterestType>> poi = PointOfInterestTypes.getTypeForState(state);
        if (poi.isEmpty()) return null;
        for (Workstation workstation : enabled) {
            if (workstation.matches().test(poi.get())) return workstation.color();
        }
        return null;
    }
}
