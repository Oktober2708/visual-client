package dev.visual.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import dev.visual.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("visualclient", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.visualclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> Config.load());
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
            Effects.tick();
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visualclient", "hud"), (g, delta) -> Hud.render(g));
    }
}
