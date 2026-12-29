package dev.shalldlc;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Hud implements HudElement {
    private final Effects effects;
    private float health = 1f;

    public Hud(Effects effects) { this.effects = effects; }

    /** Прямоугольник со скруглёнными углами. */
    public static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            c.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void crosshair(DrawContext c) {
        int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2;
        int color = Mod.argb();
        c.fill(x - 6, y, x - 2, y + 1, color);
        c.fill(x + 3, y, x + 7, y + 1, color);
        c.fill(x, y - 6, x + 1, y - 2, color);
        c.fill(x, y + 3, x + 1, y + 7, color);
        c.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext c, RenderTickCounter tick) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) return;
        var font = client.textRenderer;
        int width = c.getScaledWindowWidth(), height = c.getScaledWindowHeight();

        if (Mod.ISLAND.on) {
            int ping = 0;
            if (client.getNetworkHandler() != null) {
                PlayerListEntry e = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                if (e != null) ping = e.getLatency();
            }
            String text = client.getCurrentFps() + " FPS  •  " + ping + " ms  •  "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            int w = font.getWidth("ShallDLC  " + text) + 24, x = (width - w) / 2;
            round(c, x, 5, w, 20, 10, 0xE6000000);
            c.drawText(font, "ShallDLC", x + 12, 11, Mod.argb(), false);
            c.drawText(font, text, x + 12 + font.getWidth("ShallDLC  "), 11, 0xFFFFFFFF, false);
        }

        LivingEntity t = effects.target;
        if (Mod.TARGET_HUD.on && t != null) {
            int x = width / 2 + 20, y = height / 2 + 15;
            float now = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
            health += (now - health) * 0.1f;
            round(c, x, y, 130, 38, 8, 0xD0101014);
            c.drawText(font, font.trimToWidth(t.getName().getString(), 114), x + 8, y + 7, 0xFFFFFFFF, false);
            c.drawText(font, String.format("%.1f HP", t.getHealth()), x + 8, y + 18, 0xFFB0B0B8, false);
            round(c, x + 8, y + 30, 114, 4, 2, 0xFF2C2C34);
            round(c, x + 8, y + 30, Math.max(4, (int) (114 * health)), 4, 2, Mod.argb());
        }

        if (Mod.ARMOR.on) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int y = height / 2 - 40;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = client.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                round(c, 4, y, 52, 20, 5, 0xB0000000);
                c.drawItem(stack, 6, y + 2);
                if (stack.isDamageable()) {
                    int left = (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
                    c.drawText(font, left + "%", 26, y + 6, left > 30 ? 0xFFFFFFFF : 0xFFFF453A, false);
                }
                y += 22;
            }
        }
    }
}
