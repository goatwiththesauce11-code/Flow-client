package flow.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class FlowMenu extends Screen {
    private static final Identifier ICON = Identifier.fromNamespaceAndPath("flowclient", "icon.png");
    private static final int W = 180, ROW = 22, H = 48 + ROW * 5;

    FlowMenu() { super(Component.literal("Flow Client")); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = (width - W) / 2, y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF01B1A2E);
        g.blit(RenderPipelines.GUI_TEXTURED, ICON, x + 8, y + 8, 0, 0, 28, 28, 28, 28);
        g.drawString(font, "Flow Client", x + 44, y + 18, 0xFFE8E6F2);
        for (int i = 0; i < Settings.NAMES.length; i++) {
            String n = Settings.NAMES[i];
            int top = y + 42 + i * ROW;
            boolean hover = mx >= x && mx < x + W && my >= top && my < top + ROW;
            if (hover) g.fill(x, top, x + W, top + ROW, 0xFF34324E);
            g.drawString(font, n, x + 12, top + 7, 0xFFE8E6F2);
            boolean on = Settings.on(n);
            g.fill(x + W - 36, top + 6, x + W - 12, top + 16, on ? 0xFFFFB85C : 0xFF55536E);
            int knob = x + W - (on ? 22 : 34);
            g.fill(knob, top + 7, knob + 8, top + 15, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        int x = (width - W) / 2, top = (height - H) / 2 + 42;
        int i = (int) Math.floor((e.y() - top) / ROW);
        if (e.button() == 0 && e.x() >= x && e.x() < x + W && i >= 0 && i < Settings.NAMES.length) {
            Settings.flip(Settings.NAMES[i]);
            return true;
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
