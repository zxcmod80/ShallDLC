package dev.shalldlc;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGui extends Screen {
    private static final int W = 300, H = 190;

    public ClickGui() { super(Text.literal("ShallDLC")); }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = (width - W) / 2, y = (height - H) / 2;
        Hud.round(c, x, y, W, H, 10, 0xF0121216);
        Hud.round(c, x + 10, y + 10, 7, 7, 3, 0xFFFF5F57);
        Hud.round(c, x + 21, y + 10, 7, 7, 3, 0xFFFEBC2E);
        Hud.round(c, x + 32, y + 10, 7, 7, 3, 0xFF28C840);
        c.drawText(textRenderer, "ShallDLC", x + 48, y + 10, Mod.argb(), false);

        for (Mod m : Mod.values()) {
            int cx = cardX(m), cy = cardY(m);
            boolean hover = inside(mouseX, mouseY, cx, cy);
            Hud.round(c, cx, cy, 137, 24, 6, hover ? 0xFF2A2A33 : 0xFF1C1C23);
            c.drawText(textRenderer, m.title, cx + 8, cy + 8, 0xFFFFFFFF, false);
            Hud.round(c, cx + 107, cy + 7, 22, 10, 5, m.on ? Mod.argb() : 0xFF3A3A44);
            Hud.round(c, cx + (m.on ? 120 : 108), cy + 8, 8, 8, 4, 0xFFFFFFFF);
        }
        Hud.round(c, x + 10, y + H - 28, W - 20, 20, 6, 0xFF1C1C23);
        c.drawCenteredTextWithShadow(textRenderer, "Тема: " + Mod.THEMES[Mod.theme], width / 2, y + H - 22, Mod.argb());
    }

    private int cardX(Mod m) { return (width - W) / 2 + 10 + (m.ordinal() % 2) * 143; }
    private int cardY(Mod m) { return (height - H) / 2 + 26 + (m.ordinal() / 2) * 27; }

    private boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 137 && my >= y && my < y + 24;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Mod m : Mod.values()) {
            if (inside(click.x(), click.y(), cardX(m), cardY(m))) {
                m.on = !m.on;
                return true;
            }
        }
        int y = (height - H) / 2 + H - 28;
        if (click.y() >= y && click.y() < y + 20 && Math.abs(click.x() - width / 2.0) < W / 2.0 - 10) {
            Mod.theme = (Mod.theme + 1) % Mod.COLORS.length;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }
}
