package com.example.hpwand.spell;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.wand.WandItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Accio and Wingardium Leviosa, both simulated on the server. */
@Mod.EventBusSubscriber(modid = HpWandMod.MOD_ID)
public final class Telekinesis {
    private static final Map<UUID, Pull> PULLS = new HashMap<>();
    private static final Map<UUID, Lift> LIFTS = new HashMap<>();

    private static final class Pull {
        final List<ItemEntity> items = new ArrayList<>();
        int ticks = 60;
    }

    private static final class Lift {
        Entity target;
        double distance;
        int ticks = 240;
    }

    private Telekinesis() {
    }

    private static boolean aimedAt(PlayerEntity player, Entity entity, double range) {
        Vector3d to = entity.getBoundingBox().getCenter().subtract(player.getEyePosition(1.0F));
        return to.length() <= range && to.normalize().dot(player.getLookAngle()) > 0.95D && player.canSee(entity);
    }

    public static boolean accio(ServerWorld world, PlayerEntity player) {
        Pull pull = new Pull();
        List<ItemEntity> near = world.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(15.0D),
                e -> e.isAlive() && player.canSee(e) && player.distanceTo(e) <= 15.0F);
        for (ItemEntity aimed : near) {
            if (aimedAt(player, aimed, 15.0D)) {
                for (ItemEntity other : near) {
                    if (other.distanceTo(aimed) < 3.0F && !pull.items.contains(other)) {
                        pull.items.add(other);
                    }
                }
            }
        }
        if (pull.items.isEmpty()) {
            return false;
        }
        PULLS.put(player.getUUID(), pull);
        world.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL,
                SoundCategory.PLAYERS, 0.8F, 1.5F);
        return true;
    }

    public static boolean lift(ServerWorld world, PlayerEntity player) {
        Entity best = null;
        for (Entity e : world.getEntities(player, player.getBoundingBox().inflate(15.0D),
                c -> (c instanceof ItemEntity || c instanceof LivingEntity) && c.isAlive()
                        && !c.isSpectator() && aimedAt(player, c, 15.0D))) {
            if (best == null || player.distanceTo(e) < player.distanceTo(best)) {
                best = e;
            }
        }
        if (best == null || !liftable(player, best)) {
            return false;
        }
        Lift lift = new Lift();
        lift.target = best;
        lift.distance = Math.max(3.0D, Math.min(8.0D, player.distanceTo(best)));
        LIFTS.put(player.getUUID(), lift);
        world.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_MIRROR,
                SoundCategory.PLAYERS, 0.8F, 1.4F);
        return true;
    }

    private static boolean liftable(PlayerEntity player, Entity target) {
        if (!(target instanceof LivingEntity)) {
            return true;
        }
        LivingEntity living = (LivingEntity) target;
        if (PlayerMagic.isShielded(living) || !living.canChangeDimensions() || living.getMaxHealth() > 60.0F) {
            return false;
        }
        return !(living instanceof PlayerEntity) || player.canHarmPlayer((PlayerEntity) living);
    }

    private static void sparkle(ServerWorld world, Entity e, float r, float g, float b, int count) {
        world.sendParticles(new RedstoneParticleData(r, g, b, 0.8F), e.getX(), e.getY(0.5D), e.getZ(),
                count, e.getBbWidth() * 0.5D, e.getBbHeight() * 0.4D, e.getBbWidth() * 0.5D, 0.0D);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.side.isServer()) {
            return;
        }
        PlayerEntity player = event.player;
        ServerWorld world = (ServerWorld) player.level;

        Pull pull = PULLS.get(player.getUUID());
        if (pull != null) {
            pull.items.removeIf(i -> !i.isAlive() || i.level != player.level || !player.canSee(i));
            for (ItemEntity item : pull.items) {
                Vector3d to = player.position().add(0.0D, 1.0D, 0.0D).subtract(item.position());
                item.setPickUpDelay(0);
                item.setDeltaMovement(to.normalize().scale(Math.min(0.6D, to.length())));
                item.hurtMarked = true;
                sparkle(world, item, 1.0F, 0.85F, 0.35F, 2);
            }
            if (pull.items.isEmpty() || --pull.ticks <= 0 || !player.isAlive()) {
                PULLS.remove(player.getUUID());
            }
        }

        Lift lift = LIFTS.get(player.getUUID());
        if (lift == null) {
            return;
        }
        Entity target = lift.target;
        boolean holding = player.isAlive() && player.isUsingItem()
                && player.getUseItem().getItem() instanceof WandItem && !Stun.isStunned(player);
        if (!holding || !target.isAlive() || target.level != player.level
                || player.distanceTo(target) > 20.0F || --lift.ticks <= 0) {
            if (target instanceof LivingEntity) {
                ((LivingEntity) target).addEffect(new EffectInstance(Effects.SLOW_FALLING, 80, 0));
            }
            if (player.isUsingItem() && player.getUseItem().getItem() instanceof WandItem) {
                player.stopUsingItem();
            }
            LIFTS.remove(player.getUUID());
            return;
        }
        Vector3d goal = player.getEyePosition(1.0F).add(player.getLookAngle().scale(lift.distance));
        goal = new Vector3d(goal.x, Math.min(goal.y, player.getY() + 5.0D), goal.z);
        Vector3d move = goal.subtract(target.position()).scale(0.25D);
        if (move.length() > 0.6D) {
            move = move.normalize().scale(0.6D);
        }
        target.setDeltaMovement(move);
        target.hurtMarked = true;
        target.fallDistance = 0.0F;
        sparkle(world, target, 0.45F, 0.75F, 1.0F, 4);
    }
}
