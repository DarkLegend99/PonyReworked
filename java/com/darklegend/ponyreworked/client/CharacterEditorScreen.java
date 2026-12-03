package com.darklegend.ponyreworked.client;

import com.darklegend.ponyreworked.PonyRace;
import com.darklegend.ponyreworked.network.PonyNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.List;

public class CharacterEditorScreen extends Screen {
    private PonyRace race=PonyRace.fromId(ClientState.race); private String sex=ClientState.sex,look=ClientState.appearance;
    private static final List<String> LOOKS=List.of("classic","pastel","royal","dark","adventurer");
    public CharacterEditorScreen(){super(Component.literal("Создание персонажа"));}
    @Override protected void init(){
        int cx=width/2, top=height/2-82;
        addRenderableWidget(Button.builder(Component.literal("Раса: "+race.display()),b->{race=PonyRace.values()[(race.ordinal()+1)%PonyRace.values().length];b.setMessage(Component.literal("Раса: "+race.display()));}).bounds(cx-110,top,220,20).build());
        addRenderableWidget(Button.builder(Component.literal("Пол: "+sexLabel()),b->{sex=sex.equals("female")?"male":"female";b.setMessage(Component.literal("Пол: "+sexLabel()));}).bounds(cx-110,top+26,220,20).build());
        addRenderableWidget(Button.builder(Component.literal("Внешность: "+look),b->{look=LOOKS.get((LOOKS.indexOf(look)+1)%LOOKS.size());b.setMessage(Component.literal("Внешность: "+look));}).bounds(cx-110,top+52,220,20).build());
        addRenderableWidget(Button.builder(Component.literal("Сохранить персонажа"),b->{PonyNetwork.sendAction(1,race.id()+"|"+sex+"|"+look);onClose();}).bounds(cx-110,top+88,220,22).build());
    }
    private String sexLabel(){return sex.equals("female")?"Женский":"Мужской";}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);int cx=width/2,top=height/2-110;g.fill(cx-130,top,cx+130,top+146,0xDD19202D);g.drawCenteredString(font,title,cx,top+10,0xFFFFFF);g.drawCenteredString(font,Component.literal("Выберите расу, пол и образ"),cx,top+28,0xC9D7E8);g.drawCenteredString(font,Component.literal("Уровни характеристик будут заданы расой"),cx,top+132,0xAAB7C8);super.render(g,mx,my,partial);}
    @Override public boolean shouldCloseOnEsc(){return false;}
}
