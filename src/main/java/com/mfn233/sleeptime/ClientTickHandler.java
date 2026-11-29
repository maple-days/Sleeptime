package com.mfn233.sleeptime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 每秒读一次本机时钟（不依赖服务器时间），到点后在本机发提示。
 */
public final class ClientTickHandler {

    /** 已提醒过的"周期日" */
    private static LocalDate lastCycle = null;
    /** 上次提醒的 epoch 分钟，用于重复提醒 */
    private static long lastFiredEpochMinute = 0L;

    private static int tickCounter = 0;

    private ClientTickHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (++tickCounter < 20) {
            return;
        }
        tickCounter = 0;

        Minecraft mc = Minecraft.getMinecraft();
        if (!SleeptimeConfig.enabled || mc.player == null || mc.world == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        int nowMinutes = now.getHour() * 60 + now.getMinute();
        LocalDate cycle = resolveCycle(now.toLocalDate(), nowMinutes);
        if (cycle == null) {
            return;
        }

        long epochMinute = System.currentTimeMillis() / 60000L;
        if (cycle.equals(lastCycle)) {
            if (!SleeptimeConfig.repeat) {
                return;
            }
            if (epochMinute - lastFiredEpochMinute < SleeptimeConfig.repeatMinutes) {
                return;
            }
        }

        lastCycle = cycle;
        lastFiredEpochMinute = epochMinute;
        remind(mc);
    }

    /**
     * 判断本次提醒属于哪一天。
     * 目标时刻在晚间（>=20:00）时，跨过午夜的时段算作前一天，
     * 这样 00:10 仍会延续 23:30 的重复提醒。
     */
    private static LocalDate resolveCycle(LocalDate today, int nowMinutes) {
        int target = SleeptimeConfig.targetMinutes;
        if (nowMinutes >= target) {
            return today;                        // 已经过了今天的提醒时刻
        }
        // 跨午夜：只有"晚间目标 + 现在还在夜间窗口（默认 00:00–06:00）"才算昨天的延续。
        // 之前写死 12:00，导致整个上午都被当成"昨晚那次提醒的重复"。
        if (target >= 20 * 60 && nowMinutes < SleeptimeConfig.nightEndMinutes) {
            return today.minusDays(1);
        }
        return null;                             // 白天：不提醒
    }

    private static void remind(Minecraft mc) {
        String nowText = String.format("%02d:%02d", LocalTime.now().getHour(), LocalTime.now().getMinute());
        String text = SleeptimeConfig.message;
        if (text == null || text.trim().isEmpty()) {
            text = I18n.format("sleeptime.message.remind", nowText);
        } else {
            text = text.replace("%time%", nowText).replace('&', '\u00a7');
        }
        mc.player.sendMessage(new TextComponentString(text));

        if (SleeptimeConfig.sound) {
            SoundEvent sound = SoundEvent.REGISTRY.getObject(new ResourceLocation("minecraft:block.note.bell"));
            if (sound == null) {
                sound = SoundEvent.REGISTRY.getObject(new ResourceLocation("minecraft:entity.experience_orb.pickup"));
            }
            if (sound != null) {
                mc.player.playSound(sound, 0.7F, 1.2F);
            }
        }

        if (SleeptimeConfig.showInLog) {
            Sleeptime.LOGGER.info("[Sleeptime] reminded at local time {}", nowText);
        }
    }

    /** 玩家切换世界后重置，避免"换了存档还以为今天提醒过" */
    public static void reset() {
        lastCycle = null;
        lastFiredEpochMinute = 0L;
    }

    public static String currentTimeText() {
        LocalTime t = LocalTime.now();
        return String.format("%02d:%02d", t.getHour(), t.getMinute());
    }
}