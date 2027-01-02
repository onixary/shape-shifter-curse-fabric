package net.onixary.shapeShifterCurseFabric.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

// 客户端配置 (仅客户端加载)
@Config(name = "shape-shifter-curse-client")
public class ClientConfig implements ConfigData {
    public ClientConfig() {}

    // Comment 不知道如何本地化
    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public boolean enableFormModelOnVanillaFirstPersonRender = true;  // 原版第一人称下启用形态模型渲染

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public boolean ignoreNoRenderArmPower = false;  // 忽略不渲染手臂的Power

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public int minBlinkIntervalTick = 60;

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public int maxBlinkIntervalTick = 140;

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public int blinkTick = 4;

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public boolean newStartBookForBiggerScreen = false;  // 菜单缩放至少为4

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public boolean enableChangeFPMConfig = true;  // 启用修改FPM配置

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public boolean disableUnlockCheckInFormColorSelectMenu = false;  // 禁用颜色选择菜单中的解锁检查

    @ConfigEntry.Category("General")
    @ConfigEntry.Gui.Tooltip
    public boolean fcs_use_v1_menu = false;  // 是否启用V1版本 那版由于Onixary说有点复杂 所以设计了标准版(V2) 我原本想扔拓展里 最后我决定加个专业版后缀放本体里

    @ConfigEntry.Category("Display")
    @ConfigEntry.Gui.Tooltip
    public boolean enableFeralFirstPersonItems = true;  // 优化 Feral 第一人称物品显示

    @ConfigEntry.Category("Tool")
    @ConfigEntry.Gui.Tooltip
    public boolean unlockAllFormInFormColorSelectMenu = false;  // 解锁颜色选择菜单中的所有形态

    @ConfigEntry.Category("Tool")
    @ConfigEntry.Gui.Tooltip
    public boolean clearFormUnlockRecordInFormColorSelectMenu = false;  // 清除颜色选择菜单中的解锁记录

    @ConfigEntry.Category("Integration")
    @ConfigEntry.Gui.Tooltip
    public boolean enableBetterCombatFix = true;  // 启用Better Combat Fix

    // @ConfigEntry.Category("Patron")
    // @Comment("Auto-download Patron authorization file. Default: true")
    // public boolean autoDownloadPatronAuthorizationFile = true;  // 自动下载赞助者授权文件

    // @ConfigEntry.Category("Patron")
    // @Comment("Custom player UUID (client-side only). Addresses mismatches between offline UUIDs and server-computed ones. Default: \"\" ")
    // public String customPlayerUUID = "";  // 仅供自动更新系统使用 实际使用哪个authFile由服务器决定

    // @ConfigEntry.Category("Patron")
    // @Comment("Patron Authorization Base URL (without the <UUID>.auth suffix). Default: \"https://raw.githubusercontent.com/onixary/ssc_patron/main/auth/\"")
    // public String patronAuthorizationUrlPath = "https://raw.githubusercontent.com/onixary/ssc_patron/main/auth/";  // 赞助者授权文件URL路径

    // 开发用
    // @ConfigEntry.Category("InDevelopment")

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int instinctBarPosType = 8;  // 本能条中间位置类型 (1-9)

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int instinctBarPosOffsetX = 100;  // 本能条中间 X 位置偏移量

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int instinctBarPosOffsetY = -9;  // 本能条中间 Y 位置偏移量

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int manaBarPosType = 8;  // 魔力条中间位置类型 (1-9)

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int manaBarPosOffsetX = 100;  // 魔力条中间 X 位置偏移量

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int manaBarPosOffsetY = -17;  // 魔力条中间 Y 位置偏移量

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int itemStorePowerPosType = 8;  // itemStorePower 中间位置类型 (1-9)

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int itemStorePowerPosOffsetX = -120;  // itemStorePower 中间 X 位置偏移量

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int itemStorePowerPosOffsetY = 1;  // itemStorePower 中间 Y 位置偏移量

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int magicGUIPosType = 8;

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int magicGUIPosOffsetX = -200;

    @ConfigEntry.Category("UI")
    @ConfigEntry.Gui.Tooltip
    public int magicGUIPosOffsetY = -35;
}
