package com.daycounter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class DayCounterSettings {
    enum Mode {
        FULL,
        DAY
    }

    static final int DEFAULT_FULL_ACCENT = 0xFFAA00;
    static final int DEFAULT_DAY_ACCENT = 0xFFFFFF;
    static final int[] COLORS = {0xFFAA00, 0xFF5555, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5555FF, 0xAA55FF, 0xFF55FF, 0xFFFFFF};
    static final String[] COLOR_KEYS = {"orange", "red", "yellow", "green", "cyan", "blue", "purple", "pink", "white"};

    private static Mode mode = Mode.FULL;
    private static int fullAccent = DEFAULT_FULL_ACCENT;
    private static int dayAccent = DEFAULT_DAY_ACCENT;

    private DayCounterSettings() {
    }

    static Mode mode() {
        return mode;
    }

    static int fullAccent() {
        return fullAccent;
    }

    static int dayAccent() {
        return dayAccent;
    }

    static int fullAccentIndex() {
        return colorIndex(fullAccent);
    }

    static int dayAccentIndex() {
        return colorIndex(dayAccent);
    }

    static void toggleMode() {
        mode = mode == Mode.FULL ? Mode.DAY : Mode.FULL;
    }

    static void cycleFullAccent() {
        fullAccent = COLORS[(colorIndex(fullAccent) + 1) % COLORS.length];
    }

    static void cycleDayAccent() {
        dayAccent = COLORS[(colorIndex(dayAccent) + 1) % COLORS.length];
    }

    static void reset() {
        mode = Mode.FULL;
        fullAccent = DEFAULT_FULL_ACCENT;
        dayAccent = DEFAULT_DAY_ACCENT;
    }

    static void load() {
        Path path = configPath();
        if (!Files.isRegularFile(path)) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            properties.load(in);
        } catch (IOException | IllegalArgumentException ignored) {
            return;
        }
        mode = "day".equalsIgnoreCase(properties.getProperty("mode")) ? Mode.DAY : Mode.FULL;
        fullAccent = readColor(properties, "fullAccent", DEFAULT_FULL_ACCENT);
        dayAccent = readColor(properties, "dayAccent", DEFAULT_DAY_ACCENT);
    }

    static void save() {
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, "mode=" + (mode == Mode.DAY ? "day" : "full")
                + "\nfullAccent=" + String.format(Locale.ROOT, "%06X", fullAccent)
                + "\ndayAccent=" + String.format(Locale.ROOT, "%06X", dayAccent) + "\n");
        } catch (IOException ignored) {
        }
    }

    private static int readColor(Properties properties, String key, int fallback) {
        try {
            int color = Integer.parseInt(properties.getProperty(key, ""), 16) & 0xFFFFFF;
            return isPreset(color) ? color : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean isPreset(int color) {
        for (int preset : COLORS) {
            if (preset == color) {
                return true;
            }
        }
        return false;
    }

    private static int colorIndex(int color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == color) {
                return i;
            }
        }
        return 0;
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("daycounter.properties");
    }
}
