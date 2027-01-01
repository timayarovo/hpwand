package com.example.hpwand.spell;

import com.example.hpwand.wand.WandItem;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;

public final class Charms {
    private Charms() {
    }

    private static BlockRayTraceResult look(ServerWorld world, PlayerEntity player, double range) {
        Vector3d eye = player.getEyePosition(1.0F);
        return world.clip(new RayTraceContext(eye, eye.add(player.getLookAngle().scale(range)),
                RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.NONE, player));
    }

    private static void sound(ServerWorld world, PlayerEntity player, SoundEvent sound) {
        world.playSound(null, player.blockPosition(), sound, SoundCategory.PLAYERS, 0.9F, 1.2F);
    }

    public static boolean alohomora(ServerWorld world, PlayerEntity player) {
        BlockRayTraceResult hit = look(world, player, 8.0D);
        if (hit.getType() != RayTraceResult.Type.BLOCK || !player.mayBuild()) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        BlockState opened;
        if (state.getBlock() instanceof DoorBlock && !state.getValue(DoorBlock.OPEN)) {
            opened = state.cycle(DoorBlock.OPEN);
        } else if (state.getBlock() instanceof TrapDoorBlock && !state.getValue(TrapDoorBlock.OPEN)) {
            opened = state.cycle(TrapDoorBlock.OPEN);
        } else {
            return false;
        }
        world.setBlock(pos, opened, 10);
        world.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                15, 0.3D, 0.3D, 0.3D, 0.02D);
        sound(world, player, SoundEvents.IRON_DOOR_OPEN);
        return true;
    }

    public static boolean reparo(ServerWorld world, PlayerEntity player) {
        ItemStack stack = player.getMainHandItem().getItem() instanceof WandItem
                ? player.getOffhandItem() : player.getMainHandItem();
        if (stack.isEmpty() || !stack.isDamaged()) {
            return false;
        }
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - 200));
        world.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(0.6D), player.getZ(),
                20, 0.4D, 0.4D, 0.4D, 0.0D);
        sound(world, player, SoundEvents.ANVIL_USE);
        return true;
    }

    public static boolean aguamenti(ServerWorld world, PlayerEntity player) {
        BlockRayTraceResult hit = look(world, player, 6.0D);
        if (hit.getType() != RayTraceResult.Type.BLOCK || !player.mayBuild()) {
            return false;
        }
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (world.getBlockState(near).getBlock() == Blocks.FIRE) {
                world.removeBlock(near, false);
            }
        }
        for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, new AxisAlignedBB(pos).inflate(1.5D))) {
            entity.clearFire();
        }
        if (!world.dimensionType().ultraWarm() && world.isEmptyBlock(pos)) {
            world.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        }
        world.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                60, 0.6D, 0.4D, 0.6D, 0.1D);
        sound(world, player, SoundEvents.BUCKET_EMPTY);
        return true;
    }

    public static boolean apparition(ServerWorld world, PlayerEntity player) {
        Vector3d eye = player.getEyePosition(1.0F);
        double reach = Math.sqrt(eye.distanceToSqr(look(world, player, 10.0D).getLocation()));
        for (double d = reach; d >= 2.0D; d -= 0.5D) {
            Vector3d move = player.getLookAngle().scale(d);
            if (player.getY() + move.y > 1.0D
                    && world.noCollision(player, player.getBoundingBox().move(move.x, move.y, move.z))) {
                world.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY(0.5D), player.getZ(),
                        40, 0.3D, 0.8D, 0.3D, 0.3D);
                player.teleportTo(player.getX() + move.x, player.getY() + move.y, player.getZ() + move.z);
                player.fallDistance = 0.0F;
                sound(world, player, SoundEvents.ENDERMAN_TELEPORT);
                return true;
            }
        }
        return false;
    }

    public static boolean petrificus(ServerWorld world, PlayerEntity player) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d end = look(world, player, 16.0D).getLocation();
        LivingEntity target = null;
        double best = eye.distanceToSqr(end);
        for (LivingEntity candidate : world.getEntitiesOfClass(LivingEntity.class,
                new AxisAlignedBB(eye, end).inflate(1.0D), e -> e != player && e.isAlive() && !e.isSpectator())) {
            Optional<Vector3d> hit = candidate.getBoundingBox().inflate(0.3D).clip(eye, end);
            if (hit.isPresent() && eye.distanceToSqr(hit.get()) < best) {
                best = eye.distanceToSqr(hit.get());
                target = candidate;
            }
        }
        Vector3d line = player.getLookAngle().scale(Math.sqrt(best));
        RedstoneParticleData ice = new RedstoneParticleData(0.7F, 0.85F, 1.0F, 1.0F);
        for (double t = 1.0D / Math.max(1.0D, line.length()); t <= 1.0D; t += 0.2D / Math.max(1.0D, line.length())) {
            Vector3d p = eye.add(line.scale(t)).add(0.0D, -0.2D, 0.0D);
            world.sendParticles(ice, p.x, p.y, p.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        sound(world, player, SoundEvents.EVOKER_CAST_SPELL);
        if (target != null && target.canChangeDimensions() && !PlayerMagic.isShielded(target)
                && (!(target instanceof PlayerEntity) || player.canHarmPlayer((PlayerEntity) target))) {
            Stun.apply(target, 160);
        }
        return true;
    }
}
