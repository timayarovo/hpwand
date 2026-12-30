package com.example.hpwand;

import com.example.hpwand.network.Network;
import com.example.hpwand.registry.ModBlocks;
import com.example.hpwand.registry.ModContainers;
import com.example.hpwand.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HpWandMod.MOD_ID)
public class HpWandMod {
    public static final String MOD_ID = "hpwand";

    public HpWandMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModContainers.CONTAINERS.register(bus);
        Network.register();
    }
}
