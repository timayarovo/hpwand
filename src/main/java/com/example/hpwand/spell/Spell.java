package com.example.hpwand.spell;

/** Costs and cooldowns are gameplay adaptations. */
public enum Spell {
    PROTEGO("protego", 30, 160),
    EXPELLIARMUS("expelliarmus", 20, 40),
    LUMOS("lumos", 5, 10),
    INCENDIO("incendio", 15, 60),
    STUPEFY("stupefy", 20, 100),
    ACCIO("accio", 15, 40),
    LEVIOSA("leviosa", 20, 40),
    AVADA("avada", 100, 1200),
    ALOHOMORA("alohomora", 10, 20),
    REPARO("reparo", 25, 200),
    AGUAMENTI("aguamenti", 15, 40),
    APPARITION("apparition", 35, 100),
    PETRIFICUS("petrificus", 35, 200);

    public final String id;
    public final String key;
    public final int cost;
    public final int cooldownTicks;

    Spell(String id, int cost, int cooldownTicks) {
        this.id = id;
        this.key = "spell.hpwand." + id;
        this.cost = cost;
        this.cooldownTicks = cooldownTicks;
    }
}
