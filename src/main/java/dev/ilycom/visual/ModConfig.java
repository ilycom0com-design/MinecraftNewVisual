package dev.ilycom.visual;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("minecraftnewvisual.json");
    public static final ModConfig INSTANCE = load();

    public boolean crystalEsp = true, crystalPlayers = true, crystalMobs = false, wallHack = true, wallHackPlayers = true, wallHackMobs = false, chinaHat = true, viewModel = false, ghostSelf = false, showCoordinates = true, showFps = true, showDirection = true, fullBright = false, keystrokes = true;
    public int crystals = 10, crystalR = 90, crystalG = 190, crystalB = 255;
    public float crystalDistance = 0.65f, crystalSize = 0.12f, crystalSpeed = 1.0f;
    public float hatRadius = 0.62f, hatHeight = 0.28f;
    public int hatR = 70, hatG = 190, hatB = 255;
    public float ghostAlpha = 0.35f;
    public HandSettings right = new HandSettings(), left = new HandSettings();

    public static final class HandSettings {
        public float x = 0, y = 0, z = 0, scale = 1, rotX = 0, rotY = 0, rotZ = 0;
    }
    private static ModConfig load() {
        try {
            if (Files.exists(FILE)) {
                ModConfig value = GSON.fromJson(Files.readString(FILE), ModConfig.class);
                if (value != null) return value;
            }
        } catch (Exception ignored) { }
        return new ModConfig();
    }
    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException exception) { VisualClient.LOGGER.error("Could not save config", exception); }
    }
}
