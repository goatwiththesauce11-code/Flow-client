package flow.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

public class FlowClient implements ClientModInitializer {
    private static final int WHITE = 0xFFFFFFFF, ACCENT = 0xFFFFB85C, BG = 0x90000000;

    @Override
    public void onInitializeClient() {
        Settings.load();
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.flowclient.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new FlowMenu());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("flowclient", "hud"), (g, tick) -> draw(g));
    }

    private void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int y = 4;
        if (Settings.on("FPS")) y = line(g, "FPS: " + mc.getFps(), y, WHITE);
        if (Settings.on("Coordinates")) y = line(g, String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), y, WHITE);
        if (Settings.on("Direction")) y = line(g, "Facing: " + mc.player.getDirection().getName(), y, ACCENT);
        var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
        if (Settings.on("Ping") && info != null) y = line(g, "Ping: " + info.getLatency() + " ms", y, WHITE);
        if (!Settings.on("Keystrokes")) return;
        var o = mc.options;
        key(g, "W", o.keyUp, 26, y, 20);
        key(g, "A", o.keyLeft, 4, y + 22, 20);
        key(g, "S", o.keyDown, 26, y + 22, 20);
        key(g, "D", o.keyRight, 48, y + 22, 20);
        key(g, "SPACE", o.keyJump, 4, y + 44, 64);
    }

    private int line(GuiGraphics g, String text, int y, int color) {
        var font = Minecraft.getInstance().font;
        g.fill(2, y - 2, 8 + font.width(text), y + 10, BG);
        g.drawString(font, text, 5, y, color);
        return y + 12;
    }

    private void key(GuiGraphics g, String label, KeyMapping k, int x, int y, int w) {
        var font = Minecraft.getInstance().font;
        g.fill(x, y, x + w, y + 20, k.isDown() ? 0xC0FFFFFF : BG);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 6, k.isDown() ? 0xFF000000 : WHITE);
    }
}
