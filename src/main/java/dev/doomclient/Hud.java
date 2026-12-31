package dev.doomclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class Hud {
    static final int BG = 0xC0101713, RED = 0xFF006B3C, ORANGE = 0xFFC9A227, WHITE = 0xFFF1F5F2, EMERALD = 0xFF00E676;
    static final java.util.Map<String, int[]> BOUNDS = new java.util.LinkedHashMap<>();

    private static void begin(DrawContext ctx, String id, int x, int y, int w, int h) {
        BOUNDS.put(id, new int[]{x, y, w, h});
        int[] off = Layout.get(id);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) off[0], (float) off[1]);
    }

    private static final long START = System.currentTimeMillis();
    private static final java.util.ArrayDeque<Long> LEFT = new java.util.ArrayDeque<>(), RIGHT = new java.util.ArrayDeque<>();
    private static boolean leftDown, rightDown;

    private static int cps(java.util.ArrayDeque<Long> clicks, boolean clicked) {
        long now = System.currentTimeMillis();
        if (clicked) clicks.add(now);
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
        return clicks.size();
    }

    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;

        begin(ctx, "Info", 4, 4, 110, 104);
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
        boolean l = mc.options.attackKey.isPressed(), r = mc.options.useKey.isPressed();
        int left = cps(LEFT, l && !leftDown), right = cps(RIGHT, r && !rightDown);
        leftDown = l;
        rightDown = r;
        if (Config.on("CPS")) y = line(ctx, "CPS " + left + " | " + right, WHITE, y);
        if (Config.on("Direction")) {
            y = line(ctx, "FACING " + p.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT), WHITE, y);
        }
        if (Config.on("Play Time")) {
            long s = (System.currentTimeMillis() - START) / 1000;
            y = line(ctx, String.format("TIME %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), WHITE, y);
        }
        ctx.getMatrices().popMatrix();
        if (Config.on("Effects")) {
            begin(ctx, "Effects", 4, ctx.getScaledWindowHeight() - 73, 110, 26);
            int ey = ctx.getScaledWindowHeight() - 60;
            for (var effect : p.getStatusEffects()) {
                String name = effect.getEffectType().value().getName().getString();
                int s = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "--" : String.format("%d:%02d", s / 60, s % 60);
                line(ctx, name + " " + (effect.getAmplifier() + 1) + "  " + time, ORANGE, ey);
                ey -= 13;
            }
            ctx.getMatrices().popMatrix();
        }
        if (Config.on("Keystrokes")) {
            var o = mc.options;
            y += 4;
            begin(ctx, "Keys", 4, y, 64, 64);
            key(ctx, "W", o.forwardKey, 26, y, 20);
            key(ctx, "A", o.leftKey, 4, y + 22, 20);
            key(ctx, "S", o.backKey, 26, y + 22, 20);
            key(ctx, "D", o.rightKey, 48, y + 22, 20);
            key(ctx, "SPACE", o.jumpKey, 4, y + 44, 64);
            ctx.getMatrices().popMatrix();
        }
        if (Config.on("Armor")) {
            int x = ctx.getScaledWindowWidth() - 22;
            int ay = ctx.getScaledWindowHeight() / 2 - 36;
            begin(ctx, "Armor", x - 24, ay, 42, 74);
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = p.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    ctx.fill(x - 1, ay - 1, x + 17, ay + 17, BG);
                    ctx.drawItem(stack, x, ay);
                    ctx.drawStackOverlay(mc.textRenderer, stack, x, ay);
                    if (stack.isDamageable()) {
                        int uses = stack.getMaxDamage() - stack.getDamage();
                        int color = uses * 5 < stack.getMaxDamage() ? RED : WHITE;
                        String text = String.valueOf(uses);
                        ctx.drawTextWithShadow(mc.textRenderer, text, x - 4 - mc.textRenderer.getWidth(text), ay + 4, color);
                    }
                }
                ay += 19;
            }
            ctx.getMatrices().popMatrix();
        }
    }

    private static int line(DrawContext ctx, String text, int color, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(4, y, 12 + font.getWidth(text), y + 12, BG);
        ctx.fill(4, y, 6, y + 12, EMERALD);
        ctx.drawTextWithShadow(font, text, 9, y + 2, color);
        return y + 13;
    }

    private static void key(DrawContext ctx, String label, KeyBinding key, int x, int y, int width) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(x, y, x + width, y + 20, key.isPressed() ? RED : BG);
        ctx.drawCenteredTextWithShadow(font, label, x + width / 2, y + 6, key.isPressed() ? WHITE : ORANGE);
    }
}
