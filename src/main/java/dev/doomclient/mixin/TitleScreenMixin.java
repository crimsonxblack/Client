package dev.doomclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void doom$banner(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int w = ctx.getScaledWindowWidth();
        ctx.fillGradient(0, 0, w, 28, 0xF0200000, 0x00B01010);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                "§lDOOM CLIENT", w / 2, 8, 0xFFFF7A18);
    }
}
