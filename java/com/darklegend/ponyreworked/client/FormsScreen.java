package com.darklegend.ponyreworked.client;

import com.darklegend.ponyreworked.network.PonyNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class FormsScreen extends Screen {
    public FormsScreen(){super(Component.literal("Формы чейнджлинга"));}
    private boolean unlocked(String id){
        if(id.startsWith("player:"))return ClientState.levels[2]>=3;
        if(id.endsWith(":witch"))return ClientState.levels[2]>=3;
        if(id.endsWith(":phantom"))return ClientState.levels[1]>=2;
        if(id.endsWith(":enderman")||id.endsWith(":blaze"))return ClientState.levels[2]>=2;
        if(id.endsWith(":creeper"))return ClientState.levels[0]>=2;
        return ClientState.levels[0]>=1 || ClientState.levels[1]>=1 || ClientState.levels[2]>=1;
    }
    @Override protected void init(){int cx=width/2,y=height/2-85;int shown=0;for(String id:ClientState.forms){if(!unlocked(id))continue;if(shown>=7)break;String label=id.replace("minecraft:","").replace("player:","Игрок ");final String form=id;addRenderableWidget(Button.builder(Component.literal(label),b->PonyNetwork.sendAction(3,form)).bounds(cx-110,y+shown*23,220,20).build());shown++;}addRenderableWidget(Button.builder(Component.literal("Закрыть"),b->onClose()).bounds(cx-45,height/2+100,90,20).build());}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.fill(width/2-130,height/2-108,width/2+130,height/2+125,0xDD19202D);g.drawCenteredString(font,title,width/2,height/2-100,0xFFFFFF);g.drawCenteredString(font,Component.literal("Формы открываются после встречи с существом"),width/2,height/2+86,0xBCCBDD);super.render(g,mx,my,partial);}
}
