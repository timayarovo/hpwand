package com.example.hpwand.client;

import com.example.hpwand.table.WandTableContainer;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class WandTableScreen extends ContainerScreen<WandTableContainer> {
    public WandTableScreen(WandTableContainer container, PlayerInventory inventory, ITextComponent title) {
        super(container, inventory, title);
        imageWidth = 230;
        imageHeight = 194;
    }

    private void box(MatrixStack m, int x, int y, int w, int h, int border, int inside) {
        fill(m, leftPos + x, topPos + y, leftPos + x + w, topPos + y + h, border);
        fill(m, leftPos + x + 1, topPos + y + 1, leftPos + x + w - 1, topPos + y + h - 1, inside);
    }

    private boolean overButton(double mouseX, double mouseY) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        return x >= 84 && x < 222 && y >= 80 && y < 96;
    }

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float partial) {
        renderBackground(m);
        super.render(m, mouseX, mouseY, partial);
        renderTooltip(m, mouseX, mouseY);
    }

    @Override
    protected void renderBg(MatrixStack m, float partial, int mouseX, int mouseY) {
        box(m, 0, 0, imageWidth, imageHeight, 0xFFC79A5B, 0xFF2E1A3D);
        box(m, 5, 24, 220, 165, 0xFFC79A5B, 0xFFDCC5AC);
        int[][] stars = {{18, 11}, {40, 6}, {52, 16}, {180, 7}, {196, 15}, {213, 10}};
        for (int[] s : stars) {
            fill(m, leftPos + s[0] - 2, topPos + s[1], leftPos + s[0] + 3, topPos + s[1] + 1, 0xFFFFE7B0);
            fill(m, leftPos + s[0], topPos + s[1] - 2, leftPos + s[0] + 1, topPos + s[1] + 3, 0xFFFFE7B0);
        }
        for (Slot slot : menu.slots) {
            box(m, slot.x - 1, slot.y - 1, 18, 18, 0xFFF3E6D2, 0xFF8B7E74);
        }
        fill(m, leftPos + 69, topPos + 58, leftPos + 77, topPos + 62, 0xFF6E5B66);
        for (int i = 0; i < 6; i++) {
            fill(m, leftPos + 77 + i, topPos + 54 + i, leftPos + 78 + i, topPos + 66 - i, 0xFF6E5B66);
        }
        box(m, 84, 31, 40, 46, 0xFFC79A5B, 0xFF1D1030);
        box(m, 127, 31, 95, 46, 0xFF6B4A7D, 0xFF2A1A33);
        box(m, 84, 80, 138, 16, 0xFFC79A5B, overButton(mouseX, mouseY) ? 0xFF75468F : 0xFF4E2D63);
        ItemStack result = menu.preview();
        if (!result.isEmpty()) {
            RenderSystem.pushMatrix();
            RenderSystem.translatef(leftPos + 88, topPos + 38, 0.0F);
            RenderSystem.scalef(2.0F, 2.0F, 1.0F);
            itemRenderer.renderAndDecorateItem(result, 0, 0);
            RenderSystem.popMatrix();
        }
    }

    @Override
    protected void renderLabels(MatrixStack m, int mouseX, int mouseY) {
        drawCenteredString(m, font, title, imageWidth / 2, 8, 0xF5E6CF);
        drawCenteredString(m, font, new TranslationTextComponent("gui.hpwand.craft"), 153, 84,
                menu.preview().isEmpty() ? 0x9A8AA5 : 0xFFFFFF);
        font.draw(m, inventory.getDisplayName(), 35.0F, 100.0F, 0x3A2A30);
        ItemStack result = menu.preview();
        ITextComponent text = result.isEmpty()
                ? new TranslationTextComponent("gui.hpwand.put_items") : result.getHoverName();
        int y = 35;
        for (IReorderingProcessor line : font.split(text, 88)) {
            if (y <= 65) {
                font.draw(m, line, 131.0F, y, 0xF0E4FA);
                y += 10;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && overButton(mouseX, mouseY) && !menu.preview().isEmpty()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
