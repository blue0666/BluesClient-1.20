package com.blue.bluesclient.feat.autoreforge;

import com.kettle.qualityequipment.client.ClientQuality;
import com.kettle.qualityequipment.events.ClientEvents;
import net.minecraft.client.resource.language.I18n;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class QualityCatalog {
    private QualityCatalog() {}

    public record Entry(String key, String displayName, int colorRank) {}

    public static List<Entry> current() {
        Map<Integer, ClientQuality> qualities = ClientEvents.CLIENT_QUALITIES;
        if (qualities == null) return List.of();
        return qualities.values().stream()
                .map(ClientQuality::getName)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .map(key -> {
                    String translated = I18n.translate(key);
                    return new Entry(key, translated, rank(translated));
                })
                .sorted(Comparator.comparingInt(Entry::colorRank)
                        .thenComparing(Entry::displayName)
                        .thenComparing(Entry::key))
                .toList();
    }

    private static int rank(String name) {
        if (name.length() < 2 || name.charAt(0) != '§') return 8;
        return switch (Character.toLowerCase(name.charAt(1))) {
            case 'd' -> 0; // purple
            case '6' -> 1; // gold
            case 'b' -> 2; // aqua
            case '9' -> 3; // blue
            case 'e' -> 4; // yellow
            case 'c' -> 5; // red
            case '8' -> 6; // gray
            case '4' -> 7; // dark red
            default -> 8;
        };
    }
}
