package dev.doomclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private String dragging;
    private double grabX, grabY;

    public HudEditorScreen() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset layout"), b -> Layout.reset())
                .dimensions(width / 2 - 60, height / 2, 120, 20).build());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        for (var e : Hud.BOUNDS.entrySet()) {
            int[] b = e.getValue(), off = Layout.get(e.getKey());
            double dx = click.x() - (b[0] + off[0]), dy = click.y() - (b[1] + off[1]);
            if (dx >= 0 && dy >= 0 && dx < b[2] && dy < b[3]) {
                dragging = e.getKey();
                grabX = dx;
                grabY = dy;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging == null) return super.mouseDragged(click, offsetX, offsetY);
        int[] b = Hud.BOUNDS.get(dragging), off = Layout.get(dragging);
        off[0] = (int) Math.max(0, Math.min(width - b[2], click.x() - grabX)) - b[0];
        off[1] = (int) Math.max(0, Math.min(height - b[3], click.y() - grabY)) - b[1];
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            dragging = null;
            Layout.save();
        }
        return super.mouseReleased(click);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60080B09);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        for (var e : Hud.BOUNDS.entrySet()) {
            int[] b = e.getValue(), off = Layout.get(e.getKey());
            int x = b[0] + off[0], y = b[1] + off[1];
            ctx.fill(x, y, x + b[2], y + 1, Hud.ORANGE);
            ctx.fill(x, y + b[3] - 1, x + b[2], y + b[3], Hud.ORANGE);
            ctx.fill(x, y, x + 1, y + b[3], Hud.ORANGE);
            ctx.fill(x + b[2] - 1, y, x + b[2], y + b[3], Hud.ORANGE);
            ctx.drawTextWithShadow(textRenderer, e.getKey(), x + 3, y + b[3] - 10, Hud.EMERALD);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag the gold boxes. Esc to finish.",
                width / 2, height / 2 - 16, Hud.WHITE);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
