package com.example.hpwand.spell;

import com.example.hpwand.wand.WandType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;

/** Server-side player data. Learned spells and mana books survive death. */
public final class PlayerMagic {
    public static final int DEFAULT_SPELLS = 1 << Spell.PROTEGO.ordinal() | 1 << Spell.LUMOS.ordinal();
    public static final int MAX_BASE_MANA = 1000;
    private static final String MANA = "hpwand_mana";
    private static final String SPELL = "hpwand_spell";
    private static final String SHIELD = "hpwand_shield_until";
    private static final String READY = "hpwand_ready_at";

    private PlayerMagic() {
    }

    private static CompoundNBT saved(PlayerEntity player) {
        CompoundNBT root = player.getPersistentData();
        if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG)) {
            root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
        }
        return root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
    }

    public static int known(PlayerEntity player) {
        return saved(player).getInt("hpwand_known") | DEFAULT_SPELLS;
    }

    public static int active(PlayerEntity player) {
        CompoundNBT data = saved(player);
        return (data.contains("hpwand_active") ? data.getInt("hpwand_active") : DEFAULT_SPELLS) & known(player);
    }

    public static boolean learn(PlayerEntity player, Spell spell) {
        int bit = 1 << spell.ordinal();
        if ((known(player) & bit) != 0) {
            return false;
        }
        int active = active(player);
        saved(player).putInt("hpwand_known", known(player) | bit);
        if (Integer.bitCount(active) < 8) {
            saved(player).putInt("hpwand_active", active | bit);
        } else {
            saved(player).putInt("hpwand_active", active);
        }
        return true;
    }

    public static void toggle(PlayerEntity player, int index) {
        int next = active(player) ^ (1 << index);
        if ((known(player) & 1 << index) != 0 && next != 0 && Integer.bitCount(next) <= 8) {
            saved(player).putInt("hpwand_active", next);
        }
    }

    public static int baseMana(PlayerEntity player) {
        return Math.min(MAX_BASE_MANA, 100 + saved(player).getInt("hpwand_bonus"));
    }

    public static int booksRead(PlayerEntity player, int level) {
        return saved(player).getInt("hpwand_read" + level);
    }

    public static void readBook(PlayerEntity player, int level, int gain) {
        saved(player).putInt("hpwand_read" + level, booksRead(player, level) + 1);
        saved(player).putInt("hpwand_bonus", Math.min(MAX_BASE_MANA - 100, saved(player).getInt("hpwand_bonus") + gain));
    }

    public static int maxMana(PlayerEntity player, WandType type) {
        return baseMana(player) + type.manaBonus;
    }

    public static float getMana(PlayerEntity player, WandType type) {
        CompoundNBT data = player.getPersistentData();
        return data.contains(MANA) ? data.getFloat(MANA) : maxMana(player, type);
    }

    public static void setMana(PlayerEntity player, float mana) {
        player.getPersistentData().putFloat(MANA, mana);
    }

    public static Spell getSpell(PlayerEntity player) {
        int active = active(player);
        int index = Math.floorMod(player.getPersistentData().getInt(SPELL), Spell.values().length);
        for (int i = 0; i < Spell.values().length; i++) {
            int candidate = (index + i) % Spell.values().length;
            if ((active & 1 << candidate) != 0) {
                return Spell.values()[candidate];
            }
        }
        return Spell.PROTEGO;
    }

    public static Spell nextSpell(PlayerEntity player) {
        player.getPersistentData().putInt(SPELL, getSpell(player).ordinal() + 1);
        Spell next = getSpell(player);
        select(player, next.ordinal());
        return next;
    }

    public static void select(PlayerEntity player, int index) {
        player.getPersistentData().putInt(SPELL, index);
    }

    public static void raiseShield(PlayerEntity player, int ticks) {
        player.getPersistentData().putLong(SHIELD, player.level.getGameTime() + ticks);
    }

    public static boolean isShielded(LivingEntity entity) {
        long left = entity.getPersistentData().getLong(SHIELD) - entity.level.getGameTime();
        return left > 0 && left <= 200;
    }

    public static boolean isLumos(PlayerEntity player) {
        return player.getPersistentData().getBoolean("hpwand_lumos");
    }

    public static void setLumos(PlayerEntity player, boolean on) {
        player.getPersistentData().putBoolean("hpwand_lumos", on);
    }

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
}
