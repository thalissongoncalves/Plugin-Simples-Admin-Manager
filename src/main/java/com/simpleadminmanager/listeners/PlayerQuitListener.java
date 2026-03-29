package com.simpleadminmanager.listeners;

import com.simpleadminmanager.SimpleAdminManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerQuitListener implements Listener {

    private final SimpleAdminManager plugin;

    public PlayerQuitListener(SimpleAdminManager plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        var id = event.getPlayer().getUniqueId();
        plugin.getPendingInputs().clear(id);
        plugin.getGuiClickGuard().clear(id);
    }
}
