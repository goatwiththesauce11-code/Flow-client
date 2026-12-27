package flow.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;

final class Settings {
    static final String[] NAMES = {"FPS", "Coordinates", "Direction", "Ping", "Keystrokes"};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("flowclient.properties");
    private static final Properties P = new Properties();

    static void load() {
        try (var in = Files.newInputStream(FILE)) { P.load(in); } catch (IOException ignored) { }
    }
    static boolean on(String n) { return Boolean.parseBoolean(P.getProperty(n, "true")); }
    static void flip(String n) {
        P.setProperty(n, Boolean.toString(!on(n)));
        try (var out = Files.newOutputStream(FILE)) { P.store(out, "Flow Client"); } catch (IOException ignored) { }
    }
}
