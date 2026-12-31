package com.example.hpwand.network;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.spell.PlayerMagic;
import com.example.hpwand.spell.Spell;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public final class Network {
    private static final int TOGGLE = 100;
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HpWandMod.MOD_ID, "main"), () -> "2", "2"::equals, "2"::equals);

    private Network() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, Integer.class,
                (value, buffer) -> buffer.writeVarInt(value),
                buffer -> buffer.readVarInt(),
                (value, context) -> {
                    context.get().enqueueWork(() -> handle(context.get().getSender(), value));
                    context.get().setPacketHandled(true);
                });
        CHANNEL.registerMessage(1, SpellState.class,
                (state, buffer) -> {
                    buffer.writeVarInt(state.known);
                    buffer.writeVarInt(state.active);
                },
                buffer -> new SpellState(buffer.readVarInt(), buffer.readVarInt()),
                (state, context) -> {
                    context.get().enqueueWork(() -> {
                        ClientState.known = state.known;
                        ClientState.active = state.active;
                    });
                    context.get().setPacketHandled(true);
                });
    }

    private static void handle(ServerPlayerEntity player, int value) {
        int index = value % TOGGLE;
        if (player == null || value < 0 || index >= Spell.values().length) {
            return;
        }
        if (value >= TOGGLE) {
            PlayerMagic.toggle(player, index);
            sync(player);
        } else if ((PlayerMagic.active(player) & 1 << index) != 0) {
            PlayerMagic.select(player, index);
            player.displayClientMessage(new TranslationTextComponent("message.hpwand.selected",
                    new TranslationTextComponent(Spell.values()[index].key)), true);
        }
    }

    public static void sync(ServerPlayerEntity player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SpellState(PlayerMagic.known(player), PlayerMagic.active(player)));
    }

    public static void selectSpell(int index) {
        CHANNEL.sendToServer(Integer.valueOf(index));
    }

    public static void toggleSpell(int index) {
        CHANNEL.sendToServer(Integer.valueOf(TOGGLE + index));
    }
}
