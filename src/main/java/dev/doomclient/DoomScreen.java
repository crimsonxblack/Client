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
        int i = 0;
        for (String name : Config.FEATURES.keySet()) {
            addDrawableChild(ButtonWidget.builder(label(name), button -> {
                Config.FEATURES.put(name, !Config.on(name));
                button.setMessage(label(name));
                Config.save();
            }).dimensions(width / 2 - 154 + (i % 2) * 158, 50 + (i / 2) * 24, 150, 20).build());
            i++;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("§6Edit HUD layout"), b -> client.setScreen(new HudEditorScreen()))
                .dimensions(width / 2 - 75, 56 + ((i + 1) / 2) * 24, 150, 20).build());
    }

    private static Text label(String name) {
        return Text.literal(name + (Config.on(name) ? "  §aON" : "  §8OFF"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xF0080B09, 0xF0101713);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 16, Hud.ORANGE);
        ctx.drawCenteredTextWithShadow(textRenderer, "VICTORY IS INEVITABLE.", width / 2, 30, Hud.EMERALD);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
