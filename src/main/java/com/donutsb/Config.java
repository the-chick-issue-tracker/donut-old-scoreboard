package com.donutsb;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved to .minecraft/config/donut-old-scoreboard.json (reloaded live every ~1 s). */
public final class Config {
    public boolean enabled = true;
    public boolean onlyOnDonut = true;
    public String serverMatch = "donutsmp";
    public boolean showBackground = true;
    public boolean showDeaths = true;
    public boolean showPing = true;
    public boolean debugDump = false;

    public int deaths = 0;

    // ---- layout
    /** Pixels; positive = right, negative = left. */
    public int offsetX = 0;
    /** Pixels; positive = down, negative = up. */
    public int offsetY = 0;
    /** Extra pixels added to the panel width (0 to 200). */
    public int extraWidth = 0;
    /** Height of each row in pixels (9 to 30). 9 = vanilla spacing. */
    public int lineHeight = 9;
    /** Space between the title and the first row in pixels (0 to 30). */
    public int titleGap = 4;

    public String title = "Donut SMP";
    public boolean titleBold = true;
    public String titleColor = "#2F9BFF";

    public String moneyColor = "#55FF55";
    public String moneyIconColor = "#55FF55";
    public String shardsColor = "#B44DFF";
    public String killsColor = "#FF3B3B";
    public String deathsColor = "#FF9A1F";
    public String playtimeColor = "#FFD83B";
    public String pingLabelColor = "#AAAAAA";
    public String pingValueColor = "#4DA6FF";
    public String labelColor = "#FFFFFF";

    public String deathsIcon = "\u2620";

    private static Config INSTANCE = new Config();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static long lastCheck = 0;
    private static long lastModified = 0;

    public static Config get() {
        return INSTANCE;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("donut-old-scoreboard.json");
    }

    private static long modified() {
        try {
            return Files.getLastModifiedTime(path()).toMillis();
        } catch (Exception e) {
            return 0;
        }
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                try (Reader r = Files.newBufferedReader(p)) {
                    Config c = GSON.fromJson(r, Config.class);
                    if (c != null) INSTANCE = c;
                }
            }
            save();
        } catch (Exception e) {
            DonutScoreboardClient.LOGGER.warn("Could not load config", e);
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(INSTANCE, w);
        } catch (Exception e) {
            DonutScoreboardClient.LOGGER.warn("Could not save config", e);
        }
        lastModified = modified();
    }

    /** Re-reads the file if it changed (checked at most once per second). */
    public static void reloadIfChanged() {
        long now = System.currentTimeMillis();
        if (now - lastCheck < 1000) return;
        lastCheck = now;
        try {
            long m = modified();
            if (m == 0 || m == lastModified) return;
            try (Reader r = Files.newBufferedReader(path())) {
                Config c = GSON.fromJson(r, Config.class);
                if (c != null) INSTANCE = c;
            }
            lastModified = m;
        } catch (Exception e) {
            // half-written or invalid JSON: keep the old settings and retry
        }
    }

    public static int color(String hex, int fallback) {
        try {
            return Integer.decode(hex.trim()) & 0xFFFFFF;
        } catch (Exception e) {
            return fallback;
        }
    }
}
