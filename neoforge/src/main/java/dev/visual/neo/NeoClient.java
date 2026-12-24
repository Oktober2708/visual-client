package dev.visual.neo;

import com.mojang.blaze3d.platform.InputConstants;
import dev.visual.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(value = "visualclient", dist = Dist.CLIENT)
public class NeoClient {
    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath("visualclient", "main"));
    private static final KeyMapping MENU =
            new KeyMapping("key.visualclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY);

    public NeoClient(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent e) -> {
            e.registerCategory(CATEGORY);
            e.register(MENU);
        });
        bus.addListener((RegisterGuiLayersEvent e) ->
                e.registerAboveAll(Identifier.fromNamespaceAndPath("visualclient", "hud"), (g, delta) -> Hud.render(g)));
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(Config::load));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            while (MENU.consumeClick()) Minecraft.getInstance().setScreen(new MenuScreen());
            Effects.tick();
        });
    }
}
