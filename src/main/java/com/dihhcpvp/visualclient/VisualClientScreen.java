package com.dihhcpvp.visualclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class VisualClientScreen extends Screen {
    private float open = 0.0f;
    private boolean hudEdit = false;
    private String tab = "Modules";
    private DragTarget dragging = DragTarget.NONE;
    private int dragOffsetX, dragOffsetY;

    private enum DragTarget { NONE, INFO, KEYS, EFFECTS }

    public VisualClientScreen() { super(Text.literal("dihhcpvp's Visual Client")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        open += (1.0f - open) * 0.22f;

        int panelW = 330, panelH = 250;
        int left = width / 2 - panelW / 2;
        int targetTop = height / 2 - panelH / 2;
        int top = targetTop + Math.round((1.0f - open) * 24);
        int alpha = Math.min(245, Math.max(0, (int)(open * 245)));
        int panel = (alpha << 24) | (DihhcpvpVisualClient.theme.panel & 0x00FFFFFF);
        int accent = DihhcpvpVisualClient.accent();

        context.fill(left, top, left + panelW, top + panelH, panel);
        context.fill(left, top, left + panelW, top + 3, accent);
        context.drawText(textRenderer, "DIHHCPVP'S", left + 16, top + 13, 0xFFFFFFFF, true);
        context.drawText(textRenderer, "VISUAL CLIENT", left + 16, top + 26, accent, true);
        context.drawText(textRenderer, "1.21.11  /  FABRIC", left + 205, top + 19, 0xFFAAA4B8, false);

        drawTab(context, left + 16, top + 49, 94, "Modules", tab.equals("Modules"), mouseX, mouseY);
        drawTab(context, left + 116, top + 49, 94, "Themes", tab.equals("Themes"), mouseX, mouseY);
        drawTab(context, left + 216, top + 49, 98, "HUD Editor", tab.equals("HUD Editor"), mouseX, mouseY);

        if (tab.equals("Modules")) drawModules(context, left, top, mouseX, mouseY);
        else if (tab.equals("Themes")) drawThemes(context, left, top, mouseX, mouseY);
        else drawHudEditor(context, left, top, mouseX, mouseY, delta);

        context.drawText(textRenderer, "RIGHT SHIFT  •  OPEN / CLOSE", left + 16, top + panelH - 18, 0xFFAAA4B8, false);
        super.render(context, mouseX, mouseY, delta);
        if (Effects.snow) Effects.drawSnow(context, width, height);
    }

    private void drawTab(DrawContext c, int x, int y, int w, String label, boolean active, int mx, int my) {
        int bg = active ? DihhcpvpVisualClient.theme.accentDark : 0xAA292633;
        c.fill(x, y, x + w, y + 22, bg);
        c.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 7, active ? 0xFFFFFFFF : 0xFFBDB8C9);
    }

    private void drawModules(DrawContext c, int left, int top, int mx, int my) {
        int x1 = left + 16, x2 = left + 169, y = top + 82;
        drawModule(c, x1, y, "FPS Counter", DihhcpvpVisualClient.showFps, mx, my);
        drawModule(c, x2, y, "Coordinates", DihhcpvpVisualClient.showCoordinates, mx, my);
        drawModule(c, x1, y + 38, "Keystrokes", DihhcpvpVisualClient.showKeystrokes, mx, my);
        drawModule(c, x2, y + 38, "Potion Effects", DihhcpvpVisualClient.showPotionEffects, mx, my);
        drawModule(c, x1, y + 76, "Winter Snow", Effects.snow, mx, my);
        drawModule(c, x2, y + 76, "Mist", Effects.mist, mx, my);
        drawModule(c, x1, y + 114, "Glass Rain", Effects.rain, mx, my);
        drawModule(c, x2, y + 114, "Chroma", Effects.chroma, mx, my);
    }

    private void drawModule(DrawContext c, int x, int y, String name, boolean enabled, int mx, int my) {
        boolean hover = inside(mx, my, x, y, 145, 29);
        c.fill(x, y, x + 145, y + 29, hover ? 0xFF302B3B : 0xCC24232D);
        c.fill(x, y, x + 3, y + 29, enabled ? DihhcpvpVisualClient.accent() : 0xFF55515E);
        c.drawText(textRenderer, name, x + 11, y + 10, 0xFFFFFFFF, false);
        c.fill(x + 112, y + 8, x + 136, y + 21, enabled ? DihhcpvpVisualClient.theme.accentDark : 0xFF514D58);
        c.drawCenteredTextWithShadow(textRenderer, enabled ? "ON" : "OFF", x + 124, y + 11, 0xFFFFFFFF);
    }

    private void drawThemes(DrawContext c, int left, int top, int mx, int my) {
        c.drawText(textRenderer, "Choose an accent and panel style", left + 16, top + 83, 0xFFBDB8C9, false);
        DihhcpvpVisualClient.Theme[] themes = DihhcpvpVisualClient.Theme.values();
        for (int i = 0; i < themes.length; i++) {
            int x = left + 16 + (i % 2) * 153;
            int y = top + 105 + (i / 2) * 38;
            var t = themes[i];
            boolean selected = DihhcpvpVisualClient.theme == t;
            c.fill(x, y, x + 145, y + 29, selected ? 0xFF302B3B : 0xCC24232D);
            c.fill(x, y, x + 5, y + 29, t.accent);
            c.drawText(textRenderer, t.label, x + 13, y + 10, 0xFFFFFFFF, false);
            if (selected) c.drawText(textRenderer, "SELECTED", x + 82, y + 10, t.accent, false);
        }
    }

    private void drawHudEditor(DrawContext c, int left, int top, int mx, int my, float delta) {
        c.drawText(textRenderer, "Drag a widget to move it. Toggle HUD modules in Modules.", left + 16, top + 82, 0xFFBDB8C9, false);
        c.drawText(textRenderer, "Widgets are shown on the game HUD when you close this menu.", left + 16, top + 95, 0xFFAAA4B8, false);
        DihhcpvpVisualClient.renderHud(c, true, mx, my);
        c.fill(left + 16, top + 181, left + 314, top + 205, 0xAA292633);
        c.drawCenteredTextWithShadow(textRenderer, "CLICK + DRAG HUD PANELS", left + 165, top + 189, DihhcpvpVisualClient.accent());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x(), mouseY = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        int left = width / 2 - 165, top = height / 2 - 125;
        if (inside((int)mouseX, (int)mouseY, left + 16, top + 49, 94, 22)) { tab = "Modules"; return true; }
        if (inside((int)mouseX, (int)mouseY, left + 116, top + 49, 94, 22)) { tab = "Themes"; return true; }
        if (inside((int)mouseX, (int)mouseY, left + 216, top + 49, 98, 22)) { tab = "HUD Editor"; return true; }

        if (tab.equals("Modules")) {
            int x1 = left + 16, x2 = left + 169, y = top + 82;
            if (inside((int)mouseX, (int)mouseY, x1, y, 145, 29)) DihhcpvpVisualClient.showFps = !DihhcpvpVisualClient.showFps;
            else if (inside((int)mouseX, (int)mouseY, x2, y, 145, 29)) DihhcpvpVisualClient.showCoordinates = !DihhcpvpVisualClient.showCoordinates;
            else if (inside((int)mouseX, (int)mouseY, x1, y + 38, 145, 29)) DihhcpvpVisualClient.showKeystrokes = !DihhcpvpVisualClient.showKeystrokes;
            else if (inside((int)mouseX, (int)mouseY, x2, y + 38, 145, 29)) DihhcpvpVisualClient.showPotionEffects = !DihhcpvpVisualClient.showPotionEffects;
            else if (inside((int)mouseX, (int)mouseY, x1, y + 76, 145, 29)) Effects.snow = !Effects.snow;
            else if (inside((int)mouseX, (int)mouseY, x2, y + 76, 145, 29)) Effects.mist = !Effects.mist;
            else if (inside((int)mouseX, (int)mouseY, x1, y + 114, 145, 29)) Effects.rain = !Effects.rain;
            else if (inside((int)mouseX, (int)mouseY, x2, y + 114, 145, 29)) Effects.chroma = !Effects.chroma;
            else return super.mouseClicked(click, doubled);
            return true;
        }
        if (tab.equals("Themes")) {
            var themes = DihhcpvpVisualClient.Theme.values();
            for (int i = 0; i < themes.length; i++) {
                int x = left + 16 + (i % 2) * 153, y = top + 105 + (i / 2) * 38;
                if (inside((int)mouseX, (int)mouseY, x, y, 145, 29)) {
                    DihhcpvpVisualClient.theme = themes[i]; return true;
                }
            }
        }
        if (tab.equals("HUD Editor")) {
            dragging = targetAt((int)mouseX, (int)mouseY);
            if (dragging != DragTarget.NONE) {
                int[] pos = position(dragging);
                dragOffsetX = (int)mouseX - pos[0]; dragOffsetY = (int)mouseY - pos[1];
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x(), mouseY = click.y();
        if (click.button() == 0 && dragging != DragTarget.NONE) {
            int x = Math.max(0, Math.min(width - 40, (int)mouseX - dragOffsetX));
            int y = Math.max(0, Math.min(height - 30, (int)mouseY - dragOffsetY));
            switch (dragging) {
                case INFO -> { DihhcpvpVisualClient.infoX = x; DihhcpvpVisualClient.infoY = y; }
                case KEYS -> { DihhcpvpVisualClient.keysX = x; DihhcpvpVisualClient.keysY = y; }
                case EFFECTS -> { DihhcpvpVisualClient.effectsX = x; DihhcpvpVisualClient.effectsY = y; }
            }
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) { dragging = DragTarget.NONE; return true; }
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (DihhcpvpVisualClient.openMenuKey.matchesKey(input)) { close(); return true; }
        return super.keyPressed(input);
    }

    private DragTarget targetAt(int x, int y) {
        if ((DihhcpvpVisualClient.showFps || DihhcpvpVisualClient.showCoordinates) && inside(x, y, DihhcpvpVisualClient.infoX, DihhcpvpVisualClient.infoY, 142, 60)) return DragTarget.INFO;
        if (DihhcpvpVisualClient.showKeystrokes && inside(x, y, DihhcpvpVisualClient.keysX, DihhcpvpVisualClient.keysY, 78, 57)) return DragTarget.KEYS;
        if (DihhcpvpVisualClient.showPotionEffects && inside(x, y, DihhcpvpVisualClient.effectsX, DihhcpvpVisualClient.effectsY, 132, 28)) return DragTarget.EFFECTS;
        return DragTarget.NONE;
    }

    private int[] position(DragTarget target) {
        return switch (target) {
            case INFO -> new int[]{DihhcpvpVisualClient.infoX, DihhcpvpVisualClient.infoY};
            case KEYS -> new int[]{DihhcpvpVisualClient.keysX, DihhcpvpVisualClient.keysY};
            case EFFECTS -> new int[]{DihhcpvpVisualClient.effectsX, DihhcpvpVisualClient.effectsY};
            default -> new int[]{0, 0};
        };
    }

    private boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override public boolean shouldPause() { return false; }
}
