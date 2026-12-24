package dev.visual;

import java.lang.reflect.Field;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Visual Client"));
    }

    @Override
    protected void init() {
        int i = 0;
        for (Field f : Config.class.getFields()) {
            if (f.getType() != boolean.class) continue;
            int x = width / 2 - 155 + (i % 2) * 160, y = 30 + (i / 2) * 24;
            addRenderableWidget(Button.builder(label(f), b -> {
                try {
                    f.setBoolean(Config.current, !f.getBoolean(Config.current));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
                b.setMessage(label(f));
                Config.save();
            }).bounds(x, y, 150, 20).build());
            i++;
        }
        addRenderableWidget(Button.builder(Component.literal("Profile: " + Config.profile), b -> {
            Config.save();
            Config.profile = Config.profile % 3 + 1;
            Config.load();
            rebuildWidgets();
        }).bounds(width / 2 - 75, 30 + ((i + 1) / 2) * 24 + 6, 150, 20).build());
    }

    private static Component label(Field f) {
        try {
            return Component.literal(f.getName() + ": " + (f.getBoolean(Config.current) ? "ON" : "OFF"));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
