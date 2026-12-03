package com.darklegend.ponyreworked.client;

import com.darklegend.ponyreworked.PonyReworked;
import com.darklegend.ponyreworked.network.PonyNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid=PonyReworked.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientModEvents {
    public static final KeyMapping STATS=new KeyMapping("key.ponyreworked.stats",GLFW.GLFW_KEY_P, "key.categories.ponyreworked");
    public static final KeyMapping ABILITY=new KeyMapping("key.ponyreworked.ability",GLFW.GLFW_KEY_K, "key.categories.ponyreworked");
    public static final KeyMapping FORMS=new KeyMapping("key.ponyreworked.forms",GLFW.GLFW_KEY_M, "key.categories.ponyreworked");
    private ClientModEvents(){}
    @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent e){e.register(STATS);e.register(ABILITY);e.register(FORMS);}

    @Mod.EventBusSubscriber(modid=PonyReworked.MODID,bus=Mod.EventBusSubscriber.Bus.FORGE,value=Dist.CLIENT)
    public static class ForgeEvents {
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
            if(e.phase!=TickEvent.Phase.END)return; Minecraft mc=Minecraft.getInstance(); if(mc.player==null)return;
            while(STATS.consumeClick())mc.setScreen(ClientState.profileCreated?new StatsScreen():new CharacterEditorScreen());
            while(ABILITY.consumeClick())PonyNetwork.sendAction(2,"");
            while(FORMS.consumeClick())if(ClientState.race.equals("changeling"))mc.setScreen(new FormsScreen());
        }
    }
}
