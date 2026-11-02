package com.blue.bluesclient.config;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigHotkey;

import java.util.List;

public final class BCConfig {
    private BCConfig() {
    }

    public static final ConfigBoolean AutoUnlock = new ConfigBoolean("超级自动开锁", false, "直接计算出锁的正确密码并瞬间打开");
    public static final ConfigBoolean MoreToolTips = new ConfigBoolean("额外物品信息",true,"鼠标对准物品按下shift看到铁砧惩罚次数，冲突附魔等信息");
    public static final ConfigBoolean ToolTipScroller = new ConfigBoolean("物品信息滚动",true,"鼠标对准物品按下shift+滚轮上下拖动物品信息");



    public static final ConfigHotkey OPEN_WINDOW = new ConfigHotkey(
                    "打开菜单",
                    "B,C",
                    "打开 BluesClient 设置菜单",
                    "打开 BluesClient 设置菜单"
            );

    public static final ConfigBoolean DamageDisplayHurt = new ConfigBoolean("伤害调试：受击",false,"");
    public static final ConfigBoolean DamageDisplayAttack = new ConfigBoolean("伤害调试：攻击",false,"");

    public static final List<IConfigBase> FEATURES =
            List.of(
                    AutoUnlock,
                    MoreToolTips,
                    ToolTipScroller
            );

    public static final List<IConfigBase> LISTS =
            List.of();

    public static final List<ConfigHotkey> HOTKEYS =
            List.of(OPEN_WINDOW);

    public static final List<IConfigBase> MISC =
            List.of();

    public static final List<IConfigBase> DEBUG =
            List.of(
                    DamageDisplayHurt,
                    DamageDisplayAttack
                    );
}