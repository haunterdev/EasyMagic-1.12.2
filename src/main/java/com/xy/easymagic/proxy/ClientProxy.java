package com.xy.easymagic.proxy;

import com.xy.easymagic.client.RerollKey;

import net.minecraftforge.fml.common.event.FMLInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        RerollKey.register();
    }
}
