package com.darklegend.ponyreworked.client;

import com.darklegend.ponyreworked.network.PonyNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class StatsScreen extends Screen {
    private static final String[] NAMES={"Сила","Ловкость","Магия","Харизма"};
    private static final String[] ICONS={"strength","agility","magic","charisma"};
    public StatsScreen(){super(Component.literal("Характеристики"));}
    @Override protected void init(){addRenderableWidget(Button.builder(Component.literal("Закрыть"),b->onClose()).bounds(width/2-45,height/2+104,90,20).build());}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);int cx=width/2,top=height/2-112;g.fill(cx-150,top,cx+150,top+226,0xE51A202D);g.drawCenteredString(font,title,cx,top+9,0xFFFFFF);g.drawCenteredString(font,Component.literal("Раса: "+ClientState.race),cx,top+25,0xD5E7FA);
        for(int i=0;i<4;i++){int y=top+49+i*39;ResourceLocation icon=new ResourceLocation("ponyreworked","textures/gui/icons/"+ICONS[i]+".png");g.blit(icon,cx-130,y,0,0,20,20,20,20);g.drawString(font,NAMES[i]+"  "+ClientState.levels[i]+" / "+ClientState.max[i],cx-102,y,0xFFFFFF);int x=cx-102,w=220;g.fill(x,y+17,x+w,y+22,0xFF3A4251);int needed=20+ClientState.levels[i]*12;int fill=ClientState.max[i]<=ClientState.levels[i]?w:(int)(w*Math.min(1.0,ClientState.xp[i]/(double)needed));g.fill(x,y+17,x+fill,y+22,0xFF65C5A5);}
        if(ClientState.race.equals("kirin")){g.drawString(font,Component.literal("Ярость: "+ClientState.rage+"%"),cx-130,top+210,0xFFFFFF);g.fill(cx-48,top+211,cx+130,top+219,0xFF39434A);int r=(int)(178*ClientState.rage/100.0);g.fill(cx-48,top+211,cx-48+r,top+219,ClientState.rage>65?0xFFE04B35:0xFF45B96C);}
        super.render(g,mx,my,partial);
    }
}
