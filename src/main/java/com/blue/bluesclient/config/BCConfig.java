package com.blue.bluesclient.config;

import com.blue.bluesclient.feat.autoreforge.ReforgeColorLevel;
import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigOptionList;
import fi.dy.masa.malilib.config.options.ConfigStringList;

import java.util.List;

public final class BCConfig {
    private BCConfig() {
    }

    public static final ConfigBoolean AutoUnlock = new ConfigBoolean("超级自动开锁", false, "直接计算出锁的正确密码并瞬间打开");
    public static final ConfigBoolean MoreToolTips = new ConfigBoolean("额外物品信息",true,"鼠标对准物品按下shift看到铁砧惩罚次数，冲突附魔等信息");
    public static final ConfigBoolean ToolTipScroller = new ConfigBoolean("物品信息滚动",true,"鼠标对准物品按下shift+滚轮上下拖动物品信息");
    public static final ConfigBoolean AutoReforge = new ConfigBoolean("自动重铸", false, "颜色与类别是取或关系");
    public static final ConfigOptionList ReforgeColor = new ConfigOptionList(
            "重铸台：颜色", ReforgeColorLevel.BLUE,
            "");
    public static final ConfigStringList ReforgeQualityWhitelist = new ConfigStringList(
            "重铸台：类别", ImmutableList.of(),
            "");



    public static final ConfigHotkey OPEN_WINDOW = new ConfigHotkey(
                    "打开菜单",
                    "B,C",
                    "打开 BluesClient 设置菜单",
                    "打开 BluesClient 设置菜单"
            );

    public static final ConfigBoolean DamageDisplayHurt = new ConfigBoolean("伤害调试：受击",false,
            "原始伤害：LivingHurtEvent/HIGHEST\n结算伤害：FirstAidLivingDamageEvent/LOWEST（特化兼容医疗护理）");
    public static final ConfigBoolean DamageDisplayAttack = new ConfigBoolean("伤害调试：攻击",false,
            "原始伤害：LivingHurtEvent进入管线前\n结算伤害：LivingDamageEvent管线结束后");

    public static final List<IConfigBase> FEATURES =
            List.of(
                    AutoUnlock,
                    MoreToolTips,
                    ToolTipScroller,
                    AutoReforge,
                    ReforgeColor
            );

    public static final List<IConfigBase> LISTS =
            List.of(ReforgeQualityWhitelist);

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
