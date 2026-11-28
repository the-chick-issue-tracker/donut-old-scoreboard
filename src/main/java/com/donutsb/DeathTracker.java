package com.donutsb;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;

/** Counts deaths locally: +1 each time the death screen opens. */
public final class DeathTracker {
    private static boolean inDeath = false;

    private DeathTracker() {}

    public static void tick(Minecraft mc) {
        if (mc.screen instanceof DeathScreen) {
            if (!inDeath) {
                inDeath = true;
                if (SidebarRenderer.isDonutServer(mc)) {
                    Config.get().deaths++;
                    Config.save();
                }
            }
        } else {
            inDeath = false;
        }
    }
}
