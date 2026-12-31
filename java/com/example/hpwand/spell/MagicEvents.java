package com.example.hpwand.spell;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.network.Network;
import com.example.hpwand.registry.ModBlocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import com.example.hpwand.wand.WandItem;
import com.example.hpwand.wand.WandType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HpWandMod.MOD_ID)
public final class MagicEvents {
    private MagicEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.side.isServer()) {
            return;
        }
        PlayerEntity player = event.player;
        if (PlayerMagic.isShielded(player) && player.tickCount % 4 == 0) {
            drawShield((ServerWorld) player.level, player);
        }
        if (PlayerMagic.isLumos(player)) {
            updateLumos((ServerWorld) player.level, player);
        }
        if (player.tickCount % 10 != 0) {
            return;
        }
        Item item = player.getMainHandItem().getItem();
        if (!(item instanceof WandItem)) {
            item = player.getOffhandItem().getItem();
        }
        boolean holding = item instanceof WandItem;
        WandType type = holding ? ((WandItem) item).getType() : WandType.OAK;
        Network.sync((ServerPlayerEntity) player);
        int max = PlayerMagic.maxMana(player, type);
        float mana = PlayerMagic.getMana(player, type);
        if (mana < max) {
            float gain = Math.max(2.0F, PlayerMagic.baseMana(player) / 60.0F) * type.regen;
            mana = Math.min(max, mana + gain);
            PlayerMagic.setMana(player, mana);
        }
        if (holding) {
            TranslationTextComponent name = new TranslationTextComponent(PlayerMagic.getSpell(player).key);
            int left = PlayerMagic.cooldownLeft(player, PlayerMagic.getSpell(player));
            if (left > 0) {
                name = new TranslationTextComponent("hud.hpwand.cooldown", name, (left + 19) / 20);
            }
            player.displayClientMessage(new TranslationTextComponent("hud.hpwand", name, (int) mana, max), true);
        }
    }

    private static void updateLumos(ServerWorld world, PlayerEntity player) {
        if (!(player.getMainHandItem().getItem() instanceof WandItem
                || player.getOffhandItem().getItem() instanceof WandItem) || !player.isAlive()) {
            PlayerMagic.setLumos(player, false);
            return;
        }
        BlockPos pos = new BlockPos(player.getEyePosition(1.0F));
        if (world.isEmptyBlock(pos)) {
            world.setBlockAndUpdate(pos, ModBlocks.LUMOS_LIGHT.get().defaultBlockState());
        }
        if (player.tickCount % 4 == 0) {
            Vector3d tip = player.getEyePosition(1.0F).add(player.getLookAngle().scale(1.0D));
            world.sendParticles(ParticleTypes.END_ROD, tip.x, tip.y - 0.3D, tip.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            world.sendParticles(new RedstoneParticleData(0.6F, 0.75F, 1.0F, 0.7F),
                    tip.x, tip.y - 0.3D, tip.z, 4, 0.1D, 0.1D, 0.1D, 0.0D);
        }
    }

    private static void drawShield(ServerWorld world, PlayerEntity player) {
        RedstoneParticleData gold = new RedstoneParticleData(1.0F, 0.82F, 0.3F, 0.8F);
        double spin = player.tickCount * 0.05D;
        for (int ring = 1; ring < 8; ring++) {
            double polar = Math.PI * ring / 8.0D;
            for (int i = 0; i < 16; i++) {
                double angle = spin + Math.PI * 2.0D * i / 16.0D;
                world.sendParticles(gold,
                        player.getX() + 1.5D * Math.sin(polar) * Math.cos(angle),
                        player.getY() + 1.0D + 1.5D * Math.cos(polar),
                        player.getZ() + 1.5D * Math.sin(polar) * Math.sin(angle),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (!event.getEntityLiving().level.isClientSide
                && PlayerMagic.isShielded(event.getEntityLiving())
                && event.getSource().getEntity() != null) {
            event.setCanceled(true);
            event.getEntityLiving().level.playSound(null, event.getEntityLiving().blockPosition(),
                    SoundEvents.SHIELD_BLOCK, SoundCategory.PLAYERS, 0.8F, 1.2F);
        }
    }
}
