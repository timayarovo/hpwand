package com.example.hpwand.spell;

import com.example.hpwand.HpWandMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Timed stun. The end time is saved with the entity, so it always wears off. */
@Mod.EventBusSubscriber(modid = HpWandMod.MOD_ID)
public final class Stun {
    private static final String UNTIL = "hpwand_stun_until";
    private static final String HAD_NO_AI = "hpwand_had_no_ai";

    private Stun() {
    }

    public static boolean isStunned(LivingEntity entity) {
        return entity.getPersistentData().getLong(UNTIL) > entity.level.getGameTime();
    }

    public static void apply(LivingEntity target, int ticks) {
        CompoundNBT data = target.getPersistentData();
        if (target instanceof MobEntity) {
            MobEntity mob = (MobEntity) target;
            if (!data.contains(UNTIL)) {
                data.putBoolean(HAD_NO_AI, mob.isNoAi());
            }
            mob.getNavigation().stop();
            mob.setNoAi(true);
        } else if (target instanceof PlayerEntity) {
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, ticks, 20));
            target.addEffect(new EffectInstance(Effects.JUMP, ticks, 128));
        }
        data.putLong(UNTIL, target.level.getGameTime() + ticks);
    }

    @SubscribeEvent
    public static void onUpdate(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        CompoundNBT data = entity.getPersistentData();
        if (entity.level.isClientSide || !data.contains(UNTIL)) {
            return;
        }
        if (isStunned(entity)) {
            if (entity instanceof CreeperEntity) {
                ((CreeperEntity) entity).setSwellDir(-1);
            }
            return;
        }
        if (entity instanceof MobEntity) {
            ((MobEntity) entity).setNoAi(data.getBoolean(HAD_NO_AI));
        }
        data.remove(UNTIL);
        data.remove(HAD_NO_AI);
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (event.getSource().getDirectEntity() instanceof LivingEntity
                && isStunned((LivingEntity) event.getSource().getDirectEntity())) {
            event.setCanceled(true);
        }
    }
}
