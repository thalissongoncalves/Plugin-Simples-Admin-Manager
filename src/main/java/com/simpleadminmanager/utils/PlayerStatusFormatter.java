package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PlayerStatusFormatter {

    private PlayerStatusFormatter() {
    }

    public static List<String> statusLoreForList(Player online, Player viewer) {
        UUID id = online.getUniqueId();
        SimpleAdminManager plugin = SimpleAdminManager.getInstance();
        MuteManager mm = plugin.getMuteManager();
        LocaleManager loc = plugin.getLocaleManager();
        String vLoc = loc.getLocaleKey(viewer);
        OfflinePlayer off = Bukkit.getOfflinePlayer(id);

        List<String> extra = new ArrayList<>();
        if (mm.isMuted(id)) {
            String line = MessageUtil.applyPlaceholders(
                    loc.text(viewer, "items.status-muted-lore"),
                    Map.of("remaining", mm.formatRemainingDuration(id, vLoc))
            );
            extra.add(line);
        }
        if (off.isBanned()) {
            extra.add(loc.text(viewer, "items.status-banned-lore"));
        }
        return extra;
    }
}
