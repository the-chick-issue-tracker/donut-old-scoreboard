package com.donutsb;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved to .minecraft/config/donut-old-scoreboard.json */
public final class Config {
    public boolean enabled = true;
    /** Only replace the sidebar when the server address contains serverMatch. */
    public boolean onlyOnDonut = true;
    public String serverMatch = "donutsmp";
    public boolean showBackground = true;
    public boolean showDeaths = true;
    public boolean showPing = true;
    /** Logs every sidebar line (text + code points) to latest.log every 5 s. */
    public boolean debugDump = false;

    /** Local death counter (the new scoreboard no longer sends it). Edit to your real value. */
    public int deaths = 0;

    public String title = "Donut SMP";
    public boolean titleBold = true;
    public String titleColor = "#2F9BFF";

    public String moneyColor = "#55FF55";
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

    public static Config get() {
        return INSTANCE;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("donut-old-scoreboard.json");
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
    }

    public static int color(String hex, int fallback) {
        try {
            return Integer.decode(hex.trim()) & 0xFFFFFF;
        } catch (Exception e) {
            return fallback;
        }
    }
}
