package dev.visual;

import java.util.ArrayDeque;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class Hud {
    private static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Config c = Config.current;
        long now = System.currentTimeMillis();
        long window = mc.getWindow().handle();

        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (mc.screen == null) {
            if (l && !wasLeft) left.add(now);
            if (r && !wasRight) right.add(now);
        }
        wasLeft = l;
        wasRight = r;
        left.removeIf(t -> now - t > 1000);
        right.removeIf(t -> now - t > 1000);

        int y = 4;
        if (c.fps) y = line(g, "FPS: " + mc.getFps(), y);
        if (c.cps) y = line(g, "CPS: " + left.size() + " | " + right.size(), y);
        if (c.coords) y = line(g, String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), y);
        if (c.potions) {
            for (MobEffectInstance e : mc.player.getActiveEffects()) {
                String time = e.isInfiniteDuration() ? "inf" : (e.getDuration() / 20) + "s";
                y = line(g, e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + " (" + time + ")", y);
            }
        }

        if (c.keystrokes) {
            key(g, mc.options.keyUp, "W", 26, y + 2);
            key(g, mc.options.keyLeft, "A", 4, y + 24);
            key(g, mc.options.keyDown, "S", 26, y + 24);
            key(g, mc.options.keyRight, "D", 48, y + 24);
        }

        if (c.armor) {
            int ax = g.guiWidth() / 2 + 96;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                g.renderItem(stack, ax, g.guiHeight() - 20);
                g.renderItemDecorations(mc.font, stack, ax, g.guiHeight() - 20);
                ax += 18;
            }
        }

        if (c.crosshair && mc.options.getCameraType().isFirstPerson()) {
            int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, col = Config.rgb(0);
            g.fill(cx - 6, cy, cx - 2, cy + 1, col);
            g.fill(cx + 3, cy, cx + 7, cy + 1, col);
            g.fill(cx, cy - 6, cx + 1, cy - 2, col);
            g.fill(cx, cy + 3, cx + 1, cy + 7, col);
        }
    }

    private static int line(GuiGraphics g, String text, int y) {
        g.drawString(Minecraft.getInstance().font, text, 4, y, Config.rgb(y / 200f), true);
        return y + 11;
    }

    private static void key(GuiGraphics g, KeyMapping k, String label, int x, int y) {
        g.fill(x, y, x + 20, y + 20, k.isDown() ? 0xAAFFFFFF : 0x77000000);
        g.drawString(Minecraft.getInstance().font, label, x + 7, y + 6, Config.rgb(x / 100f), true);
    }
}
