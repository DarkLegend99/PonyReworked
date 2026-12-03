package com.darklegend.ponyreworked;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import java.util.List;

/** Persistent per-player progression/profile data. */
public final class PonyData {
    private static final String ROOT = "PonyReworked";
    private PonyData() {}

    private static CompoundTag root(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, CompoundTag.TAG_COMPOUND)) persistent.put(ROOT, new CompoundTag());
        return persistent.getCompound(ROOT);
    }
    public static void initialize(Player player) {
        CompoundTag tag = root(player);
        if (!tag.getBoolean("initialized")) {
            tag.putString("race", PonyRace.EARTH_PONY.id());
            for (StatType s : StatType.values()) { tag.putInt("lvl_"+s.id(), s == StatType.CHARISMA ? 1 : PonyRace.EARTH_PONY.start(s)); tag.putInt("xp_"+s.id(), 0); }
            tag.putInt("rage", 0); tag.putInt("berserk", 0);
            tag.putString("sex", "female"); tag.putString("appearance", "classic");
            tag.putBoolean("profileCreated", false); tag.putBoolean("initialized", true);
        }
    }
    public static PonyRace race(Player p) { initialize(p); return PonyRace.fromId(root(p).getString("race")); }
    public static int level(Player p, StatType s) { initialize(p); return root(p).getInt("lvl_"+s.id()); }
    public static int xp(Player p, StatType s) { initialize(p); return root(p).getInt("xp_"+s.id()); }
    public static int need(Player p, StatType s) { return 20 + level(p,s) * 12; }
    public static int max(Player p, StatType s) { return race(p).max(s); }
    public static boolean profileCreated(Player p) { initialize(p); return root(p).getBoolean("profileCreated"); }
    public static String sex(Player p) { initialize(p); return root(p).getString("sex"); }
    public static String appearance(Player p) { initialize(p); return root(p).getString("appearance"); }
    public static void setProfile(Player p, PonyRace race, String sex, String appearance) {
        initialize(p); CompoundTag t=root(p); t.putString("race",race.id()); t.putString("sex",sex); t.putString("appearance",appearance);
        t.putBoolean("profileCreated",true);
        for (StatType s:StatType.values()) { t.putInt("lvl_"+s.id(),race.start(s)); t.putInt("xp_"+s.id(),0); }
    }
    public static boolean addXp(Player p, StatType stat, int amount) {
        if (amount <= 0) return false;
        initialize(p); CompoundTag t=root(p); int lvl=level(p,stat), max=max(p,stat);
        if (lvl >= max) return false;
        int points=xp(p,stat)+amount;
        while (lvl < max && points >= 20 + lvl*12) { points -= 20 + lvl*12; lvl++; }
        if (lvl >= max) points=0;
        t.putInt("lvl_"+stat.id(),lvl); t.putInt("xp_"+stat.id(),points);
        unlockSpells(p);
        return true;
    }
    public static void unlockSpells(Player p) {
        CompoundTag t=root(p); ListTag spells=t.getList("spells",ListTag.TAG_STRING);
        String[] ids={"spark","mending_light","arc_bolt","ward"};
        int level=level(p,StatType.MAGIC);
        int[] thresholds={1,3,7,12};
        for(int i=0;i<ids.length;i++) if(level>=thresholds[i] && !spells.contains(StringTag.valueOf(ids[i]))) spells.add(StringTag.valueOf(ids[i]));
        t.put("spells",spells);
    }
    public static int rage(Player p) { initialize(p); return root(p).getInt("rage"); }
    public static void addRage(Player p, int amount) { initialize(p); root(p).putInt("rage",Math.min(100,rage(p)+Math.max(0,amount))); }
    public static void resetRage(Player p) { root(p).putInt("rage",0); }
    public static int berserk(Player p) { initialize(p); return root(p).getInt("berserk"); }
    public static void setBerserk(Player p,int ticks) { root(p).putInt("berserk",Math.max(0,ticks)); }
    public static void tickBerserk(Player p) { int t=berserk(p); if(t>0) root(p).putInt("berserk",t-1); }
    public static boolean addKnownForm(Player p,String form) {
        initialize(p); ListTag list=root(p).getList("knownForms",ListTag.TAG_STRING);
        for(int i=0;i<list.size();i++) if(list.getString(i).equals(form)) return false;
        list.add(StringTag.valueOf(form)); root(p).put("knownForms",list); return true;
    }
    public static List<String> knownForms(Player p) {
        initialize(p); ListTag list=root(p).getList("knownForms",ListTag.TAG_STRING); List<String> out=new ArrayList<>();
        for(int i=0;i<list.size();i++) out.add(list.getString(i)); return out;
    }
    public static void setActiveForm(Player p,String form) { root(p).putString("activeForm",form); }
    public static String activeForm(Player p) { return root(p).getString("activeForm"); }
    public static int relationship(Player p,String key) { return root(p).getInt("rel_"+key); }
    public static void addRelationship(Player p,String key,int amount) { CompoundTag t=root(p); t.putInt("rel_"+key,Math.min(100,t.getInt("rel_"+key)+amount)); }
}
