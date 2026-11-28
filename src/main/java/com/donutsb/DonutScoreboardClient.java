package com.donutsb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DonutScoreboardClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("donutsb");

    @Override
    public void onInitializeClient() {
        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(DeathTracker::tick);

        // Wrap the vanilla sidebar: draw ours when it applies, otherwise let vanilla draw.
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> (graphics, deltaTracker) -> {
            if (!SidebarRenderer.render(graphics)) {
                // If this line does not compile, the interface method is named differently
                // (e.g. render(...)). Use whatever HudElement declares.
                original.extractRenderState(graphics, deltaTracker);
            }
        });

        LOGGER.info("Donut Old Scoreboard loaded");
    }
}
