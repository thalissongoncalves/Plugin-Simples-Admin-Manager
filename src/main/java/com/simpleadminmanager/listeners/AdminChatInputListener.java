package com.simpleadminmanager.listeners;

import com.simpleadminmanager.SimpleAdminManager;
import com.simpleadminmanager.utils.AdministrationActions;
import com.simpleadminmanager.utils.MessageUtil;
import com.simpleadminmanager.utils.PendingChatInput;
import com.simpleadminmanager.utils.SimpleAdminPerms;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatEvent;

import java.util.Map;

public final class AdminChatInputListener implements Listener {

    private final SimpleAdminManager plugin;

    public AdminChatInputListener(SimpleAdminManager plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerChat(PlayerChatEvent event) {
        Player admin = event.getPlayer();
        PendingChatInput pending = plugin.getPendingInputs().peek(admin.getUniqueId());
        if (pending == null) {
            return;
        }
        event.setCancelled(true);
        plugin.getPendingInputs().take(admin.getUniqueId());

        String msg = event.getMessage();
        if (plugin.getLocaleManager().isCancelChatInput(admin, msg)) {
            MessageUtil.sendPlain(admin, "chat-input-cancelled", Map.of());
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> apply(admin, pending, msg));
    }

    private void apply(Player admin, PendingChatInput pending, String reason) {
        switch (pending.getKind()) {
            case KICK_REASON -> {
                if (!SimpleAdminPerms.canKick(admin)) {
                    MessageUtil.send(admin, "no-permission-action");
                    return;
                }
                Player target = Bukkit.getPlayer(pending.getTargetPlayer());
                if (target == null) {
                    MessageUtil.send(admin, "player-offline");
                    return;
                }
                AdministrationActions.kick(admin, target, reason);
            }
            case BAN_REASON -> {
                if (!SimpleAdminPerms.canBan(admin)) {
                    MessageUtil.send(admin, "no-permission-action");
                    return;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(pending.getTargetPlayer());
                if (!target.hasPlayedBefore() && !target.isOnline()) {
                    MessageUtil.send(admin, "player-offline");
                    return;
                }
                AdministrationActions.banOffline(admin, target, reason, pending.getDurationMillis());
            }
            case MUTE_REASON -> {
                if (!SimpleAdminPerms.canMute(admin)) {
                    MessageUtil.send(admin, "no-permission-action");
                    return;
                }
                AdministrationActions.muteByUuid(admin, pending.getTargetPlayer(), reason, pending.getDurationMillis());
            }
            case WARN_REASON -> {
                if (!SimpleAdminPerms.canWarn(admin)) {
                    MessageUtil.send(admin, "no-permission-action");
                    return;
                }
                Player target = Bukkit.getPlayer(pending.getTargetPlayer());
                if (target == null) {
                    MessageUtil.send(admin, "player-offline");
                    return;
                }
                AdministrationActions.warn(admin, target, reason);
            }
        }
    }
}
