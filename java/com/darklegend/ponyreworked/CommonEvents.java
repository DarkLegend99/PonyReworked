package com.darklegend.ponyreworked;

import com.darklegend.ponyreworked.network.PonyNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.TradeWithVillagerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.enchantment.EnchantedBookItem;
import java.util.Comparator;
import java.util.UUID;

public class CommonEvents {
    private static final UUID AGILITY_SPEED = UUID.fromString("5186d48b-6dc1-48b0-a53d-28d0eea54db1");

    @SubscribeEvent public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if(e.getEntity() instanceof ServerPlayer p){PonyData.initialize(p);PonyNetwork.sync(p);}
    }
    @SubscribeEvent public void onClone(PlayerEvent.Clone e) {
        e.getOriginal().getPersistentData().getCompound("PonyReworked").copy();
        e.getEntity().getPersistentData().put("PonyReworked",e.getOriginal().getPersistentData().getCompound("PonyReworked").copy());
    }
    @SubscribeEvent public void onBreak(BlockEvent.BreakEvent e) {
        if(e.getPlayer() instanceof ServerPlayer p){PonyData.addXp(p,StatType.STRENGTH,2);PonyNetwork.sync(p);}
    }
    @SubscribeEvent public void onBreakSpeed(BreakSpeed e) {
        Player p=e.getEntity(); float factor=1.0f+Math.max(0,PonyData.level(p,StatType.STRENGTH)-1)*0.015f;
        e.setNewSpeed(e.getNewSpeed()*factor);
    }
    @SubscribeEvent public void onHurt(LivingHurtEvent e) {
        Entity attacker=e.getSource().getEntity();
        if(attacker instanceof Player p){
            if(e.getSource().isMagic()) e.setAmount(e.getAmount()*(1.0f+Math.max(0,PonyData.level(p,StatType.MAGIC)-1)*0.025f));
            else e.setAmount(e.getAmount()*(1.0f+Math.max(0,PonyData.level(p,StatType.STRENGTH)-1)*0.02f));
            if(p instanceof ServerPlayer sp){PonyData.addXp(sp,StatType.STRENGTH,1);if(PonyData.race(sp)==PonyRace.KIRIN)PonyData.addRage(sp,Math.max(1,Math.round(e.getAmount()*3)));}
        }
        if(e.getEntity() instanceof ServerPlayer p && PonyData.race(p)==PonyRace.KIRIN) PonyData.addRage(p,Math.max(1,Math.round(e.getAmount()*5)));
    }
    @SubscribeEvent public void onTrade(TradeWithVillagerEvent e) {
        if(e.getEntity() instanceof ServerPlayer p){
            int charisma=PonyData.level(p,StatType.CHARISMA); int discount=Math.min(7,Math.max(0,(charisma-1)/4));
            if(discount>0)e.getMerchantOffer().addToSpecialPriceDiff(-discount);
            PonyData.addXp(p,StatType.CHARISMA,3); PonyData.addRelationship(p,"villagers",1); PonyNetwork.sync(p);
        }
    }
    @SubscribeEvent public void onMagicUse(PlayerInteractEvent.RightClickItem e) {
        if(e.getLevel().isClientSide || !(e.getEntity() instanceof ServerPlayer p)) return;
        if(e.getItemStack().getItem() instanceof PotionItem || e.getItemStack().getItem() instanceof EnchantedBookItem) {
            PonyData.addXp(p,StatType.MAGIC,2); PonyData.unlockSpells(p); PonyNetwork.sync(p);
        }
    }
    @SubscribeEvent public void onInteract(PlayerInteractEvent.EntityInteract e) {
        if(e.getLevel().isClientSide || !(e.getEntity() instanceof ServerPlayer p)) return;
        Entity target=e.getTarget();
        if(target instanceof AbstractVillager){PonyData.addXp(p,StatType.CHARISMA,1);PonyData.addRelationship(p,"villagers",1);PonyNetwork.sync(p);}
        else if(target instanceof Animal){PonyData.addXp(p,StatType.CHARISMA,1);PonyData.addRelationship(p,"animals",1);PonyNetwork.sync(p);}
    }
    @SubscribeEvent public void onTick(TickEvent.PlayerTickEvent e) {
        if(e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p))return;
        PonyData.initialize(p);
        boolean canFly=PonyData.race(p).canFly();
        if(!p.isCreative() && !p.isSpectator()){
            boolean abilityChanged=false;
            if(canFly && !p.getAbilities().mayfly){p.getAbilities().mayfly=true;abilityChanged=true;}
            else if(!canFly && p.getPersistentData().getBoolean("PonyReworkedFlight")){p.getAbilities().mayfly=false;p.getAbilities().flying=false;abilityChanged=true;}
            int agility=Math.max(1,PonyData.level(p,StatType.AGILITY));
            float flySpeed=PonyData.race(p)==PonyRace.CHANGELING
                ? 0.022f + (agility-1)*0.0005f
                : 0.045f + (agility-1)*0.0008f;
            if(Math.abs(p.getAbilities().getFlyingSpeed()-flySpeed)>0.0001f){p.getAbilities().setFlyingSpeed(flySpeed);abilityChanged=true;}
            if(abilityChanged || p.tickCount%40==0)p.onUpdateAbilities();
            p.getPersistentData().putBoolean("PonyReworkedFlight",canFly);
            if(p.tickCount%20==0 && p.isSprinting())PonyData.addXp(p,StatType.AGILITY,1);
            if(p.tickCount%20==0 && p.getAbilities().flying)PonyData.addXp(p,StatType.AGILITY,1);
            AttributeInstance speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
            if(speed!=null){speed.removeModifier(AGILITY_SPEED);double bonus=Math.max(0,PonyData.level(p,StatType.AGILITY)-1)*0.008; if(bonus>0)speed.addTransientModifier(new AttributeModifier(AGILITY_SPEED,"Pony agility",bonus,AttributeModifier.Operation.MULTIPLY_TOTAL));}
        }
        PonyData.tickBerserk(p);
        if(PonyData.berserk(p)>0){
            if(p.tickCount%20==0)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,25,8,true,false,false));
            if(p.tickCount%10==0){
                LivingEntity target=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(5),x->x.isAlive()&&x!=p&&(!(x instanceof Player)||x!=p))
                    .stream().filter(x->x instanceof Monster || x instanceof Player).min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
                if(target!=null)p.attack(target);
            }
        }
        if(p.tickCount%40==0)PonyNetwork.sync(p);
        if(PonyData.race(p)==PonyRace.CHANGELING && p.tickCount%40==0) discoverForms(p);
    }
    private void discoverForms(ServerPlayer p){
        for(LivingEntity entity:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(32),x->x!=p&&x.isAlive())){
            if(entity instanceof Player other)PonyData.addKnownForm(p,"player:"+other.getUUID());
            else {ResourceLocation id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());if(id!=null)PonyData.addKnownForm(p,id.toString());}
        }
    }
    @SubscribeEvent public void onTargetChange(LivingChangeTargetEvent e){
        if(e.getNewTarget() instanceof Player p && PonyData.race(p)==PonyRace.KIRIN && e.getEntity().distanceToSqr(p)>100)e.setNewTarget(null);
    }

    public static boolean canUseForm(Player player,String id){
        if(id.startsWith("player:")) return PonyData.level(player,StatType.MAGIC)>=3;
        if(id.equals("minecraft:witch")) return PonyData.level(player,StatType.MAGIC)>=3;
        if(id.equals("minecraft:phantom")) return PonyData.level(player,StatType.AGILITY)>=2;
        if(id.equals("minecraft:enderman") || id.equals("minecraft:blaze")) return PonyData.level(player,StatType.MAGIC)>=2;
        if(id.equals("minecraft:creeper")) return PonyData.level(player,StatType.STRENGTH)>=2;
        return PonyData.level(player,StatType.STRENGTH)>=1 || PonyData.level(player,StatType.AGILITY)>=1 || PonyData.level(player,StatType.MAGIC)>=1;
    }

    public static void activateKirin(ServerPlayer p){
        if(PonyData.race(p)!=PonyRace.KIRIN || PonyData.rage(p)<100)return;
        PonyData.resetRage(p);PonyData.setBerserk(p,200);
        ServerLevel level=p.serverLevel();
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,p.getX(),p.getY()+1,p.getZ(),100,1.3,0.7,1.3,0.08);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA,p.getX(),p.getY()+1,p.getZ(),30,1.0,0.5,1.0,0.04);
        for(LivingEntity victim:level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3.0),x->x!=p&&x.isAlive())){
            Vec3 away=victim.position().subtract(p.position()).normalize();
            victim.push(away.x*1.8,0.65,away.z*1.8);victim.hurtMarked=true;
        }
        BlockPos center=p.blockPosition();
        for(BlockPos pos:BlockPos.betweenClosed(center.offset(-3,-1,-3),center.offset(3,1,3))){
            if(pos.distSqr(center)>9 || !level.isEmptyBlock(pos) || !level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),net.minecraft.core.Direction.UP))continue;
            if(p.getRandom().nextFloat()<0.24f)level.setBlockAndUpdate(pos,Blocks.FIRE.defaultBlockState());
        }
        PonyNetwork.sync(p);
    }
}
