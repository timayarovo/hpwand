package com.example.hpwand.wand;

import net.minecraft.item.Rarity;

/** Stats are gameplay adaptations, not canon. */
public enum WandType {
    OAK("oak_wand", 20, 1.00F, 1.00F, 1.00F, Rarity.COMMON),
    HOLLY("holly_wand", 10, 1.25F, 1.05F, 1.00F, Rarity.UNCOMMON),
    VINE("vine_wand", 15, 1.10F, 1.00F, 0.85F, Rarity.UNCOMMON),
    YEW("yew_wand", 10, 1.00F, 1.20F, 1.05F, Rarity.RARE),
    ELDER("elder_wand", 50, 1.30F, 1.35F, 0.85F, Rarity.EPIC);

    public final String id;
    public final int manaBonus;
    public final float regen;
    public final float power;
    public final float cooldown;
    public final Rarity rarity;

    WandType(String id, int manaBonus, float regen, float power, float cooldown, Rarity rarity) {
        this.id = id;
        this.manaBonus = manaBonus;
        this.regen = regen;
        this.power = power;
        this.cooldown = cooldown;
        this.rarity = rarity;
    }
}
