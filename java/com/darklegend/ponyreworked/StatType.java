package com.darklegend.ponyreworked;

public enum StatType {
    STRENGTH("strength"), AGILITY("agility"), MAGIC("magic"), CHARISMA("charisma");
    private final String id;
    StatType(String id) { this.id = id; }
    public String id() { return id; }
    public static StatType byId(String id) {
        for (StatType stat : values()) if (stat.id.equalsIgnoreCase(id)) return stat;
        return STRENGTH;
    }
}
