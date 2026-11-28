package com.donutsb;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.DeathScreen;

/** Counts deaths locally: +1 each time the death screen opens. */
public final class DeathTracker {
    private static boolean inDeath = false;

    private DeathTracker() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof DeathScreen && !inDeath) {
                inDeath = true;
                ScreenEvents.remove(screen).register(s -> inDeath = false);
                if (SidebarRenderer.isDonutServer(client)) {
                    Config.get().deaths++;
                    Config.save();
                }
            }
        });
    }
}
