package com.example.hpwand.spell;

import com.example.hpwand.wand.WandType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.monster.ElderGuardianEntity;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.block.Blocks;
import net.minecraft.world.GameRules;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

public final class SpellCaster {
    private static final double RANGE = 20.0D;

    private SpellCaster() {
    }

    public static boolean cast(ServerWorld world, PlayerEntity player, Spell spell, WandType type) {
        switch (spell) {
            case PROTEGO:
                PlayerMagic.raiseShield(player, 100);
                sound(world, player, SoundEvents.BEACON_ACTIVATE, 1.6F);
                break;
            case EXPELLIARMUS:
                expelliarmus(world, player, type);
                break;
            case LUMOS:
                PlayerMagic.setLumos(player, !PlayerMagic.isLumos(player));
                sound(world, player, SoundEvents.FLINTANDSTEEL_USE, 1.8F);
                break;
            case ALOHOMORA:
                return Charms.alohomora(world, player);
            case REPARO:
                return Charms.reparo(world, player);
            case AGUAMENTI:
                return Charms.aguamenti(world, player);
            case APPARITION:
                return Charms.apparition(world, player);
            case PETRIFICUS:
                return Charms.petrificus(world, player);
            case ACCIO:
                return Telekinesis.accio(world, player);
            case LEVIOSA:
                return Telekinesis.lift(world, player);
            case AVADA:
                avada(world, player);
                break;
            case INCENDIO:
                incendio(world, player, type);
                break;
            default:
                StunBolts.fire(world, player, type);
                sound(world, player, SoundEvents.EVOKER_CAST_SPELL, 0.8F);
        }
        return true;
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

    private static void avada(ServerWorld world, PlayerEntity player) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getLookAngle();
        Vector3d end = world.clip(new RayTraceContext(eye, eye.add(look.scale(30.0D)),
                RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, player)).getLocation();
        LivingEntity target = null;
        double best = eye.distanceToSqr(end);
        for (LivingEntity candidate : world.getEntitiesOfClass(LivingEntity.class,
                new AxisAlignedBB(eye, end).inflate(1.0D),
                e -> e != player && e.isAlive() && !e.isSpectator())) {
            Optional<Vector3d> hit = candidate.getBoundingBox().inflate(0.3D).clip(eye, end);
            if (hit.isPresent() && eye.distanceToSqr(hit.get()) < best) {
                best = eye.distanceToSqr(hit.get());
                target = candidate;
            }
        }
        Vector3d from = eye.add(look.scale(1.0D)).add(0.0D, -0.25D, 0.0D);
        Vector3d line = eye.add(look.scale(Math.sqrt(best))).subtract(from);
        RedstoneParticleData glow = new RedstoneParticleData(0.1F, 1.0F, 0.15F, 1.4F);
        RedstoneParticleData core = new RedstoneParticleData(0.0F, 0.35F, 0.05F, 1.0F);
        int steps = (int) (line.length() * 6.0D) + 1;
        for (int i = 0; i <= steps; i++) {
            Vector3d p = from.add(line.scale((double) i / steps));
            world.sendParticles(core, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            world.sendParticles(glow, p.x, p.y, p.z, 2, 0.08D, 0.08D, 0.08D, 0.0D);
        }
        sound(world, player, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.4F);
        if (target == null || target instanceof PlayerEntity && !player.canHarmPlayer((PlayerEntity) target)) {
            return;
        }
        world.sendParticles(glow, target.getX(), target.getY(0.5D), target.getZ(), 40, 0.4D, 0.5D, 0.4D, 0.0D);
        if (PlayerMagic.isShielded(target)) {
            sound(world, target, SoundEvents.SHIELD_BLOCK, 0.8F);
            return;
        }
        float damage = 1000000.0F;
        if (target instanceof PlayerEntity) {
            damage = 10.0F;
        } else if (target instanceof EnderDragonEntity) {
            damage = target.getMaxHealth() * 2.0F; // body hits are divided by four
        } else if (target instanceof WitherEntity || target instanceof ElderGuardianEntity) {
            damage = target.getMaxHealth() * 0.5F;
        }
        target.hurt(DamageSource.indirectMagic(player, player), damage);
    }

    private static void incendio(ServerWorld world, PlayerEntity player, WandType type) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getLookAngle();
        BlockRayTraceResult block = world.clip(new RayTraceContext(eye, eye.add(look.scale(5.0D)),
                RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, player));
        double length = Math.sqrt(eye.distanceToSqr(block.getLocation()));
        Vector3d tip = eye.add(look.scale(0.8D)).add(0.0D, -0.25D, 0.0D);
        RedstoneParticleData red = new RedstoneParticleData(1.0F, 0.15F, 0.0F, 1.2F);
        RedstoneParticleData yellow = new RedstoneParticleData(1.0F, 0.85F, 0.1F, 0.9F);
        Random random = world.getRandom();
        for (int i = 0; i < 90; i++) {
            Vector3d dir = look.add((random.nextDouble() - 0.5D) * 0.25D,
                    (random.nextDouble() - 0.5D) * 0.25D, (random.nextDouble() - 0.5D) * 0.25D);
            // count 0 makes the offsets act as velocity, so the flames travel forward
            world.sendParticles(ParticleTypes.FLAME, tip.x, tip.y, tip.z, 0, dir.x, dir.y, dir.z,
                    length * (0.04D + random.nextDouble() * 0.06D));
            Vector3d p = tip.add(dir.scale(random.nextDouble() * Math.max(0.0D, length - 1.0D)));
            world.sendParticles(i % 2 == 0 ? red : yellow, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        Vector3d end = block.getLocation();
        world.sendParticles(ParticleTypes.LAVA, end.x, end.y, end.z, 8, 0.2D, 0.2D, 0.2D, 0.0D);
        for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(length), e -> e != player && e.isAlive())) {
            Vector3d to = target.getBoundingBox().getCenter().subtract(eye);
            if (to.length() > length + 0.5D || to.normalize().dot(look) < 0.9D || !player.canSee(target)
                    || PlayerMagic.isShielded(target)
                    || target instanceof PlayerEntity && !player.canHarmPlayer((PlayerEntity) target)) {
                continue;
            }
            target.setSecondsOnFire(5);
            target.hurt(DamageSource.indirectMagic(player, player), 4.0F * type.power);
        }
        if (block.getType() == RayTraceResult.Type.BLOCK && player.mayBuild()
                && world.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
            BlockPos pos = block.getBlockPos().relative(block.getDirection());
            if (world.isEmptyBlock(pos) && Blocks.FIRE.defaultBlockState().canSurvive(world, pos)) {
                world.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
            }
        }
        sound(world, player, SoundEvents.FIRECHARGE_USE, 1.0F);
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
                dropped.setDeltaMovement(look.x * 0.8D, 0.45D, look.z * 0.8D);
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
