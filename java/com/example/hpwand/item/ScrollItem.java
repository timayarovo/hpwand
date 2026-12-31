package com.example.hpwand.item;

import com.example.hpwand.spell.PlayerMagic;
import com.example.hpwand.spell.Spell;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ScrollItem extends Item {
    private final Spell spell;

    public ScrollItem(Spell spell, Properties properties) {
        super(properties);
        this.spell = spell;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide) {
            boolean learned = PlayerMagic.learn(player, spell);
            player.displayClientMessage(new TranslationTextComponent(
                    learned ? "message.hpwand.learned" : "message.hpwand.already",
                    new TranslationTextComponent(spell.key)), true);
            if (!learned) {
                return ActionResult.fail(stack);
            }
            world.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                    SoundCategory.PLAYERS, 0.8F, 1.3F);
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
