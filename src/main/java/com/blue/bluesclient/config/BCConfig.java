package com.blue.bluesclient.config;

import com.blue.bluesclient.feat.autoreforge.ReforgeColorLevel;
import com.blue.bluesclient.feat.breakingcooldown.BreakingCooldownMode;
import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigInteger;
import fi.dy.masa.malilib.config.options.ConfigOptionList;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import net.minecraft.util.Formatting;

import java.util.List;

public final class BCConfig {
    private BCConfig() {
    }

    public static final ConfigBoolean AutoUnlock = new ConfigBoolean("自动开锁", false, "直接计算出锁的正确密码并瞬间打开");
    public static final ConfigBoolean AutoReforge = new ConfigBoolean("自动重铸", false, "颜色与类别是取或关系");
    public static final ConfigOptionList ReforgeColor = new ConfigOptionList("重铸台：颜色", ReforgeColorLevel.BLUE, "");
    public static final ConfigBoolean MoreToolTips = new ConfigBoolean("额外物品信息", true, "鼠标对准物品按下shift看到铁砧惩罚次数，冲突附魔等信息");
    public static final ConfigBoolean ToolTipScroller = new ConfigBoolean("物品信息滚动", true, "鼠标对准物品按下shift+滚轮上下拖动物品信息");
    public static final ConfigOptionList BreakingCooldown = new ConfigOptionList(
            "挖掘冷却模式", BreakingCooldownMode.NORMAL, "仅生存模式生效\n禁用：连续挖掘时取消冷却\n强制：秒挖方块后也有 5 tick 冷却");
    public static final ConfigBoolean AutoPickUp = new ConfigBoolean("自动拾取", false, "ItemPhysics");


    public static final ConfigStringList ReforgeQualityWhitelist = new ConfigStringList("重铸台：类别", ImmutableList.of(), "");
    public static final ConfigStringList EntityGlowList = new ConfigStringList(
            "实体高亮列表", ImmutableList.of("lycanitesmobs:banshee"),
            "填写格式为实体类型键名，例如 minecraft:creeper");
    public static final ConfigStringList VillagerGlowList = new ConfigStringList(
            "村民高亮列表", ImmutableList.of("librarian:true:GOLD", "cleric:true:BLUE"), "");
    public static final ConfigStringList ContainerGlowList = new ConfigStringList(
            "容器高亮列表", ImmutableList.of("minecraft:chest"), "填写方块键名，例如 minecraft:chest");

    public static final ConfigHotkey OPEN_WINDOW = new ConfigHotkey(
            "打开菜单",
            "B,C",
            "打开 BluesClient 设置菜单",
            "打开 BluesClient 设置菜单"
    );
    public static final ConfigHotkey TOGGLE_ENTITY_GLOW = new ConfigHotkey(
            "切换实体高亮列表", "", "切换实体高亮列表总开关");
    public static final ConfigHotkey TOGGLE_CONTAINER_GLOW = new ConfigHotkey(
            "切换容器高亮列表", "", "切换容器高亮列表总开关");

    public static final ConfigBoolean EntityGlow = new ConfigBoolean(
            "实体高亮", false, "客户端透视高亮实体");
    public static final ConfigBoolean DragonGlow = new ConfigBoolean("龙高亮（IAF）", false, "");
    public static final ConfigBoolean PixieGlow = new ConfigBoolean("精灵高亮（IAF）", false, "");
    public static final ConfigBoolean BossGlow = new ConfigBoolean("boss高亮", false, "恐怖生物高亮不兼容光影，原因未知");
    public static final ConfigBoolean BlightGlow = new ConfigBoolean("紫火怪高亮", false, "SimpleDifficultyReforged");
    public static final ConfigBoolean GoldenBookwyrmGlow = new ConfigBoolean("金书卷龙高亮", false, "");
    public static final ConfigBoolean VillagerGlow = new ConfigBoolean("村民高亮", false, "");
    public static final ConfigBoolean VillagerPoiGlow = new ConfigBoolean("村民POI高亮", false, "POI（兴趣点）实际上就是村民工作方块的存储格式");
    public static final ConfigBoolean ContainerGlow = new ConfigBoolean("容器高亮", false, "客户端透视高亮特定容器，只能透视容器，不能透视方块");
    public static final ConfigBoolean ContainerGlowSkipOpened = new ConfigBoolean("容器高亮取消已开", false, "已经打开过的容器就自动取消高亮");
    public static final ConfigInteger ContainerGlowDistance = new ConfigInteger(
            "容器高亮距离", 64, 16, 256, "");
    public static final ConfigBoolean WitherSpawnerGlow = new ConfigBoolean("凋零刷怪笼警告", false, "");
    public static final ConfigBoolean GorgonSpawnerGlow = new ConfigBoolean("蛇发女妖刷怪笼警告", false, "");
    public static final ConfigBoolean ElderGuardianSpawnerGlow = new ConfigBoolean("远古守卫者刷怪笼警告", false, "");

