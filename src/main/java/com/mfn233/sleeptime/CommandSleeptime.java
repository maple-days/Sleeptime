package com.mfn233.sleeptime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import java.util.Collections;
import java.util.List;

/**
 * 客户端命令：/sleeptime
 */
public class CommandSleeptime extends CommandBase {

    @Override
    public String getName() {
        return "sleeptime";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return I18n.format("sleeptime.cmd.usage");
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public List<String> getAliases() {
        return Collections.singletonList("stime");
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        String sub = args.length == 0 ? "status" : args[0].toLowerCase();

        switch (sub) {
            case "status":
                reply(sender, I18n.format("sleeptime.cmd.status",
                        SleeptimeConfig.enabled ? I18n.format("sleeptime.on") : I18n.format("sleeptime.off"),
                        SleeptimeConfig.formatTime(SleeptimeConfig.targetMinutes),
                        ClientTickHandler.currentTimeText(),
                        SleeptimeConfig.repeat
                                ? I18n.format("sleeptime.cmd.status.repeat", SleeptimeConfig.repeatMinutes)
                                : I18n.format("sleeptime.cmd.status.once")));
                return;
            case "test":
                Minecraft mc = Minecraft.getMinecraft();
                if (mc.player != null) {
                    String text = SleeptimeConfig.message;
                    if (text == null || text.trim().isEmpty()) {
                        text = I18n.format("sleeptime.message.remind", ClientTickHandler.currentTimeText());
                    } else {
                        text = text.replace("%time%", ClientTickHandler.currentTimeText()).replace('&', '\u00a7');
                    }
                    mc.player.sendMessage(new TextComponentString(text));
                }
                return;
            case "on":
                SleeptimeConfig.enabled = true;
                save();
                reply(sender, I18n.format("sleeptime.cmd.enabled", I18n.format("sleeptime.on")));
                return;
            case "off":
                SleeptimeConfig.enabled = false;
                save();
                reply(sender, I18n.format("sleeptime.cmd.enabled", I18n.format("sleeptime.off")));
                return;
            case "time":
                if (args.length < 2) {
                    reply(sender, I18n.format("sleeptime.cmd.usage"));
                    return;
                }
                int minutes = SleeptimeConfig.parseTime(args[1], -1);
                if (minutes < 0) {
                    reply(sender, I18n.format("sleeptime.cmd.badtime"));
                    return;
                }
                SleeptimeConfig.targetMinutes = minutes;
                SleeptimeConfig.timeText = SleeptimeConfig.formatTime(minutes);
                save();
                reply(sender, I18n.format("sleeptime.cmd.time", SleeptimeConfig.timeText));
                return;
            case "repeat":
                SleeptimeConfig.repeat = args.length >= 2 && "on".equalsIgnoreCase(args[1]);
                save();
                reply(sender, I18n.format("sleeptime.cmd.repeat",
                        SleeptimeConfig.repeat ? I18n.format("sleeptime.on") : I18n.format("sleeptime.off")));
                return;
            case "interval":
                if (args.length < 2) {
                    reply(sender, I18n.format("sleeptime.cmd.usage"));
                    return;
                }
                int iv = parseInt(args[1], 1, 720);
                SleeptimeConfig.repeatMinutes = iv;
                save();
                reply(sender, I18n.format("sleeptime.cmd.interval", iv));
                return;
            case "reset":
                ClientTickHandler.reset();
                reply(sender, I18n.format("sleeptime.cmd.reset"));
                return;
            default:
                reply(sender, I18n.format("sleeptime.cmd.usage"));
        }
    }

    private static void save() {
        try {
            net.minecraftforge.common.config.Configuration cfg =
                    new net.minecraftforge.common.config.Configuration(new java.io.File("config/sleeptime.cfg"));
            cfg.load();
            cfg.get("general", "enabled", true).set(SleeptimeConfig.enabled);
            cfg.get("general", "time", "23:30").set(SleeptimeConfig.formatTime(SleeptimeConfig.targetMinutes));
            cfg.get("general", "sound", true).set(SleeptimeConfig.sound);
            cfg.get("repeat", "repeat", false).set(SleeptimeConfig.repeat);
            cfg.get("repeat", "intervalMinutes", 15).set(SleeptimeConfig.repeatMinutes);
            cfg.save();
        } catch (Exception e) {
            Sleeptime.LOGGER.warn("Failed to write sleeptime.cfg", e);
        }
    }

    private static void reply(ICommandSender sender, String text) {
        sender.sendMessage(new TextComponentString(text));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "status", "on", "off", "time", "repeat", "interval", "test", "reset");
        }
        if (args.length == 2 && "repeat".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, "on", "off");
        }
        return Collections.emptyList();
    }
}