package com.example.hpwand.registry;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.wand.WandItem;
import com.example.hpwand.wand.WandType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HpWandMod.MOD_ID);

    public static final ItemGroup TAB = new ItemGroup("hpwand") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(HOLLY_WAND.get());
        }
    };

    public static final RegistryObject<Item> OAK_WAND = wand(WandType.OAK);
    public static final RegistryObject<Item> HOLLY_WAND = wand(WandType.HOLLY);
    public static final RegistryObject<Item> VINE_WAND = wand(WandType.VINE);
    public static final RegistryObject<Item> YEW_WAND = wand(WandType.YEW);
    public static final RegistryObject<Item> ELDER_WAND = wand(WandType.ELDER);
    public static final RegistryObject<Item> PHOENIX_FEATHER = material("phoenix_feather");
    public static final RegistryObject<Item> DRAGON_HEARTSTRING = material("dragon_heartstring");
    public static final RegistryObject<Item> UNICORN_HAIR = material("unicorn_hair");
    public static final RegistryObject<Item> THESTRAL_HAIR = material("thestral_hair");
    public static final RegistryObject<Item> ELDER_WOOD = material("elder_wood");
    public static final RegistryObject<Item> ANCIENT_RELIC = material("ancient_relic");

    public static final RegistryObject<Item> WAND_TABLE = ITEMS.register("wand_table",
            () -> new BlockItem(ModBlocks.WAND_TABLE.get(), new Item.Properties().tab(TAB)));

    private static RegistryObject<Item> wand(WandType type) {
        return ITEMS.register(type.id, () -> new WandItem(type,
                new Item.Properties().stacksTo(1).rarity(type.rarity).tab(TAB)));
    }

    private static RegistryObject<Item> material(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties().tab(TAB)));
    }

    private ModItems() {
    }
}
