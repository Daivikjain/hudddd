package clientutils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Single config file shared by every feature. Freecam intentionally has no settings. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("clientutils.json");

    public static final float GAMMA_MIN = 1.0F, GAMMA_MAX = 15.0F;
    public static final float ZOOM_MIN = 1.5F, ZOOM_MAX = 50.0F;

    // Gamma
    public boolean gammaEnabled = false;
    public float gammaLevel = 12.0F;
    // Free look
    public boolean freelookToggle = false;
    public boolean freelookThirdPerson = true;
    // Zoom
    public float zoomFactor = 4.0F;
    public boolean zoomSmooth = true;
    public boolean zoomScroll = true;
    public boolean zoomSlowMouse = true;
    // General
    public boolean messages = true;

    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
                if (loaded != null) instance = loaded;
            }
        } catch (IOException | RuntimeException ignored) {
            instance = new Config();
        }
        instance.sanitize();
        save();
    }

    public static void save() {
        instance.sanitize();
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException ignored) {
        }
    }

    private void sanitize() {
        gammaLevel = clamp(gammaLevel, GAMMA_MIN, GAMMA_MAX);
        zoomFactor = clamp(zoomFactor, ZOOM_MIN, ZOOM_MAX);
    }

    private static float clamp(float v, float lo, float hi) {
        return Float.isNaN(v) ? lo : Math.max(lo, Math.min(hi, v));
    }
}
