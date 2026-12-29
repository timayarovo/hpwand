package com.example.hpwand.wand;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

public class WandItem extends Item {
    private final WandType type;

    public WandItem(WandType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world instanceof ServerWorld) {
            Vector3d tip = player.getEyePosition(1.0F).add(player.getLookAngle().scale(1.2D));
            ((ServerWorld) world).sendParticles(ParticleTypes.ENCHANT,
                    tip.x, tip.y, tip.z, 25, 0.15D, 0.15D, 0.15D, 0.3D);
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EVOKER_CAST_SPELL, SoundCategory.PLAYERS, 0.6F, 1.4F);
            player.getCooldowns().addCooldown(this, Math.round(20 * type.cooldown));
        }
        player.swing(hand);
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("tooltip.hpwand." + type.id).withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("tooltip.hpwand.mana", type.manaBonus).withStyle(TextFormatting.BLUE));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return type == WandType.ELDER || super.isFoil(stack);
    }
}
