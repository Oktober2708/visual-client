package com.dihhcpvp.visualclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class DihhcpvpVisualClient implements ClientModInitializer {
    public static final String TITLE = "dihhcpvp's Visual Client";

    public static boolean showFps = true;
    public static boolean showCoordinates = true;
    public static boolean showKeystrokes = true;
    public static boolean showPotionEffects = true;

    // HUD positions are independent so each widget can be moved in the HUD editor.
    public static int infoX = 8, infoY = 8;
    public static int keysX = 8, keysY = 66;
    public static int effectsX = 8, effectsY = 122;

    public enum Theme {
        PURPLE("Purple", 0xFF9B6BFF, 0xFF6740B5, 0xF0141420),
        CYAN("Ocean", 0xFF48D7E8, 0xFF167D9A, 0xF0101B22),
        RED("Crimson", 0xFFFF647C, 0xFFB8324B, 0xF0211218),
        GREEN("Emerald", 0xFF63D69B, 0xFF25845B, 0xF0111D19),
        MONO("Mono", 0xFFE5E5EA, 0xFF777783, 0xF016161A);

        public final String label;
        public final int accent, accentDark, panel;
        Theme(String label, int accent, int accentDark, int panel) {
            this.label = label; this.accent = accent; this.accentDark = accentDark; this.panel = panel;
        }
    }

    public static Theme theme = Theme.PURPLE;
    static KeyBinding openMenuKey;

    public static int accent() {
        return Effects.chroma ? Effects.chromaColor() : theme.accent;
    }

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) -> {
                    if (Effects.snow) Effects.drawSnow(context, context.getScaledWindowWidth(), context.getScaledWindowHeight());
                });
            }
        });

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.dihhcpvp_visual_client.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("dihhcpvp_visual_client", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new VisualClientScreen());
                else if (client.currentScreen instanceof VisualClientScreen) client.setScreen(null);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && !client.options.hudHidden && client.currentScreen == null) {
                Effects.draw(drawContext);
                renderHud(drawContext, false, -1, -1);
            }
        });
    }

    public static void renderHud(DrawContext context, boolean editing, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        Theme t = theme;
        if (showFps || showCoordinates) {
            int height = 23 + (showFps ? 12 : 0) + (showCoordinates ? 12 : 0);
            panel(context, infoX, infoY, 142, height, t, editing, mouseX, mouseY);
            context.drawText(client.textRenderer, Text.literal("DIHHCPVP  /  VISUAL"), infoX + 8, infoY + 5, accent(), false);
            int y = infoY + 19;
            if (showFps) {
                context.drawText(client.textRenderer, Text.literal("FPS  " + client.getCurrentFps()), infoX + 8, y, 0xFFFFFFFF, true);
                y += 12;
            }
            if (showCoordinates) {
                var p = client.player.getBlockPos();
                context.drawText(client.textRenderer, Text.literal("XYZ  " + p.getX() + "  " + p.getY() + "  " + p.getZ()), infoX + 8, y, 0xFFFFFFFF, true);
            }
        }

        if (showKeystrokes) {
            panel(context, keysX, keysY, 78, 57, t, editing, mouseX, mouseY);
            drawKey(context, client, "W", client.options.forwardKey, keysX + 30, keysY + 5, t);
            drawKey(context, client, "A", client.options.leftKey, keysX + 10, keysY + 23, t);
            drawKey(context, client, "S", client.options.backKey, keysX + 30, keysY + 23, t);
            drawKey(context, client, "D", client.options.rightKey, keysX + 50, keysY + 23, t);
            context.drawCenteredTextWithShadow(client.textRenderer, "KEYS", keysX + 39, keysY + 43, 0xFFBDB8C9);
        }

        if (showPotionEffects && !client.player.getStatusEffects().isEmpty()) {
            int count = client.player.getStatusEffects().size();
            int w = 132;
            panel(context, effectsX, effectsY, w, 28, t, editing, mouseX, mouseY);
            context.drawText(client.textRenderer, Text.literal("ACTIVE EFFECTS"), effectsX + 8, effectsY + 5, accent(), true);
            context.drawText(client.textRenderer, Text.literal("Currently active: " + count), effectsX + 8, effectsY + 16, 0xFFFFFFFF, false);
        } else if (editing && showPotionEffects) {
            panel(context, effectsX, effectsY, 132, 28, t, true, mouseX, mouseY);
            context.drawText(client.textRenderer, Text.literal("ACTIVE EFFECTS  /  0"), effectsX + 8, effectsY + 10, 0xFFBDB8C9, false);
        }
    }

    private static void panel(DrawContext c, int x, int y, int w, int h, Theme t, boolean editing, int mx, int my) {
        c.fill(x, y, x + w, y + h, t.panel);
        c.fill(x, y, x + 2, y + h, accent());
        if (editing) {
            boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
            int outline = hover ? 0xFFFFFFFF : accent();
            c.fill(x, y, x + w, y + 1, outline);
            c.fill(x, y + h - 1, x + w, y + h, outline);
            c.fill(x + w - 1, y, x + w, y + h, outline);
        }
    }

    private static void drawKey(DrawContext c, MinecraftClient client, String label, KeyBinding key,
                                int x, int y, Theme t) {
        c.fill(x, y, x + 18, y + 16, key.isPressed() ? t.accentDark : 0xCC292933);
        c.drawCenteredTextWithShadow(client.textRenderer, label, x + 9, y + 4, 0xFFFFFFFF);
    }
}
