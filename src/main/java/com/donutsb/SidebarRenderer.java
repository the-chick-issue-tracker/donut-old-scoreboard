package com.donutsb;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public final class SidebarRenderer {
    private static long lastDump = 0;

    private record Row(String icon, Style iconStyle, String value) {}

    private SidebarRenderer() {}

    public static boolean isDonutServer(Minecraft mc) {
        Config c = Config.get();
        if (!c.onlyOnDonut) return mc.getCurrentServer() != null;
        ServerData sd = mc.getCurrentServer();
        return sd != null && sd.ip != null
                && sd.ip.toLowerCase(Locale.ROOT).contains(c.serverMatch.toLowerCase(Locale.ROOT));
    }

    /** @return true if we drew the sidebar (vanilla must then be skipped). */
    public static boolean render(GuiGraphicsExtractor g) {
        Config.reloadIfChanged();
        Minecraft mc = Minecraft.getInstance();
        Config cfg = Config.get();
        if (!cfg.enabled || mc.level == null || mc.player == null) return false;
        if (!isDonutServer(mc)) return false;

        Scoreboard sb = mc.level.getScoreboard();
        Objective obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (obj == null) return false;

        // ---- read lines in the same order vanilla shows them
        List<PlayerScoreEntry> entries = new ArrayList<>(sb.listPlayerScores(obj));
        entries.removeIf(PlayerScoreEntry::isHidden);
        entries.sort((a, b) -> {
            int c = Integer.compare(b.value(), a.value());
            return c != 0 ? c : a.owner().compareToIgnoreCase(b.owner());
        });

        List<Component> raw = new ArrayList<>();
        for (PlayerScoreEntry e : entries) {
            PlayerTeam team = sb.getPlayersTeam(e.owner());
            raw.add(PlayerTeam.formatNameForTeam(team, e.ownerName()));
        }

        if (cfg.debugDump && System.currentTimeMillis() - lastDump > 5000) {
            lastDump = System.currentTimeMillis();
            DonutScoreboardClient.LOGGER.info("Sidebar title: '{}'", obj.getDisplayName().getString());
            for (int i = 0; i < raw.size(); i++) {
                String s = raw.get(i).getString();
                String cps = s.codePoints().mapToObj(cp -> String.format("U+%04X", cp))
                        .collect(Collectors.joining(" "));
                DonutScoreboardClient.LOGGER.info("[{}] '{}' {}", i, s, cps);
            }
        }

        // ---- parse "<icon> <value>" rows (the new layout has no labels)
        List<Row> rows = new ArrayList<>();
        for (Component line : raw) {
            Row r = parse(line);
            if (r != null) rows.add(r);
        }
        // Expected new layout: money, shards, kills, playtime. Otherwise let vanilla draw.
        if (rows.size() < 4) return false;

        int cMoney = Config.color(cfg.moneyColor, 0x55FF55);
        int cMoneyIcon = Config.color(cfg.moneyIconColor, 0x55FF55);
        int cShards = Config.color(cfg.shardsColor, 0xB44DFF);
        int cKills = Config.color(cfg.killsColor, 0xFF3B3B);
        int cDeaths = Config.color(cfg.deathsColor, 0xFF9A1F);
        int cPlay = Config.color(cfg.playtimeColor, 0xFFD83B);
        int cLabel = Config.color(cfg.labelColor, 0xFFFFFF);

        Row money = rows.get(0);
        money = new Row(money.icon(), money.iconStyle().withColor(cMoneyIcon), money.value());

        List<Component> out = new ArrayList<>();
        out.add(build(money, "Money", cLabel, cMoney));
        out.add(build(rows.get(1), "Shards", cLabel, cShards));
        out.add(build(rows.get(2), "Kills", cLabel, cKills));
        if (cfg.showDeaths) {
            Row deaths = new Row(cfg.deathsIcon, Style.EMPTY.withColor(cDeaths), String.valueOf(cfg.deaths));
            out.add(build(deaths, "Deaths", cLabel, cDeaths));
        }
        out.add(build(rows.get(3), "Playtime", cLabel, cPlay));
        // any extra lines the server may add later: show them untouched
        for (int i = 4; i < rows.size(); i++) out.add(raw.get(i));

        if (cfg.showPing) {
            out.add(Component.empty());
            int ping = 0;
            if (mc.getConnection() != null) {
                PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (info != null) ping = info.getLatency();
            }
            out.add(Component.empty()
                    .append(Component.literal("Ping: ")
                            .withStyle(Style.EMPTY.withColor(Config.color(cfg.pingLabelColor, 0xAAAAAA))))
                    .append(Component.literal(ping + "ms")
                            .withStyle(Style.EMPTY.withColor(Config.color(cfg.pingValueColor, 0x4DA6FF)))));
        }

        Component title = Component.literal(cfg.title).withStyle(
                Style.EMPTY.withColor(Config.color(cfg.titleColor, 0x2F9BFF)).withBold(cfg.titleBold));

        draw(g, mc.font, title, out, cfg);
        return true;
    }

    private static Row parse(Component line) {
        String plain = line.getString().strip();
        if (plain.isEmpty()) return null;

        final Style[] first = {Style.EMPTY};
        final boolean[] found = {false};
        line.visit((style, text) -> {
            if (!found[0] && !text.isBlank()) {
                first[0] = style;
                found[0] = true;
            }
            return Optional.empty();
        }, Style.EMPTY);

        int sp = -1;
        for (int i = 0; i < plain.length(); i++) {
            if (Character.isWhitespace(plain.charAt(i))) { sp = i; break; }
        }
        if (sp < 0) return new Row("", first[0], plain);
        return new Row(plain.substring(0, sp), first[0], plain.substring(sp).strip());
    }

    private static Component build(Row r, String label, int labelColor, int valueColor) {
        var c = Component.empty();
        if (!r.icon().isEmpty()) {
            c.append(Component.literal(r.icon()).withStyle(r.iconStyle()));
            c.append(Component.literal(" "));
        }
        c.append(Component.literal(label + " ").withStyle(Style.EMPTY.withColor(labelColor)));
        c.append(Component.literal(r.value()).withStyle(Style.EMPTY.withColor(valueColor)));
        return c;
    }

    private static void draw(GuiGraphicsExtractor g, Font font, Component title,
                             List<Component> lines, Config cfg) {
        final int fh = 9; // font height
        int lh = Math.max(fh, Math.min(30, cfg.lineHeight));
        int gap = Math.max(0, Math.min(30, cfg.titleGap));
        int extra = Math.max(0, Math.min(200, cfg.extraWidth));

        int maxW = font.width(title);
        for (Component c : lines) maxW = Math.max(maxW, font.width(c));
        int panelW = maxW + extra;

        int bodyH = lines.size() * lh;
        int bottom = g.guiHeight() / 2 + bodyH / 3 + cfg.offsetY;
        int top = bottom - bodyH;
        int right = g.guiWidth() - 3 + cfg.offsetX;
        int left = right - panelW;

        int titleY = top - gap - fh;

        if (cfg.showBackground) {
            g.fill(left - 2, titleY - 1, right + 2, titleY + fh, 0x66000000);
            g.fill(left - 2, titleY + fh, right + 2, bottom, 0x4C000000);
        }

        int titleX = left + panelW / 2 - font.width(title) / 2;
        g.text(font, title, titleX, titleY, 0xFFFFFFFF, false);

        int textX = left + extra / 2;
        int y = top + (lh - fh) / 2;
        for (Component c : lines) {
            g.text(font, c, textX, y, 0xFFFFFFFF, false);
            y += lh;
        }
    }
}
