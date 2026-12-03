package com.darklegend.ponyreworked;

import com.darklegend.ponyreworked.network.PonyNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(PonyReworked.MODID)
public final class PonyReworked {
    public static final String MODID = "ponyreworked";

    public PonyReworked() {
        PonyNetwork.register();
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
    }
}
