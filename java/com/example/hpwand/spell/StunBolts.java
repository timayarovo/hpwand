package com.example.hpwand.spell;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.wand.WandType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/** Flying stun bolts, simulated on the server. */
@Mod.EventBusSubscriber(modid = HpWandMod.MOD_ID)
public final class StunBolts {
    private static final List<Bolt> BOLTS = new ArrayList<>();

    private static final class Bolt {
        ServerWorld world;
        PlayerEntity owner;
        WandType type;
        Vector3d pos;
        Vector3d step;
        int life = 16;
    }

    private StunBolts() {
    }

    public static void fire(ServerWorld world, PlayerEntity player, WandType type) {
        Bolt bolt = new Bolt();
        bolt.world = world;
        bolt.owner = player;
        bolt.type = type;
        bolt.pos = player.getEyePosition(1.0F).add(0.0D, -0.2D, 0.0D);
        bolt.step = player.getLookAngle().scale(1.0D);
        BOLTS.add(bolt);
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isClientSide) {
            return;
        }
        Iterator<Bolt> it = BOLTS.iterator();
        while (it.hasNext()) {
            Bolt bolt = it.next();
            if (bolt.world == event.world && !advance(bolt)) {
                it.remove();
            }
        }
    }

    private static boolean advance(Bolt bolt) {
        Vector3d end = bolt.pos.add(bolt.step);
        RayTraceResult wall = bolt.world.clip(new RayTraceContext(bolt.pos, end,
                RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, bolt.owner));
        boolean blocked = wall.getType() != RayTraceResult.Type.MISS;
        if (blocked) {
            end = wall.getLocation();
        }
        for (LivingEntity target : bolt.world.getEntitiesOfClass(LivingEntity.class,
                new AxisAlignedBB(bolt.pos, end).inflate(1.0D), e -> e != bolt.owner && e.isAlive())) {
            Optional<Vector3d> hit = target.getBoundingBox().inflate(0.3D).clip(bolt.pos, end);
            if (hit.isPresent()) {
                stun(bolt, target);
                return false;
            }
        }
        RedstoneParticleData red = new RedstoneParticleData(1.0F, 0.02F, 0.02F, 1.5F);
        RedstoneParticleData white = new RedstoneParticleData(1.0F, 0.95F, 0.95F, 0.8F);
        bolt.world.sendParticles(red, end.x, end.y, end.z, 14, 0.12D, 0.12D, 0.12D, 0.0D);
        bolt.world.sendParticles(white, end.x, end.y, end.z, 5, 0.02D, 0.02D, 0.02D, 0.0D);
        for (int i = 0; i < 4; i++) {
            Vector3d p = bolt.pos.add(end.subtract(bolt.pos).scale(i / 4.0D));
            bolt.world.sendParticles(red, p.x, p.y, p.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
        }
        if (blocked) {
            flash(bolt.world, end);
        }
        bolt.pos = end;
        return !blocked && --bolt.life > 0;
    }

    private static void stun(Bolt bolt, LivingEntity target) {
        if (PlayerMagic.isShielded(target)
                || target instanceof PlayerEntity && !bolt.owner.canHarmPlayer((PlayerEntity) target)) {
            return;
        }
        target.hurt(DamageSource.indirectMagic(bolt.owner, bolt.owner), 3.0F * bolt.type.power);
        Stun.apply(target, 50);
        flash(bolt.world, target.position().add(0.0D, target.getBbHeight() * 0.7D, 0.0D));
    }

    private static void flash(ServerWorld world, Vector3d at) {
        RedstoneParticleData red = new RedstoneParticleData(1.0F, 0.05F, 0.05F, 2.5F);
        world.sendParticles(red, at.x, at.y, at.z, 40, 0.35D, 0.35D, 0.35D, 0.0D);
    }
}
