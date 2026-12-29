package com.example.hpwand.network;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.spell.PlayerMagic;
import com.example.hpwand.spell.Spell;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public final class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HpWandMod.MOD_ID, "main"), () -> "1", "1"::equals, "1"::equals);

    private Network() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, Integer.class,
                (index, buffer) -> buffer.writeVarInt(index),
                buffer -> buffer.readVarInt(),
                (index, context) -> {
                    context.get().enqueueWork(() -> {
                        ServerPlayerEntity player = context.get().getSender();
                        if (player != null && index >= 0 && index < Spell.values().length) {
                            PlayerMagic.select(player, index);
                            player.displayClientMessage(new TranslationTextComponent("message.hpwand.selected",
                                    new TranslationTextComponent(Spell.values()[index].key)), true);
                        }
                    });
                    context.get().setPacketHandled(true);
                });
    }

    public static void selectSpell(int index) {
        CHANNEL.sendToServer(Integer.valueOf(index));
    }
}
