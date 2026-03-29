package com.simpleadminmanager.listeners;

import com.simpleadminmanager.SimpleAdminManager;
import com.simpleadminmanager.utils.MessageUtil;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MuteChatListener implements Listener {

    private final SimpleAdminManager plugin;
    private final Map<UUID, Long> lastMuteNoticeMs = new ConcurrentHashMap<>();

    public MuteChatListener(SimpleAdminManager plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getMuteManager().isMuted(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);

        long now = System.currentTimeMillis();
        Long prev = lastMuteNoticeMs.put(player.getUniqueId(), now);
        if (prev != null && now - prev < 400L) {
            return;
        }

        var mm = plugin.getMuteManager();
        String pLoc = plugin.getLocaleManager().getLocaleKey(player);
        String duration = mm.formatRemainingDuration(player.getUniqueId(), pLoc);
        String reason = mm.getMuteReason(player.getUniqueId());

        String raw = plugin.getLocaleManager().text(player, "messages.mute-chat-blocked-hint");
        Component hint = MessageUtil.componentFromConfig(MessageUtil.applyPlaceholders(raw, Map.of(
                "duration", duration.isEmpty() ? "—" : duration,
                "reason", reason.isEmpty() ? "—" : reason
        )));

        Bukkit.getScheduler().runTask(plugin, () -> player.sendMessage(hint));
    }
}
