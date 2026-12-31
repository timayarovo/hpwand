package com.example.hpwand.registry;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.table.WandTableContainer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModContainers {
    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, HpWandMod.MOD_ID);

    public static final RegistryObject<ContainerType<WandTableContainer>> WAND_TABLE = CONTAINERS.register(
            "wand_table", () -> IForgeContainerType.create(
                    (id, inventory, data) -> new WandTableContainer(id, inventory)));

    private ModContainers() {
    }
}
