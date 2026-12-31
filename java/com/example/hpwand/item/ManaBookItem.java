package com.example.hpwand.item;

import com.example.hpwand.spell.PlayerMagic;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ManaBookItem extends Item {
    private final int level;
    private final int gain;
    private final int limit;

    public ManaBookItem(int level, int gain, int limit, Properties properties) {
        super(properties);
        this.level = level;
        this.gain = gain;
        this.limit = limit;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide) {
            String problem = PlayerMagic.baseMana(player) >= PlayerMagic.MAX_BASE_MANA ? "message.hpwand.mana_full"
                    : PlayerMagic.booksRead(player, level) >= limit ? "message.hpwand.book_limit" : null;
            if (problem != null) {
                player.displayClientMessage(new TranslationTextComponent(problem), true);
                return ActionResult.fail(stack);
            }
            PlayerMagic.readBook(player, level, gain);
            player.displayClientMessage(new TranslationTextComponent("message.hpwand.mana_up",
                    PlayerMagic.baseMana(player)), true);
            world.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
