package com.example.hpwand.item;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.registry.ModItems;
import net.minecraft.loot.EmptyLootEntry;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.loot.LootPool;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Adds mana books and scrolls to vanilla structure chests. */
@Mod.EventBusSubscriber(modid = HpWandMod.MOD_ID)
public final class LootEvents {
    private LootEvents() {
    }

    @SubscribeEvent
    public static void onLoot(LootTableLoadEvent event) {
        if (!event.getName().getNamespace().equals("minecraft")) {
            return;
        }
        String path = event.getName().getPath();
        if (path.equals("chests/abandoned_mineshaft") || path.equals("chests/simple_dungeon")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_alohomora")
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_ALOHOMORA.get()).setWeight(15))
                    .add(EmptyLootEntry.emptyItem().setWeight(85)).build());
        }
        if (path.startsWith("chests/village/")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_reparo")
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_REPARO.get()).setWeight(15))
                    .add(EmptyLootEntry.emptyItem().setWeight(85)).build());
        }
        if (path.equals("chests/shipwreck_treasure") || path.equals("chests/shipwreck_supply") || path.equals("chests/desert_pyramid")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_aguamenti")
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_AGUAMENTI.get()).setWeight(15))
                    .add(EmptyLootEntry.emptyItem().setWeight(85)).build());
        }
        if (path.equals("chests/stronghold_corridor") || path.equals("chests/stronghold_library") || path.equals("chests/end_city_treasure")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_apparition")
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_APPARITION.get()).setWeight(15))
                    .add(EmptyLootEntry.emptyItem().setWeight(85)).build());
        }
        if (path.equals("chests/woodland_mansion") || path.equals("chests/pillager_outpost")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_petrificus")
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_PETRIFICUS.get()).setWeight(15))
                    .add(EmptyLootEntry.emptyItem().setWeight(85)).build());
        }
        if (path.equals("chests/abandoned_mineshaft") || path.equals("chests/simple_dungeon")
                || path.equals("chests/stronghold_corridor") || path.equals("chests/stronghold_library")
                || path.equals("chests/desert_pyramid") || path.equals("chests/jungle_temple")
                || path.equals("chests/woodland_mansion")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_books")
                    .add(ItemLootEntry.lootTableItem(ModItems.MANA_BOOK_1.get()).setWeight(15))
                    .add(ItemLootEntry.lootTableItem(ModItems.MANA_BOOK_2.get()).setWeight(10))
                    .add(EmptyLootEntry.emptyItem().setWeight(75)).build());
            event.getTable().addPool(LootPool.lootPool().name("hpwand_scrolls")
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_EXPELLIARMUS.get()).setWeight(5))
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_INCENDIO.get()).setWeight(5))
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_STUPEFY.get()).setWeight(5))
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_ACCIO.get()).setWeight(5))
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_LEVIOSA.get()).setWeight(5))
                    .add(EmptyLootEntry.emptyItem().setWeight(75)).build());
        } else if (path.startsWith("chests/bastion_")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_books")
                    .add(ItemLootEntry.lootTableItem(ModItems.MANA_BOOK_3.get()).setWeight(25))
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_AVADA.get()).setWeight(3))
                    .add(EmptyLootEntry.emptyItem().setWeight(72)).build());
        } else if (path.equals("chests/nether_bridge")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_books")
                    .add(ItemLootEntry.lootTableItem(ModItems.MANA_BOOK_4.get()).setWeight(20))
                    .add(EmptyLootEntry.emptyItem().setWeight(80)).build());
        } else if (path.equals("chests/end_city_treasure")) {
            event.getTable().addPool(LootPool.lootPool().name("hpwand_books")
                    .add(ItemLootEntry.lootTableItem(ModItems.MANA_BOOK_5.get()).setWeight(25))
                    .add(ItemLootEntry.lootTableItem(ModItems.SCROLL_AVADA.get()).setWeight(8))
                    .add(EmptyLootEntry.emptyItem().setWeight(67)).build());
        }
    }
}
