package com.example.hpwand.spell;

import com.example.hpwand.wand.WandType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;

/** Server-side player data: mana, selected spell, shield timer. */
public final class PlayerMagic {
    private static final String MANA = "hpwand_mana";
    private static final String SPELL = "hpwand_spell";
    private static final String SHIELD = "hpwand_shield_until";

    private PlayerMagic() {
    }

    private static final String READY = "hpwand_ready_at";

    private static String key(Spell spell) {
        return spell == Spell.AVADA ? READY + "_avada" : READY;
    }

    public static void startCooldown(PlayerEntity player, Spell spell, int ticks) {
        player.getPersistentData().putLong(key(spell), player.level.getGameTime() + ticks);
    }

    public static int cooldownLeft(PlayerEntity player, Spell spell) {
        long left = player.getPersistentData().getLong(key(spell)) - player.level.getGameTime();
        return left > 0 && left <= 2400 ? (int) left : 0;
    }

    public static boolean isLumos(PlayerEntity player) {
        return player.getPersistentData().getBoolean("hpwand_lumos");
    }

    public static void setLumos(PlayerEntity player, boolean on) {
        player.getPersistentData().putBoolean("hpwand_lumos", on);
    }

    public static void select(PlayerEntity player, int index) {
        player.getPersistentData().putInt(SPELL, index);
    }

    public static int maxMana(WandType type) {
        return 100 + type.manaBonus;
    }

    public static float getMana(PlayerEntity player, WandType type) {
        CompoundNBT data = player.getPersistentData();
        return data.contains(MANA) ? data.getFloat(MANA) : maxMana(type);
    }

    public static void setMana(PlayerEntity player, float mana) {
        player.getPersistentData().putFloat(MANA, mana);
    }

    public static Spell getSpell(PlayerEntity player) {
        int index = player.getPersistentData().getInt(SPELL);
        return Spell.values()[Math.floorMod(index, Spell.values().length)];
    }

    public static Spell nextSpell(PlayerEntity player) {
        int index = (getSpell(player).ordinal() + 1) % Spell.values().length;
        player.getPersistentData().putInt(SPELL, index);
        return getSpell(player);
    }

    public static void raiseShield(PlayerEntity player, int ticks) {
        player.getPersistentData().putLong(SHIELD, player.level.getGameTime() + ticks);
    }

    public static boolean isShielded(LivingEntity entity) {
        long left = entity.getPersistentData().getLong(SHIELD) - entity.level.getGameTime();
        return left > 0 && left <= 200;
    }
}
