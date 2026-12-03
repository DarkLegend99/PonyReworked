package com.darklegend.ponyreworked.network;

import com.darklegend.ponyreworked.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.List;
import java.util.function.Supplier;

public final class PonyNetwork {
    private static final String PROTOCOL="1";
    public static final SimpleChannel CHANNEL= NetworkRegistry.newSimpleChannel(
        new ResourceLocation(PonyReworked.MODID,"main"),()->PROTOCOL,PROTOCOL::equals,PROTOCOL::equals);
    private static boolean registered=false;
    private PonyNetwork(){}
    public static void register() {
        if(registered) return; registered=true;
        CHANNEL.messageBuilder(ActionPacket.class,0).encoder(ActionPacket::encode).decoder(ActionPacket::decode)
            .consumerMainThread(ActionPacket::handle).add();
        CHANNEL.messageBuilder(SnapshotPacket.class,1).encoder(SnapshotPacket::encode).decoder(SnapshotPacket::decode)
            .consumerMainThread(SnapshotPacket::handle).add();
    }
    public static void sendAction(int action,String value) { CHANNEL.sendToServer(new ActionPacket(action,value)); }
    public static void sync(ServerPlayer player) { CHANNEL.send(PacketDistributor.PLAYER.with(()->player),SnapshotPacket.from(player)); }

    public static class ActionPacket {
        public final int action; public final String value;
        public ActionPacket(int action,String value){this.action=action;this.value=value==null?"":value;}
        public static void encode(ActionPacket p,FriendlyByteBuf b){b.writeVarInt(p.action);b.writeUtf(p.value,128);}
        public static ActionPacket decode(FriendlyByteBuf b){return new ActionPacket(b.readVarInt(),b.readUtf(128));}
        public static void handle(ActionPacket p, java.util.function.Supplier<NetworkEvent.Context> context){
            NetworkEvent.Context c=context.get();
            ServerPlayer player=(ServerPlayer)c.getSender(); if(player==null){c.setPacketHandled(true);return;}
            c.enqueueWork(()->{
                switch(p.action){
                    case 1 -> { // profile: race|sex|appearance
                        String[] a=p.value.split("\\|",3); if(a.length==3 && !PonyData.profileCreated(player)){PonyData.setProfile(player,PonyRace.fromId(a[0]),a[1],a[2]);sync(player);}
                    }
                    case 2 -> CommonEvents.activateKirin(player);
                    case 3 -> { // select a known changeling form
                        if(PonyData.race(player)==PonyRace.CHANGELING && PonyData.knownForms(player).contains(p.value) && CommonEvents.canUseForm(player,p.value)) {
                            PonyData.setActiveForm(player,p.value); player.displayClientMessage(net.minecraft.network.chat.Component.literal("Форма выбрана: "+p.value),true); sync(player);
                        }
                    }
                }
            }); c.setPacketHandled(true);
        }
    }

    public static class SnapshotPacket {
        public String race,sex,appearance,activeForm; public int[] levels=new int[4],xp=new int[4],max=new int[4];
        public int rage,berserk; public boolean profileCreated; public List<String> forms=List.of();
        public static SnapshotPacket from(ServerPlayer p){
            SnapshotPacket s=new SnapshotPacket();s.race=PonyData.race(p).id();s.sex=PonyData.sex(p);s.appearance=PonyData.appearance(p);s.activeForm=PonyData.activeForm(p);
            int i=0;for(StatType st:StatType.values()){s.levels[i]=PonyData.level(p,st);s.xp[i]=PonyData.xp(p,st);s.max[i]=PonyData.max(p,st);i++;}
            s.rage=PonyData.rage(p);s.berserk=PonyData.berserk(p);s.profileCreated=PonyData.profileCreated(p);s.forms=PonyData.knownForms(p);return s;
        }
        public void encode(FriendlyByteBuf b){b.writeUtf(race);b.writeUtf(sex);b.writeUtf(appearance);b.writeUtf(activeForm);for(int i=0;i<4;i++){b.writeVarInt(levels[i]);b.writeVarInt(xp[i]);b.writeVarInt(max[i]);}b.writeVarInt(rage);b.writeVarInt(berserk);b.writeBoolean(profileCreated);b.writeVarInt(forms.size());for(String f:forms)b.writeUtf(f,128);}
        public static SnapshotPacket decode(FriendlyByteBuf b){SnapshotPacket s=new SnapshotPacket();s.race=b.readUtf();s.sex=b.readUtf();s.appearance=b.readUtf();s.activeForm=b.readUtf();for(int i=0;i<4;i++){s.levels[i]=b.readVarInt();s.xp[i]=b.readVarInt();s.max[i]=b.readVarInt();}s.rage=b.readVarInt();s.berserk=b.readVarInt();s.profileCreated=b.readBoolean();int n=Math.min(256,b.readVarInt());java.util.ArrayList<String> f=new java.util.ArrayList<>();for(int i=0;i<n;i++)f.add(b.readUtf(128));s.forms=List.copyOf(f);return s;}
        public static void handle(SnapshotPacket s,java.util.function.Supplier<NetworkEvent.Context> context){NetworkEvent.Context c=context.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.darklegend.ponyreworked.client.ClientState.apply(s)));c.setPacketHandled(true);}
    }
}
