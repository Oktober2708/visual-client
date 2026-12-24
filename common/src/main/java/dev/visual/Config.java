package dev.visual;

import com.google.gson.GsonBuilder;
import java.nio.file.*;
import net.minecraft.client.Minecraft;

public class Config {
    public boolean fps = true, cps = true, coords = true, keystrokes = true, armor = true,
            potions = true, crosshair = false, chroma = true, wings = false, aura = false, hitParticles = true;
    public int color = 0x55CCFF;

    public static Config current = new Config();
    public static int profile = 1;

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/visualclient-" + profile + ".json");
    }

    public static void load() {
        current = new Config();
        try {
            if (Files.exists(file())) {
                Config c = new GsonBuilder().create().fromJson(Files.readString(file()), Config.class);
                if (c != null) current = c;
            }
        } catch (Exception e) {
            System.err.println("[VisualClient] Could not load config: " + e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(current));
        } catch (Exception e) {
            System.err.println("[VisualClient] Could not save config: " + e);
        }
    }

    public static int rgb(float offset) {
        if (!current.chroma) return 0xFF000000 | current.color;
        float hue = (System.currentTimeMillis() % 4000) / 4000f + offset;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.7f, 1f);
    }
}
