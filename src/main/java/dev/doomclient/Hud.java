package dev.doomclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class Hud {
    static final int BG = 0xB0100000, RED = 0xFFB01010, ORANGE = 0xFFFF7A18, WHITE = 0xFFF2E8E0;

    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;

        int y = 4;
        y = line(ctx, "DOOM CLIENT", ORANGE, y);
        if (Config.on("FPS")) y = line(ctx, "FPS " + mc.getCurrentFps(), WHITE, y);
        if (Config.on("Coordinates")) {
            y = line(ctx, "XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ(), WHITE, y);
        }
        if (Config.on("Ping") && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (entry != null) y = line(ctx, "PING " + entry.getLatency() + " ms", WHITE, y);
        }
        if (Config.on("Keystrokes")) {
            var o = mc.options;
            y += 4;
            key(ctx, "W", o.forwardKey, 26, y, 20);
            key(ctx, "A", o.leftKey, 4, y + 22, 20);
            key(ctx, "S", o.backKey, 26, y + 22, 20);
            key(ctx, "D", o.rightKey, 48, y + 22, 20);
            key(ctx, "SPACE", o.jumpKey, 4, y + 44, 64);
        }
        if (Config.on("Armor")) {
            int x = ctx.getScaledWindowWidth() - 22;
            int ay = ctx.getScaledWindowHeight() / 2 - 36;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = p.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    ctx.fill(x - 1, ay - 1, x + 17, ay + 17, BG);
                    ctx.drawItem(stack, x, ay);
                    ctx.drawStackOverlay(mc.textRenderer, stack, x, ay);
                }
                ay += 19;
            }
        }
    }

    private static int line(DrawContext ctx, String text, int color, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(4, y, 12 + font.getWidth(text), y + 12, BG);
        ctx.fill(4, y, 6, y + 12, RED);
        ctx.drawTextWithShadow(font, text, 9, y + 2, color);
        return y + 13;
    }

    private static void key(DrawContext ctx, String label, KeyBinding key, int x, int y, int width) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(x, y, x + width, y + 20, key.isPressed() ? RED : BG);
        ctx.drawCenteredTextWithShadow(font, label, x + width / 2, y + 6, key.isPressed() ? WHITE : ORANGE);
    }
}
