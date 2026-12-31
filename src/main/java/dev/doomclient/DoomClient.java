package dev.doomclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class DoomClient implements ClientModInitializer {
    public static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        Layout.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("doomclient", "main"));
        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.doomclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.doomclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.of("doomclient", "hud"), Hud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new DoomScreen());

            var p = client.player;
            if (p != null && Config.on("Toggle Sprint") && client.options.forwardKey.isPressed()
                    && !p.isSneaking() && !p.isUsingItem() && !p.horizontalCollision
                    && p.getHungerManager().getFoodLevel() > 6) {
                p.setSprinting(true);
            }
        });
    }
}
