package com.example.hpwand.client;

import net.minecraft.client.Minecraft;

public final class ClientHooks {
    private ClientHooks() {
    }

    public static void openBook() {
        Minecraft.getInstance().setScreen(new BookScreen());
    }
}
