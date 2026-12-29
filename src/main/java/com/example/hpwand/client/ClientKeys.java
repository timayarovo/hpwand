package com.example.hpwand.client;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.wand.WandItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = HpWandMod.MOD_ID, value = Dist.CLIENT)
public final class ClientKeys {
    public static final KeyBinding MENU = new KeyBinding("key.hpwand.menu", GLFW.GLFW_KEY_R, "key.categories.hpwand");

    private ClientKeys() {
    }

    @SubscribeEvent
    public static void onKey(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.screen == null && MENU.consumeClick()
                && (mc.player.getMainHandItem().getItem() instanceof WandItem
                || mc.player.getOffhandItem().getItem() instanceof WandItem)) {
            mc.setScreen(new RadialScreen());
        }
    }
}
