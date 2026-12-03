package com.darklegend.ponyreworked;

import java.util.Locale;

public enum PonyRace {
    EARTH_PONY("earth_pony", "Земная пони", 3, 1, 2, 25, 25, 2, false, false),
    PEGASUS("pegasus", "Пегас", 2, 3, 2, 25, 25, 2, true, false),
    UNICORN("unicorn", "Единорог", 1, 2, 3, 1, 25, 25, false, false),
    GRIFFON("griffon", "Грифон", 3, 2, 2, 25, 25, 2, false, false),
    KIRIN("kirin", "Кирин", 1, 2, 2, 25, 25, 25, false, true),
    CHANGELING("changeling", "Чейнджлинг", 1, 1, 3, 25, 25, 25, true, false);

    private final String id, display;
    private final int strength, agility, magic, strengthMax, agilityMax, magicMax;
    private final boolean flight, rage;
    PonyRace(String id, String display, int strength, int agility, int magic,
             int strengthMax, int agilityMax, int magicMax, boolean flight, boolean rage) {
        this.id=id; this.display=display; this.strength=strength; this.agility=agility; this.magic=magic;
        this.strengthMax=strengthMax; this.agilityMax=agilityMax; this.magicMax=magicMax;
        this.flight=flight; this.rage=rage;
    }
    public String id() { return id; }
    public String display() { return display; }
    public int start(StatType stat) {
        return switch (stat) { case STRENGTH -> strength; case AGILITY -> agility; case MAGIC -> magic; case CHARISMA -> 1; };
    }
    public int max(StatType stat) {
        return switch (stat) { case STRENGTH -> strengthMax; case AGILITY -> agilityMax; case MAGIC -> magicMax; case CHARISMA -> 25; };
    }
    public boolean canFly() { return flight; }
    public boolean hasRage() { return rage; }
    public static PonyRace fromId(String id) {
        for (PonyRace race : values()) if (race.id.equalsIgnoreCase(id)) return race;
        return EARTH_PONY;
    }
}
