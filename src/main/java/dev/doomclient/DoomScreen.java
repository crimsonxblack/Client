package dev.doomclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class DoomScreen extends Screen {
    public DoomScreen() {
        super(Text.literal("DOOM CLIENT"));
    }

    @Override
    protected void init() {
        int y = 50;
        for (String name : Config.FEATURES.keySet()) {
            addDrawableChild(ButtonWidget.builder(label(name), button -> {
                Config.FEATURES.put(name, !Config.on(name));
                button.setMessage(label(name));
                Config.save();
            }).dimensions(width / 2 - 80, y, 160, 20).build());
            y += 24;
        }
    }

    private static Text label(String name) {
        return Text.literal(name + (Config.on(name) ? "  §cON" : "  §8OFF"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xE0080000, 0xE0601005);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 24, Hud.ORANGE);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
