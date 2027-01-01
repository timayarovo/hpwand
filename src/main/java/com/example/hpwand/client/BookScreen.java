package com.example.hpwand.client;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.network.ClientState;
import com.example.hpwand.network.Network;
import com.example.hpwand.spell.Spell;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class BookScreen extends Screen {
    private static final int PER_PAGE = 7;
    private int page;

    private static int pages() {
        return (Spell.values().length + PER_PAGE - 1) / PER_PAGE;
    }

    public BookScreen() {
        super(new TranslationTextComponent("item.hpwand.spell_book"));
    }

    private int left() {
        return width / 2 - 150;
    }

    private int top() {
        return height / 2 - 100;
    }

    private int rowAt(double x, double y) {
        if (x < left() + 8 || x >= left() + 172 || y < top() + 24 || y >= top() + 24 + PER_PAGE * 21) {
            return -1;
        }
        int index = page * PER_PAGE + (int) (y - top() - 24) / 21;
        return index < Spell.values().length ? index : -1;
    }

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float partial) {
        renderBackground(m);
        int x = left();
        int y = top();
        fill(m, x, y, x + 300, y + 198, 0xFFC79A5B);
        fill(m, x + 2, y + 2, x + 298, y + 196, 0xFF2A1638);
        drawCenteredString(m, font, title, width / 2, y + 9, 0xF5E6CF);
        int hovered = rowAt(mouseX, mouseY);
        drawCenteredString(m, font, new StringTextComponent("<   " + (page + 1) + " / " + pages() + "   >"),
                x + 90, y + 178, 0xFFE28A);
        drawCenteredString(m, font, new StringTextComponent(Integer.bitCount(ClientState.active) + " / 8"),
                x + 235, y + 178, 0x9FC4FF);
        for (int index = page * PER_PAGE; index < Math.min(Spell.values().length, (page + 1) * PER_PAGE); index++) {
            Spell spell = Spell.values()[index];
            int row = y + 24 + (index - page * PER_PAGE) * 21;
            boolean known = (ClientState.known & 1 << spell.ordinal()) != 0;
            boolean active = (ClientState.active & 1 << spell.ordinal()) != 0;
            fill(m, x + 8, row, x + 172, row + 20, active ? 0xFF5A2C96 : 0xFF3A2748);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, known ? 1.0F : 0.3F);
            RenderSystem.enableBlend();
            minecraft.getTextureManager().bind(new ResourceLocation(HpWandMod.MOD_ID,
                    "textures/gui/spell/" + spell.id + ".png"));
            blit(m, x + 10, row + 2, 0.0F, 0.0F, 16, 16, 16, 16);
            drawString(m, font, new TranslationTextComponent(spell.key), x + 30, row + 6,
                    known ? 0xFFFFFF : 0x7A6A88);
        }
        if (hovered >= 0) {
            Spell spell = Spell.values()[hovered];
            boolean known = (ClientState.known & 1 << hovered) != 0;
            boolean active = (ClientState.active & 1 << hovered) != 0;
            for (int line = 1; line <= 3; line++) {
                drawCenteredString(m, font, new TranslationTextComponent("desc.hpwand." + spell.id + line),
                        x + 235, y + 40 + line * 11, 0xD8D2E8);
            }
            drawCenteredString(m, font, new TranslationTextComponent("gui.hpwand.cost", spell.cost),
                    x + 235, y + 92, 0x9FC4FF);
            String state = !known ? "gui.hpwand.unknown" : active ? "gui.hpwand.active" : "gui.hpwand.inactive";
            drawCenteredString(m, font, new TranslationTextComponent(state), x + 235, y + 110, 0xFFE28A);
        }
        super.render(m, mouseX, mouseY, partial);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double dx = mouseX - left() - 90;
        double dy = mouseY - top() - 178;
        if (button == 0 && Math.abs(dx) < 45 && dy > -4 && dy < 12) {
            page = (page + (dx < 0 ? pages() - 1 : 1)) % pages();
            return true;
        }
        int row = rowAt(mouseX, mouseY);
        if (button == 0 && row >= 0) {
            Network.toggleSpell(row);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
