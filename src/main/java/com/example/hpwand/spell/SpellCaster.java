package com.example.hpwand.spell;

import com.example.hpwand.wand.WandType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;

public final class SpellCaster {
    private static final double RANGE = 20.0D;

    private SpellCaster() {
    }

    public static void cast(ServerWorld world, PlayerEntity player, Spell spell, WandType type) {
        if (spell == Spell.PROTEGO) {
            PlayerMagic.raiseShield(player, 100);
            sound(world, player, SoundEvents.BEACON_ACTIVATE, 1.6F);
        } else {
            expelliarmus(world, player, type);
        }
    }

    private static void expelliarmus(ServerWorld world, PlayerEntity player, WandType type) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getLookAngle();
        Vector3d end = eye.add(look.scale(RANGE));
        end = world.clip(new RayTraceContext(eye, end, RayTraceContext.BlockMode.COLLIDER,
                RayTraceContext.FluidMode.NONE, player)).getLocation();

        LivingEntity target = null;
        double best = eye.distanceToSqr(end);
        AxisAlignedBB area = new AxisAlignedBB(eye, end).inflate(1.0D);
        for (LivingEntity candidate : world.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive() && !e.isSpectator())) {
            Optional<Vector3d> hit = candidate.getBoundingBox().inflate(0.3D).clip(eye, end);
            if (hit.isPresent() && eye.distanceToSqr(hit.get()) < best) {
                best = eye.distanceToSqr(hit.get());
                target = candidate;
            }
        }

        beam(world, eye.add(look.scale(1.0D)).add(0.0D, -0.25D, 0.0D), eye.add(look.scale(Math.sqrt(best))));
        sound(world, player, SoundEvents.FIREWORK_ROCKET_BLAST, 1.3F);
        if (target != null) {
            hit(world, player, target, look, type);
        }
    }

    private static void beam(ServerWorld world, Vector3d from, Vector3d to) {
        RedstoneParticleData red = new RedstoneParticleData(1.0F, 0.05F, 0.05F, 1.0F);
        Vector3d line = to.subtract(from);
        int steps = (int) (line.length() * 5.0D) + 1;
        for (int i = 0; i <= steps; i++) {
            Vector3d p = from.add(line.scale((double) i / steps));
            world.sendParticles(red, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void hit(ServerWorld world, PlayerEntity player, LivingEntity target,
                            Vector3d look, WandType type) {
        if (target instanceof PlayerEntity && !player.canHarmPlayer((PlayerEntity) target)) {
            return;
        }
        world.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6D), target.getZ(),
                20, 0.3D, 0.3D, 0.3D, 0.2D);
        if (PlayerMagic.isShielded(target)) {
            sound(world, target, SoundEvents.SHIELD_BLOCK, 1.0F);
            return;
        }
        ItemStack held = target.getMainHandItem();
        if (!held.isEmpty()) {
            ItemEntity dropped = target.spawnAtLocation(held.copy());
            if (dropped != null) {
                dropped.setPickUpDelay(60);
                dropped.setDeltaMovement(look.x * 0.4D, 0.3D, look.z * 0.4D);
                target.setItemInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            }
        }
        target.hurt(DamageSource.indirectMagic(player, player), 10.0F * type.power);
        target.knockback(0.6F, -look.x, -look.z);
    }

    private static void sound(ServerWorld world, LivingEntity at, SoundEvent sound, float pitch) {
        world.playSound(null, at.getX(), at.getY(), at.getZ(), sound, SoundCategory.PLAYERS, 0.8F, pitch);
    }
}
