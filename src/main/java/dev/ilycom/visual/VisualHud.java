package dev.ilycom.visual;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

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
    }

    private static int line(DrawContext context, String value, int y) {
        int width = MinecraftClient.getInstance().textRenderer.getWidth(value);
        context.fill(7, y - 2, width + 19, y + 12, 0xA910121A);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal(value), 13, y, 0xFFEAF0FF);
        return y + 17;
    }
}
