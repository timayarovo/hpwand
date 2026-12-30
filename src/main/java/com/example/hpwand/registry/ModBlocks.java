package com.example.hpwand.registry;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.block.LumosLightBlock;
import com.example.hpwand.block.WandTableBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, HpWandMod.MOD_ID);

    public static final RegistryObject<Block> WAND_TABLE = BLOCKS.register("wand_table",
            () -> new WandTableBlock(AbstractBlock.Properties.of(Material.WOOD).strength(2.5F).sound(SoundType.WOOD)));

    public static final RegistryObject<Block> LUMOS_LIGHT = BLOCKS.register("lumos_light",
            () -> new LumosLightBlock(AbstractBlock.Properties.of(Material.AIR)
                    .noCollission().noDrops().lightLevel(state -> 14)));

    private ModBlocks() {
    }
}
