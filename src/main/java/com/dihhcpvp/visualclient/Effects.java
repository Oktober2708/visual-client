package com.dihhcpvp.visualclient;

import net.minecraft.client.gui.DrawContext;

/** Screen overlay effects. Positions are derived from the clock, so no particle state is stored. */
public final class Effects {
    public static boolean snow = true;
    public static boolean mist = false;
    public static boolean rain = false;
    public static boolean chroma = false;

    private Effects() {}

    public static int chromaColor() {
        float hue = (System.currentTimeMillis() % 4000L) / 4000.0f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.55f, 1.0f);
    }

    public static void draw(DrawContext c) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (mist) drawMist(c, w, h);
        if (rain) drawRain(c, w, h);
        if (snow) drawSnow(c, w, h);
    }

    public static void drawSnow(DrawContext c, int w, int h) {
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 90; i++) {
            int size = 1 + i % 2;
            double speed = 14 + (i * 7) % 22;
            int y = (int) ((i * 53 + time * speed) % (h + 8)) - 4;
            int x = Math.floorMod(i * 97 + (int) (Math.sin(time + i) * 9), Math.max(1, w));
            c.fill(x, y, x + size, y + size, 0xB0FFFFFF);
        }
    }

    private static void drawMist(DrawContext c, int w, int h) {
        int band = h / 4;
        for (int i = 0; i < band; i += 3) {
            int alpha = 70 * i / Math.max(1, band);
            c.fill(0, h - band + i, w, h - band + i + 3, (alpha << 24) | 0x00DCE6F0);
        }
    }

    private static void drawRain(DrawContext c, int w, int h) {
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 45; i++) {
            int x = Math.floorMod(i * 131, Math.max(1, w));
            int y = (int) ((i * 71 + time * (60 + i % 5 * 18)) % (h + 16)) - 12;
            c.fill(x, y, x + 1, y + 9, 0x50BFE4FF);
            c.fill(x, y + 9, x + 2, y + 11, 0x90E8F6FF);
        }
    }
}