    public static final ConfigBoolean DisableReducedDebugInfo = new ConfigBoolean("禁用简化调试信息", false, "禁用简化F3坐标，碰撞箱，区块边界查看等");
    public static final ConfigBoolean RuneFunction = new ConfigBoolean("符文功能", false, "Forgotten Items");
    public static final ConfigBoolean JeiSearchFix = new ConfigBoolean("JEI附魔书搜索修复", true, "学识Mod没有正确的处理JEI的附魔书搜索问题\n退出重进存档方可生效");
    public static final ConfigBoolean NoGore = new ConfigBoolean("禁用受击血液效果", false, "Extra Gore");
    public static final ConfigBoolean NoBurntBasic = new ConfigBoolean(Formatting.GOLD + "禁用燃烧扩散" + Formatting.RESET, false, "野火Mod对帧数有灾难性影响，直接禁用\n§e仅单人游戏中生效§r");

    public static final ConfigBoolean DamageDisplayHurt = new ConfigBoolean(Formatting.GOLD + "伤害调试：受击" + Formatting.RESET, false,
            "原始伤害：LivingHurtEvent/HIGHEST\n结算伤害：FirstAidLivingDamageEvent/LOWEST（特化兼容医疗护理）\n§e仅单人游戏中生效§r");
    public static final ConfigBoolean DamageDisplayAttack = new ConfigBoolean(Formatting.GOLD + "伤害调试：攻击" + Formatting.RESET, false,
            "原始伤害：LivingHurtEvent进入管线前\n结算伤害：LivingDamageEvent管线结束后\n§e仅单人游戏中生效§r");
    public static final ConfigBoolean DamageDisplayPipeline = new ConfigBoolean(Formatting.GOLD + "伤害调试：管线" + Formatting.RESET, false,
            "逐步显示攻击非玩家生物时的伤害加成、减免和结算过程\n§e仅单人游戏中生效§r");
    public static final ConfigBoolean DangerTracker = new ConfigBoolean(Formatting.GOLD + "危险伤害警报器" + Formatting.RESET, false,
            "实时打印结算于玩家身上的超过15点的伤害警报，搬运自1.12:ViralTracker");

    public static final List<IConfigBase> FEATURES =
            List.of(
                    AutoUnlock,
                    AutoReforge,
                    ReforgeColor,
                    MoreToolTips,
                    ToolTipScroller,
                    BreakingCooldown,
                    AutoPickUp
            );

    public static final List<IConfigBase> LISTS =
            List.of(
                    ReforgeQualityWhitelist,
                    EntityGlowList,
                    VillagerGlowList,
                    ContainerGlowList);

    public static final List<IConfigBase> GLOW = List.of(
            EntityGlow, DragonGlow, PixieGlow, BossGlow, BlightGlow, GoldenBookwyrmGlow, VillagerGlow, VillagerPoiGlow,
            ContainerGlow, ContainerGlowSkipOpened,
            ContainerGlowDistance,
            WitherSpawnerGlow, GorgonSpawnerGlow, ElderGuardianSpawnerGlow
    );

    public static final List<ConfigHotkey> HOTKEYS =
            List.of(
                    OPEN_WINDOW,
                    TOGGLE_ENTITY_GLOW,
                    TOGGLE_CONTAINER_GLOW
            );

    public static final List<IConfigBase> MISC =
            List.of(
                    DisableReducedDebugInfo,
                    RuneFunction,
                    JeiSearchFix,
                    NoGore,
                    NoBurntBasic
            );

    public static final List<IConfigBase> DEBUG =
            List.of(
                    DamageDisplayHurt,
                    DamageDisplayAttack,
                    DamageDisplayPipeline,
                    DangerTracker
            );
}
