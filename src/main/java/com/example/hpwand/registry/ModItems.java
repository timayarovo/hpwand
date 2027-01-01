package com.example.hpwand.registry;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.item.ManaBookItem;
import com.example.hpwand.item.ScrollItem;
import com.example.hpwand.item.SpellBookItem;
import com.example.hpwand.spell.Spell;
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

    public static final RegistryObject<Item> SPELL_BOOK = ITEMS.register("spell_book",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_EXPELLIARMUS = ITEMS.register("scroll_expelliarmus",
            () -> new ScrollItem(Spell.EXPELLIARMUS, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_INCENDIO = ITEMS.register("scroll_incendio",
            () -> new ScrollItem(Spell.INCENDIO, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_STUPEFY = ITEMS.register("scroll_stupefy",
            () -> new ScrollItem(Spell.STUPEFY, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_ACCIO = ITEMS.register("scroll_accio",
            () -> new ScrollItem(Spell.ACCIO, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_LEVIOSA = ITEMS.register("scroll_leviosa",
            () -> new ScrollItem(Spell.LEVIOSA, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_AVADA = ITEMS.register("scroll_avada",
            () -> new ScrollItem(Spell.AVADA, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> MANA_BOOK_1 = ITEMS.register("mana_book_1",
            () -> new ManaBookItem(1, 50, Integer.MAX_VALUE, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> MANA_BOOK_2 = ITEMS.register("mana_book_2",
            () -> new ManaBookItem(2, 75, Integer.MAX_VALUE, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> MANA_BOOK_3 = ITEMS.register("mana_book_3",
            () -> new ManaBookItem(3, 150, 2, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> MANA_BOOK_4 = ITEMS.register("mana_book_4",
            () -> new ManaBookItem(4, 200, 1, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> MANA_BOOK_5 = ITEMS.register("mana_book_5",
            () -> new ManaBookItem(5, 300, 1, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_ALOHOMORA = ITEMS.register("scroll_alohomora",
            () -> new ScrollItem(Spell.ALOHOMORA, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_REPARO = ITEMS.register("scroll_reparo",
            () -> new ScrollItem(Spell.REPARO, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_AGUAMENTI = ITEMS.register("scroll_aguamenti",
            () -> new ScrollItem(Spell.AGUAMENTI, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_APPARITION = ITEMS.register("scroll_apparition",
            () -> new ScrollItem(Spell.APPARITION, new Item.Properties().stacksTo(16).tab(TAB)));
    public static final RegistryObject<Item> SCROLL_PETRIFICUS = ITEMS.register("scroll_petrificus",
            () -> new ScrollItem(Spell.PETRIFICUS, new Item.Properties().stacksTo(16).tab(TAB)));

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
