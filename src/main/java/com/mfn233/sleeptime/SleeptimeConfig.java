package com.mfn233.sleeptime;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * config/sleeptime.cfg —— 全部为客户端本地配置。
 */
public final class SleeptimeConfig {

    public static boolean enabled = true;
    /** 提醒时刻，24 小时制 "HH:MM"，默认 23:30 */
    public static String timeText = "23:30";
    public static boolean sound = true;
    /** false = 每天只提醒一次；true = 按间隔重复提醒 */
    public static boolean repeat = false;
    public static int repeatMinutes = 15;
    /** 留空表示使用内置多语言文本 */
    public static String message = "";
    public static boolean showInLog = false;

    public static int targetMinutes = 23 * 60 + 30;

    /**
     * 夜间窗口的结束时刻（分钟）。目标时刻在晚间时，只有"跨过午夜到这个时刻之前"
     * 才算作前一天的延续；超过它就正常等到下一个 23:30。
     * 默认 06:00 —— 之前写成 12:00，导致第二天整个上午都会重复提醒。
     */
    public static int nightEndHour = 6;
    public static int nightEndMinutes = 6 * 60;

    private SleeptimeConfig() {
    }

    public static void load(File file) {
        Configuration cfg = new Configuration(file);
        cfg.load();

        enabled = cfg.getBoolean("enabled", "general", true, "是否启用提醒");
        timeText = cfg.getString("time", "general", "23:30", "提醒时刻，24 小时制 HH:MM");
        sound = cfg.getBoolean("sound", "general", true, "提醒时播放一声轻音");

        repeat = cfg.getBoolean("repeat", "repeat", false,
                "false = 每天只提醒一次；true = 到点后每隔一段时间重复提醒");
        repeatMinutes = cfg.getInt("intervalMinutes", "repeat", 15, 1, 720,
                "重复提醒的间隔（分钟），仅在 repeat=true 时生效");

        message = cfg.getString("message", "message", "",
                "自定义提醒文本；留空则使用内置多语言文本。%time% 会替换成当前现实时间，支持 & 颜色代码");
        showInLog = cfg.getBoolean("showInLog", "message", false, "是否在游戏日志里记录提醒");

        targetMinutes = parseTime(timeText, 23 * 60 + 30);
        nightEndHour = cfg.getInt("nightEndHour", "general", 6, 0, 12,
                "夜间窗口结束小时（0-12）；只在目标时刻晚于 20:00 时生效。"
                        + "例如 6 = 次日 6 点后不再重复提醒");
        nightEndMinutes = nightEndHour * 60;

        if (cfg.hasChanged()) {
            cfg.save();
        }
    }

    public static int parseTime(String text, int fallback) {
        if (text == null) {
            return fallback;
        }
        String[] parts = text.trim().split(":");
        if (parts.length != 2) {
            return fallback;
        }
        try {
            int h = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) {
                return fallback;
            }
            return h * 60 + m;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static String formatTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }
}