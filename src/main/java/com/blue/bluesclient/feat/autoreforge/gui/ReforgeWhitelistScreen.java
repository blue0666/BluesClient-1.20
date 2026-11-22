package com.blue.bluesclient.feat.autoreforge.gui;

import com.blue.bluesclient.config.BCConfig;
import com.blue.bluesclient.config.BCConfigHandler;
import com.blue.bluesclient.feat.autoreforge.QualityCatalog;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.button.ConfigButtonBoolean;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.gui.widgets.WidgetSearchBar;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ReforgeWhitelistScreen extends GuiBase {
    private static final int ROW_HEIGHT = 22;
    private final List<QualityCatalog.Entry> entries;
    private List<QualityCatalog.Entry> visible = List.of();
    private String filter = "";
    private WidgetSearchBar searchBar;
    private int scroll;
    private int top;
    private int rows;

    public ReforgeWhitelistScreen(Screen parent) {
        this.entries = QualityCatalog.current();
        setTitle("重铸台：类别");
        setParent(parent);
    }

    @Override
    public void initGui() {
        super.initGui();
        top = 58;
        rows = Math.max(1, (height - top - 18) / ROW_HEIGHT);
        searchBar = addWidget(new WidgetSearchBar(
                10, 32, Math.min(width - 20, 250), 18,
                0, MaLiLibIcons.SEARCH, LeftRight.LEFT));
        refreshRows();
    }

    private void syncFilter() {
        String next = searchBar.getFilter();
        if (!next.equals(filter)) {
            filter = next;
            scroll = 0;
            refreshRows();
        }
    }

    @Override
    public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
        boolean handled = super.onMouseClicked(mouseX, mouseY, mouseButton);
        syncFilter();
        return handled;
    }

    @Override
    public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
        boolean handled = super.onKeyTyped(keyCode, scanCode, modifiers);
        syncFilter();
        return handled;
    }

    @Override
    public boolean onCharTyped(char chr, int modifiers) {
        boolean handled = super.onCharTyped(chr, modifiers);
        syncFilter();
        return handled;
    }

    private void refreshRows() {
        String query = filter.toLowerCase(Locale.ROOT);
        visible = entries.stream()
                .filter(entry -> entry.displayName().replaceAll("§[0-9a-fk-or]", "")
                        .toLowerCase(Locale.ROOT).contains(query)
                        || entry.key().toLowerCase(Locale.ROOT).contains(query))
                .toList();
        scroll = Math.min(scroll, Math.max(0, visible.size() - rows));
        clearButtons();
        int longestName = entries.stream()
                .mapToInt(entry -> textRenderer.getWidth(entry.displayName().replaceAll("§[0-9a-fk-or]", "")))
                .max().orElse(0);
        int buttonX = Math.min(12 + longestName + 16, width - 92);
        int buttonWidth = Math.max(80, Math.min(width - 12, 420) - buttonX);
        int count = Math.min(rows, visible.size() - scroll);
        for (int i = 0; i < count; i++) {
            QualityCatalog.Entry entry = visible.get(scroll + i);
            boolean selected = BCConfig.ReforgeQualityWhitelist.getStrings().contains(entry.key());
            ConfigBoolean state = new ConfigBoolean(entry.key(), selected, "");
            ConfigButtonBoolean button = new ConfigButtonBoolean(
                    buttonX, top + i * ROW_HEIGHT, buttonWidth, 20, state);
            addButton(button, (clicked, mouseButton) -> toggle(entry));
        }
    }

    private void toggle(QualityCatalog.Entry entry) {
        List<String> keys = new ArrayList<>(BCConfig.ReforgeQualityWhitelist.getStrings());
        if (!keys.remove(entry.key())) keys.add(entry.key());
        BCConfig.ReforgeQualityWhitelist.setStrings(keys);
        BCConfigHandler.INSTANCE.save();
        refreshRows();
    }

    @Override
    public boolean onMouseScrolled(int mouseX, int mouseY, double amount) {
        if (visible.size() <= rows) return super.onMouseScrolled(mouseX, mouseY, amount);
        int next = Math.max(0, Math.min(visible.size() - rows, scroll - (int) Math.signum(amount)));
        if (next != scroll) {
            scroll = next;
            refreshRows();
            return true;
        }
        return super.onMouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    protected void drawContents(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        super.drawContents(context, mouseX, mouseY, partialTicks);
        int count = Math.min(rows, visible.size() - scroll);
        for (int i = 0; i < count; i++) {
            QualityCatalog.Entry entry = visible.get(scroll + i);
            drawString(context, entry.displayName(), 12, top + i * ROW_HEIGHT + 5, 0xFFFFFF);
        }
    }
}
