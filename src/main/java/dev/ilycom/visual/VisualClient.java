package dev.ilycom.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VisualClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("MinecraftNewVisual");
    private static KeyBinding menuKey;
    private static double originalGamma = 1.0;
    private static boolean gammaCaptured = false;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.minecraftnewvisual.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.misc"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!gammaCaptured) { originalGamma = client.options.getGamma().getValue(); gammaCaptured = true; }
            client.options.getGamma().setValue(ModConfig.INSTANCE.fullBright ? 16.0 : originalGamma);
            while (menuKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(VisualRenderer::render);
        HudRenderCallback.EVENT.register(VisualHud::render);
        LOGGER.info("Minecraft New Visual loaded");
    }
}
