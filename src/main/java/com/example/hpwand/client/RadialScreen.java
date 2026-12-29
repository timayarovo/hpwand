package com.example.hpwand.client;

import com.example.hpwand.HpWandMod;
import com.example.hpwand.network.Network;
import com.example.hpwand.spell.Spell;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class RadialScreen extends Screen {
    private int hovered = -1;

    public RadialScreen() {
        super(new StringTextComponent("spells"));
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partial) {
        Spell[] spells = Spell.values();
        int cx = width / 2;
        int cy = height / 2;
        double dx = mouseX - cx;
        double dy = mouseY - cy;
        double slice = Math.PI * 2.0D / spells.length;
        double angle = Math.atan2(dy, dx) + Math.PI / 2.0D + Math.PI * 2.0D;
        hovered = dx * dx + dy * dy < 400 ? -1 : (int) Math.round(angle / slice) % spells.length;
        for (int i = 0; i < spells.length; i++) {
            int x = cx + (int) (Math.cos(i * slice - Math.PI / 2.0D) * 70.0D);
            int y = cy + (int) (Math.sin(i * slice - Math.PI / 2.0D) * 70.0D);
            int size = i == hovered ? 23 : 19;
            fill(matrix, x - size, y - size, x + size, y + size, i == hovered ? 0xFFE0B84A : 0xAA1B1028);
            fill(matrix, x - 18, y - 18, x + 18, y + 18, 0xDD2A1A3C);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            minecraft.getTextureManager().bind(new ResourceLocation(HpWandMod.MOD_ID,
                    "textures/gui/spell/" + spells[i].id + ".png"));
            blit(matrix, x - 16, y - 16, 0.0F, 0.0F, 32, 32, 32, 32);
        }
        if (hovered >= 0) {
            drawCenteredString(matrix, font, new TranslationTextComponent(spells[hovered].key),
                    cx, cy - 10, 0xFFE7A0);
            drawCenteredString(matrix, font, new TranslationTextComponent("gui.hpwand.cost", spells[hovered].cost),
                    cx, cy + 3, 0x9FC4FF);
        }
        super.render(matrix, mouseX, mouseY, partial);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (ClientKeys.MENU.matches(key, scan)) {
            if (hovered >= 0) {
                Network.selectSpell(hovered);
            }
            onClose();
            return true;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
