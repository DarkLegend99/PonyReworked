package com.darklegend.ponyreworked.client;

import com.darklegend.ponyreworked.network.PonyNetwork;
import net.minecraft.client.Minecraft;
import java.util.List;

public final class ClientState {
    public static String race="earth_pony",sex="female",appearance="classic",activeForm="";
    public static int[] levels={3,1,2,1},xp={0,0,0,0},max={25,25,2,25};
    public static int rage=0,berserk=0; public static boolean profileCreated=false; public static List<String> forms=List.of();
    private ClientState(){}
    public static void apply(PonyNetwork.SnapshotPacket s){
        race=s.race;sex=s.sex;appearance=s.appearance;activeForm=s.activeForm;levels=s.levels;xp=s.xp;max=s.max;rage=s.rage;berserk=s.berserk;profileCreated=s.profileCreated;forms=s.forms;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player!=null && !profileCreated && !(mc.screen instanceof CharacterEditorScreen))mc.setScreen(new CharacterEditorScreen());
    }
}
