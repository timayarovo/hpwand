package com.example.hpwand.spell;

/** Costs and cooldowns are gameplay adaptations. */
public enum Spell {
    PROTEGO("protego", 30, 160),
    EXPELLIARMUS("expelliarmus", 20, 40);

    public final String key;
    public final int cost;
    public final int cooldownTicks;

    Spell(String id, int cost, int cooldownTicks) {
        this.key = "spell.hpwand." + id;
        this.cost = cost;
        this.cooldownTicks = cooldownTicks;
    }
}
