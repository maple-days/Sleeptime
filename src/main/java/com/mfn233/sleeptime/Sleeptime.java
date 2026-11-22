package com.mfn233.sleeptime;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 纯客户端：按玩家自己电脑的时钟提醒休息。
 * 服务器无需安装，也不会给服务器带来任何负担。
 */
@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, clientSideOnly = true)
public class Sleeptime {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SleeptimeConfig.load(event.getSuggestedConfigurationFile());
        MinecraftForge.EVENT_BUS.register(ClientTickHandler.class);
        LOGGER.info("Sleeptime loaded (client clock): enabled={} time={} repeat={}",
                SleeptimeConfig.enabled, SleeptimeConfig.timeText, SleeptimeConfig.repeat);
    }

    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientCommandHandler.instance.registerCommand(new CommandSleeptime());
    }
}