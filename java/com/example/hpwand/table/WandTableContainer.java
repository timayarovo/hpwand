package com.example.hpwand.table;

import com.example.hpwand.registry.ModBlocks;
import com.example.hpwand.registry.ModContainers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;

public class WandTableContainer extends Container {
    private final Inventory grid = new Inventory(9);
    private final IWorldPosCallable access;

    public WandTableContainer(int id, PlayerInventory inventory) {
        this(id, inventory, IWorldPosCallable.NULL);
    }

    public WandTableContainer(int id, PlayerInventory inventory, IWorldPosCallable access) {
        super(ModContainers.WAND_TABLE.get(), id);
        this.access = access;
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(grid, i, 13 + i % 3 * 18, 33 + i / 3 * 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 35 + col * 18, 112 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 35 + col * 18, 170));
        }
    }

    public ItemStack preview() {
        return WandRecipes.find(grid);
    }

    @Override
    public boolean clickMenuButton(PlayerEntity player, int button) {
        ItemStack result = preview();
        if (button != 0 || result.isEmpty()) {
            return false;
        }
        for (int i = 0; i < 9; i++) {
            grid.removeItem(i, 1);
        }
        if (!player.inventory.add(result)) {
            player.drop(result, false);
        }
        player.level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundCategory.BLOCKS, 1.0F, 1.2F);
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return stillValid(access, player, ModBlocks.WAND_TABLE.get());
    }

    @Override
    public void removed(PlayerEntity player) {
        super.removed(player);
        access.execute((world, pos) -> clearContainer(player, world, grid));
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved = index < 9 ? moveItemStackTo(stack, 9, 45, true) : moveItemStackTo(stack, 0, 9, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }
}
