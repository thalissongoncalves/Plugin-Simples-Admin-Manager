package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class SoundEffects {

    private SoundEffects() {
    }

    public static void playGuiSuccess(Player player) {
        play(player, "sounds.gui-success", 1f, 1.2f);
    }

    public static void playGuiError(Player player) {
        play(player, "sounds.gui-error", 1f, 0.8f);
    }

    private static void play(Player player, String configPath, float defaultVol, float defaultPitch) {
        var cfg = SimpleAdminManager.getInstance().getConfig();
        String name = cfg.getString(configPath + ".sound", "");
        if (name == null || name.isBlank()) {
            return;
        }
        try {
            Sound sound = Sound.valueOf(name.trim().toUpperCase().replace('-', '_'));
            float vol = (float) cfg.getDouble(configPath + ".volume", defaultVol);
            float pitch = (float) cfg.getDouble(configPath + ".pitch", defaultPitch);
            player.playSound(player.getLocation(), sound, vol, pitch);
        } catch (IllegalArgumentException ignored) { }
    }
}
