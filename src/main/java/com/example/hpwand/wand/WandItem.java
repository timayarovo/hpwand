package com.example.hpwand.wand;

import com.example.hpwand.spell.PlayerMagic;
import com.example.hpwand.spell.Spell;
import com.example.hpwand.spell.Stun;
import com.example.hpwand.spell.SpellCaster;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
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

    public WandType getType() {
        return type;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world instanceof ServerWorld) {
            if (Stun.isStunned(player)) {
                return ActionResult.fail(stack);
            }
            if (player.isShiftKeyDown()) {
                Spell next = PlayerMagic.nextSpell(player);
                player.displayClientMessage(new TranslationTextComponent("message.hpwand.selected",
                        new TranslationTextComponent(next.key)), true);
                return ActionResult.sidedSuccess(stack, false);
            }
            int left = PlayerMagic.cooldownLeft(player);
            if (left > 0) {
                player.displayClientMessage(new TranslationTextComponent("message.hpwand.cooldown",
                        (left + 19) / 20), true);
                return ActionResult.fail(stack);
            }
            Spell spell = PlayerMagic.getSpell(player);
            float mana = PlayerMagic.getMana(player, type);
            if (mana < spell.cost) {
                player.displayClientMessage(new TranslationTextComponent("message.hpwand.no_mana"), true);
                return ActionResult.fail(stack);
            }
            PlayerMagic.setMana(player, mana - spell.cost);
            SpellCaster.cast((ServerWorld) world, player, spell, type);
            PlayerMagic.startCooldown(player, Math.round(spell.cooldownTicks * type.cooldown));
            player.swing(hand, true);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("tooltip.hpwand." + type.id).withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("tooltip.hpwand.switch").withStyle(TextFormatting.DARK_GRAY));
        lines.add(new TranslationTextComponent("tooltip.hpwand.mana", type.manaBonus).withStyle(TextFormatting.BLUE));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return type == WandType.ELDER || super.isFoil(stack);
    }
}
