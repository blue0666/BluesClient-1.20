package com.blue.bluesclient.feat.entityglow.gui;

import com.blue.bluesclient.feat.entityglow.VillagerGlowSettings;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigOptionList;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.button.ConfigButtonBoolean;
import fi.dy.masa.malilib.gui.button.ConfigButtonOptionList;
import fi.dy.masa.malilib.gui.widgets.WidgetSearchBar;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.registry.Registries;
import net.minecraft.util.Formatting;
import net.minecraft.village.VillagerProfession;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class VillagerGlowScreen extends GuiBase {
    private static final int ROW_HEIGHT = 22;
    private final List<VillagerProfession> professions = new ArrayList<>();
    private List<VillagerProfession> visible = List.of();
    private WidgetSearchBar searchBar;
    private String filter = "";
    private int scroll;
    private int top;
    private int rows;

    public VillagerGlowScreen(Screen parent) {
        setTitle("村民高亮列表");
        setParent(parent);
        Registries.VILLAGER_PROFESSION.stream()
                .filter(profession -> Registries.VILLAGER_PROFESSION.getId(profession).getNamespace().equals("minecraft"))
                .sorted(Comparator.comparingInt(VillagerGlowScreen::priority)
                        .thenComparing(VillagerGlowSettings::key))
                .forEach(professions::add);
    }

    private static int priority(VillagerProfession profession) {
        return switch (VillagerGlowSettings.key(profession)) {
            case "librarian" -> 0;
            case "cleric" -> 1;
            default -> 2;
        };
    }

    private static String name(VillagerProfession profession) {
        String key = "entity.minecraft.villager." + VillagerGlowSettings.key(profession);
        return I18n.translate(key);
    }

    @Override public void initGui() {
        super.initGui();
        top = 58;
        rows = Math.max(1, (height - top - 18) / ROW_HEIGHT);
        searchBar = addWidget(new WidgetSearchBar(10, 32, Math.min(width - 20, 250), 18,
                0, MaLiLibIcons.SEARCH, LeftRight.LEFT));
        refresh();
    }

    private void syncFilter() {
        String next = searchBar.getFilter();
        if (!next.equals(filter)) { filter = next; scroll = 0; refresh(); }
    }

    @Override public boolean onMouseClicked(int x, int y, int button) {
        boolean handled = super.onMouseClicked(x, y, button);
        syncFilter();
        return handled;
    }

    @Override public boolean onKeyTyped(int key, int scan, int modifiers) {
        boolean handled = super.onKeyTyped(key, scan, modifiers);
        syncFilter();
        return handled;
    }

    @Override public boolean onCharTyped(char chr, int modifiers) {
        boolean handled = super.onCharTyped(chr, modifiers);
        syncFilter();
        return handled;
    }

    private void refresh() {
        String query = filter.toLowerCase(Locale.ROOT);
        visible = professions.stream().filter(profession ->
                name(profession).toLowerCase(Locale.ROOT).contains(query)
                || VillagerGlowSettings.key(profession).contains(query)).toList();
        scroll = Math.min(scroll, Math.max(0, visible.size() - rows));
        clearButtons();
        int longest = professions.stream().mapToInt(profession -> textRenderer.getWidth(name(profession)))
                .max().orElse(0);
        int booleanX = Math.min(12 + longest + 16, width - 165);
        int colorX = booleanX + 86;
        int colorWidth = Math.max(70, Math.min(120, width - colorX - 12));
        int count = Math.min(rows, visible.size() - scroll);
        for (int i = 0; i < count; i++) {
            VillagerProfession profession = visible.get(scroll + i);
            VillagerGlowSettings.Setting setting = VillagerGlowSettings.get(profession);
            int y = top + i * ROW_HEIGHT;
            ConfigBoolean enabled = new ConfigBoolean(VillagerGlowSettings.key(profession), setting.enabled(), "");
            addButton(new ConfigButtonBoolean(booleanX, y, 80, 20, enabled), (button, mouseButton) -> {
                VillagerGlowSettings.set(profession, !setting.enabled(), setting.color());
                refresh();
            });
            ConfigOptionList color = new ConfigOptionList(VillagerGlowSettings.key(profession), setting.color(), "");
            ConfigButtonOptionList colorButton = new ConfigButtonOptionList(colorX, y, colorWidth, 20, color);
            colorButton.setDisplayString(setting.color().formatting() + setting.color().name());
            addButton(colorButton, (button, mouseButton) -> {
                VillagerGlowSettings.Color selected = (VillagerGlowSettings.Color) color.getOptionListValue();
                VillagerGlowSettings.set(profession, setting.enabled(), selected);
                refresh();
            });
        }
    }

    @Override public boolean onMouseScrolled(int x, int y, double amount) {
        if (visible.size() <= rows) return super.onMouseScrolled(x, y, amount);
        int next = Math.max(0, Math.min(visible.size() - rows, scroll - (int) Math.signum(amount)));
        if (next != scroll) { scroll = next; refresh(); return true; }
        return super.onMouseScrolled(x, y, amount);
    }

    @Override protected void drawContents(DrawContext context, int x, int y, float delta) {
        super.drawContents(context, x, y, delta);
        int count = Math.min(rows, visible.size() - scroll);
        for (int i = 0; i < count; i++) {
            drawString(context, name(visible.get(scroll + i)), 12, top + i * ROW_HEIGHT + 5, 0xFFFFFF);
        }
    }
}
