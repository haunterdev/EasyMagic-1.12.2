package com.xy.easymagic;

import com.xy.easymagic.config.EasyMagicConfig;
import com.xy.easymagic.network.PacketHandler;
import com.xy.easymagic.proxy.CommonProxy;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// Releases up to 1.2.6 report themselves as 1.0.0, and every 1.x release speaks the same network protocol, so a
// server lets in any 1.x client. A client without the mod is still turned away.
@Mod(modid = EasyMagic.MODID, name = EasyMagic.NAME, version = EasyMagic.VERSION, acceptableRemoteVersions = "[1.0.0,2.0.0)")
public class EasyMagic {

    public static final String MODID = "easymagic";
    public static final String NAME = "Easy Magic";
    public static final String VERSION = Tags.VERSION;

    @Mod.Instance(MODID)
    public static EasyMagic instance;

    @SidedProxy(
        clientSide = "com.xy.easymagic.proxy.ClientProxy",
        serverSide = "com.xy.easymagic.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EasyMagicConfig.init(event.getSuggestedConfigurationFile());
        PacketHandler.init();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}
