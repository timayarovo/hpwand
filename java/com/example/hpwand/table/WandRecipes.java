package com.example.hpwand.table;

import com.example.hpwand.registry.ModItems;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Layout: catalyst wood catalyst / core empty core / rare wood rare. */
public final class WandRecipes {
    private WandRecipes() {
    }

    public static ItemStack find(IInventory grid) {
        ItemStack result = match(grid, Items.OAK_LOG, ModItems.UNICORN_HAIR.get(),
                Items.GOLD_INGOT, Items.GOLD_INGOT, ModItems.OAK_WAND.get());
        if (result.isEmpty()) {
            result = match(grid, Items.BIRCH_LOG, ModItems.PHOENIX_FEATHER.get(),
                    Items.EMERALD, Items.EMERALD, ModItems.HOLLY_WAND.get());
        }
        if (result.isEmpty()) {
            result = match(grid, Items.VINE, ModItems.DRAGON_HEARTSTRING.get(),
                    Items.EMERALD, Items.EMERALD, ModItems.VINE_WAND.get());
        }
        if (result.isEmpty()) {
            result = match(grid, Items.SPRUCE_LOG, ModItems.PHOENIX_FEATHER.get(),
                    Items.WITHER_SKELETON_SKULL, Items.OBSIDIAN, ModItems.YEW_WAND.get());
        }
        if (result.isEmpty()) {
            result = match(grid, ModItems.ELDER_WOOD.get(), ModItems.THESTRAL_HAIR.get(),
                    ModItems.ANCIENT_RELIC.get(), Items.DIAMOND, ModItems.ELDER_WAND.get());
        }
        return result;
    }

    private static boolean is(IInventory grid, int slot, Item item) {
        return grid.getItem(slot).getItem() == item;
    }

    private static ItemStack match(IInventory grid, Item wood, Item core, Item left, Item right, Item wand) {
        boolean ok = is(grid, 0, Items.LAPIS_LAZULI) && is(grid, 2, Items.LAPIS_LAZULI)
                && is(grid, 1, wood) && is(grid, 7, wood)
                && is(grid, 3, core) && is(grid, 5, core)
                && is(grid, 6, left) && is(grid, 8, right)
                && grid.getItem(4).isEmpty();
        return ok ? new ItemStack(wand) : ItemStack.EMPTY;
    }
}
