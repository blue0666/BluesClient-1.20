package com.blue.bluesclient.config.gui;

import com.blue.bluesclient.config.BCConfig;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;

public final class BCConfigScreen extends GuiConfigsBase {
    public BCConfigScreen(Screen parent) {
        super(10, 50, "bluesclient", parent, "BluesClient 设置");
    }

    private enum Tab {
        FEATURES("功能"),
        LISTS("列表"),
        HOTKEYS("快捷键"),
        GLOW("高亮"),
        MISC("杂项"),
        DEBUG("调试");

        final String title;

        Tab(String title) {
            this.title = title;
        }
    }

    private static Tab currentTab = Tab.FEATURES;

    @Override
    public void initGui() {
        super.initGui();
        clearOptions();

        int x = 10;
        for (Tab tab : Tab.values()) {
            ButtonGeneric button =
                    new ButtonGeneric(x, 26, -1, 20, tab.title);
            button.setEnabled(tab != currentTab);

            addButton(button, (clickedButton, mouseButton) -> {
                currentTab = tab;
                reCreateListWidget();
                getListWidget().resetScrollbarPosition();
                initGui();
            });

            x += button.getWidth() + 2;
        }
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs() {
        List<? extends IConfigBase> configs = switch (currentTab) {
            case FEATURES -> BCConfig.FEATURES;
            case LISTS -> BCConfig.LISTS;
            case HOTKEYS -> BCConfig.HOTKEYS;
            case GLOW -> BCConfig.GLOW;
            case MISC -> BCConfig.MISC;
            case DEBUG -> BCConfig.DEBUG;
        };
        return ConfigOptionWrapper.createFor(configs);
    }

}
