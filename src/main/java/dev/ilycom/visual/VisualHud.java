package dev.ilycom.visual;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class VisualHud {
    private VisualHud() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        ModConfig cfg = ModConfig.INSTANCE;
        int y = 8;
        if (cfg.showCoordinates) {
            y = line(context, "XYZ  " + String.format("%.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()), y);
        }
        if (cfg.showFps) {
            y = line(context, "FPS  " + client.getCurrentFps(), y);
        }
        if (cfg.showDirection) {
            float yaw = client.player.getYaw();
            int direction = Math.floorMod(Math.round(yaw / 90.0f), 4);
            String[] names = {"ЮГ", "ЗАПАД", "СЕВЕР", "ВОСТОК"};
            line(context, "НАПРАВЛЕНИЕ  " + names[direction], y);
        }
        if (cfg.keystrokes) drawKeystrokes(context, client);
    }

    private static void drawKeystrokes(DrawContext context, MinecraftClient client) {
        long window = client.getWindow().getHandle();
        int x = 12;
        int y = client.getWindow().getScaledHeight() - 66;
        key(context, window, x + 25, y, "W", GLFW.GLFW_KEY_W);
        key(context, window, x, y + 25, "A", GLFW.GLFW_KEY_A);
        key(context, window, x + 25, y + 25, "S", GLFW.GLFW_KEY_S);
        key(context, window, x + 50, y + 25, "D", GLFW.GLFW_KEY_D);
        key(context, window, x, y + 50, "LMB", GLFW.GLFW_MOUSE_BUTTON_LEFT);
        key(context, window, x + 50, y + 50, "RMB", GLFW.GLFW_MOUSE_BUTTON_RIGHT);
    }

    private static void key(DrawContext context, long window, int x, int y, String label, int code) {
        boolean mouse = label.endsWith("MB");
        boolean pressed = mouse ? GLFW.glfwGetMouseButton(window, code) == GLFW.GLFW_PRESS
                : GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS;
        int width = label.length() > 1 ? 44 : 22;
        context.fill(x, y, x + width, y + 20, pressed ? 0xE84D79B8 : 0xB910121A);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal(label), x + width / 2, y + 6, 0xFFEAF0FF);
    }

    private static int line(DrawContext context, String value, int y) {
        int width = MinecraftClient.getInstance().textRenderer.getWidth(value);
        context.fill(7, y - 2, width + 19, y + 12, 0xA910121A);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal(value), 13, y, 0xFFEAF0FF);
        return y + 17;
    }
}
