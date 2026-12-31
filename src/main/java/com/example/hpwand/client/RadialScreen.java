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

public class RadialScreen extends Screen {
    private static final double RADIUS = 78.0D;
    private int hovered = -1;
    private int chosen = -1;

    public RadialScreen() {
        super(new StringTextComponent("spells"));
    }

    private void image(MatrixStack matrix, String path, int x, int y, int size) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        minecraft.getTextureManager().bind(new ResourceLocation(HpWandMod.MOD_ID, "textures/gui/" + path + ".png"));
        blit(matrix, x - size / 2, y - size / 2, 0.0F, 0.0F, size, size, size, size);
    }

    private void frame(MatrixStack matrix, int x1, int y1, int x2, int y2, int border, int inside) {
        fill(matrix, x1, y1, x2, y2, border);
        fill(matrix, x1 + 2, y1 + 2, x2 - 2, y2 - 2, inside);
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partial) {
        Spell[] spells = java.util.Arrays.stream(Spell.values())
                .filter(s -> (ClientState.active & 1 << s.ordinal()) != 0).toArray(Spell[]::new);
        if (spells.length == 0) {
            return;
        }
        int cx = width / 2;
        int cy = height / 2;
        double dx = mouseX - cx;
        double dy = mouseY - cy;
        double slice = Math.PI * 2.0D / spells.length;
        double angle = Math.atan2(dy, dx) + Math.PI / 2.0D + Math.PI * 2.0D;
        hovered = dx * dx + dy * dy < 900 ? -1 : (int) Math.round(angle / slice) % spells.length;

        fill(matrix, 0, 0, width, height, 0x66080414);
        image(matrix, "ring", cx, cy, 200);
        image(matrix, "hat", cx, cy, 48);
        for (int i = 0; i < spells.length; i++) {
            int x = cx + (int) Math.round(Math.cos(i * slice - Math.PI / 2.0D) * RADIUS);
            int y = cy + (int) Math.round(Math.sin(i * slice - Math.PI / 2.0D) * RADIUS);
            int half = i == hovered ? 21 : 18;
            frame(matrix, x - half, y - half, x + half, y + half,
                    i == hovered ? 0xFFFFE28A : 0xFFB8903F, i == hovered ? 0xF05A2C96 : 0xE82E1658);
            image(matrix, "spell/" + spells[i].id, x, y, 32);
        }
        if (hovered >= 0) {
            panel(matrix, spells[hovered], cx, cy);
            chosen = spells[hovered].ordinal();
        } else {
            chosen = -1;
        }
        super.render(matrix, mouseX, mouseY, partial);
    }

    private void panel(MatrixStack matrix, Spell spell, int cx, int cy) {
        int x = Math.min(cx + 104, width - 118);
        int y = cy - 45;
        frame(matrix, x, y, x + 114, y + 90, 0xFF8A55C8, 0xEE150C26);
        String base = "desc.hpwand." + spell.id;
        drawCenteredString(matrix, font, new TranslationTextComponent(spell.key), x + 57, y + 8, 0xD79BFF);
        for (int line = 1; line <= 3; line++) {
            drawCenteredString(matrix, font, new TranslationTextComponent(base + line),
                    x + 57, y + 14 + line * 12, 0xD8D2E8);
        }
        drawCenteredString(matrix, font, new TranslationTextComponent("gui.hpwand.cost", spell.cost),
                x + 57, y + 72, 0x9FC4FF);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (ClientKeys.MENU.matches(key, scan)) {
            if (chosen >= 0) {
                Network.selectSpell(chosen);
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
