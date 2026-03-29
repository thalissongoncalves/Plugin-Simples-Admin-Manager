package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

/** Kick, ban, mute, warn e TP chamados pela GUI ou pelo chat. */
public final class AdministrationActions {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private AdministrationActions() {
    }

    private static boolean denySelfPunishment(Player admin, UUID targetId) {
        if (ModerationGuard.isSelf(admin, targetId)) {
            MessageUtil.send(admin, "cannot-punish-self");
            SoundEffects.playGuiError(admin);
            return true;
        }
        return false;
    }

    public static void kick(Player admin, Player target, String reason) {
        if (denySelfPunishment(admin, target.getUniqueId())) {
            return;
        }
        LocaleManager loc = SimpleAdminManager.getInstance().getLocaleManager();
        String kickText = MessageUtil.joinColoredLinesForUuid(target.getUniqueId(), "target-kick-screen", Map.of(
                "reason", reason,
                "admin", admin.getName()
        ));
        if (kickText.isEmpty()) {
            kickText = MessageUtil.colorize(MessageUtil.applyPlaceholders(
                    loc.textForPlayerUuid(target.getUniqueId(), "target-kick-screen-fallback"),
                    Map.of("reason", reason)));
        }
        target.kick(LEGACY.deserialize(kickText));

        String broadcastLine = MessageUtil.applyPlaceholders(
                loc.textDefault("messages.kick-broadcast"),
                Map.of(
                        "player", target.getName(),
                        "admin", admin.getName(),
                        "reason", reason
                )
        );
        Bukkit.broadcastMessage(MessageUtil.colorize(broadcastLine));

        MessageUtil.send(admin, "kick-applied-admin", Map.of(
                "player", target.getName(),
                "reason", reason
        ));
        SoundEffects.playGuiSuccess(admin);
    }

    public static void ban(Player admin, Player target, String reason, long durationMillis) {
        banOffline(admin, target, reason, durationMillis);
    }

    public static void banOffline(Player admin, OfflinePlayer target, String reason, long durationMillis) {
        if (denySelfPunishment(admin, target.getUniqueId())) {
            return;
        }
        BanHelper.ban(target, reason, durationMillis, admin.getName());
        String name = target.getName() != null ? target.getName() : target.getUniqueId().toString();
        String adminLoc = SimpleAdminManager.getInstance().getLocaleManager().getLocaleKey(admin);
        String durationLabel = DurationFormatUtil.banMuteLabel(durationMillis, adminLoc);
        MessageUtil.send(admin, "ban-applied-admin", Map.of(
                "player", name,
                "reason", reason,
                "duration", durationLabel
        ));
        SoundEffects.playGuiSuccess(admin);
    }

    public static void unban(Player admin, OfflinePlayer target) {
        if (denySelfPunishment(admin, target.getUniqueId())) {
            return;
        }
        if (!BanHelper.isBanned(target)) {
            MessageUtil.send(admin, "unban-not-banned");
            SoundEffects.playGuiError(admin);
            return;
        }
        BanHelper.unban(target);
        String name = target.getName() != null ? target.getName() : target.getUniqueId().toString();
        MessageUtil.send(admin, "unban-applied-admin", Map.of("player", name));
        SoundEffects.playGuiSuccess(admin);
    }

    public static void mute(Player admin, Player target, String reason, long durationMillis) {
        if (denySelfPunishment(admin, target.getUniqueId())) {
            return;
        }
        muteByUuid(admin, target.getUniqueId(), reason, durationMillis);
    }

    public static void muteByUuid(Player admin, UUID targetId, String reason, long durationMillis) {
        if (denySelfPunishment(admin, targetId)) {
            return;
        }
        OfflinePlayer off = Bukkit.getOfflinePlayer(targetId);
        String name = off.getName() != null ? off.getName() : targetId.toString();
        applyMute(admin, targetId, name, reason, durationMillis);
        Player online = off.getPlayer();
        if (online != null) {
            notifyMutedPlayer(online, admin.getName(), reason, durationMillis);
        }
        SoundEffects.playGuiSuccess(admin);
    }

    public static void unmute(Player admin, Player target) {
        if (denySelfPunishment(admin, target.getUniqueId())) {
            return;
        }
        MuteManager mm = SimpleAdminManager.getInstance().getMuteManager();
        if (!mm.isMuted(target.getUniqueId())) {
            MessageUtil.send(admin, "unmute-not-muted");
            SoundEffects.playGuiError(admin);
            return;
        }
        mm.unmute(target.getUniqueId());
        MessageUtil.send(admin, "unmute-applied-admin", Map.of("player", target.getName()));
        SoundEffects.playGuiSuccess(admin);
    }

    private static void notifyMutedPlayer(Player target, String adminName, String reason, long durationMillis) {
        String tLoc = SimpleAdminManager.getInstance().getLocaleManager().getLocaleKey(target);
        if (durationMillis <= 0) {
            MessageUtil.sendConfigLineList(target, "target-notify.mute-permanent", Map.of(
                    "reason", reason,
                    "admin", adminName
            ));
        } else {
            MessageUtil.sendConfigLineList(target, "target-notify.mute", Map.of(
                    "duration", DurationFormatUtil.banMuteLabel(durationMillis, tLoc),
                    "reason", reason,
                    "admin", adminName
            ));
        }
    }

    private static void applyMute(Player admin, UUID targetId, String displayName, String reason, long durationMillis) {
        MuteManager mm = SimpleAdminManager.getInstance().getMuteManager();
        String adminLoc = SimpleAdminManager.getInstance().getLocaleManager().getLocaleKey(admin);
        long expires;
        if (durationMillis <= 0) {
            expires = Long.MAX_VALUE;
            mm.mute(targetId, expires, reason);
            MessageUtil.send(admin, "mute-applied-admin-permanent", Map.of(
                    "player", displayName,
                    "reason", reason
            ));
        } else {
            expires = System.currentTimeMillis() + durationMillis;
            mm.mute(targetId, expires, reason);
            MessageUtil.send(admin, "mute-applied-admin", Map.of(
                    "player", displayName,
                    "until", mm.formatUntil(expires, adminLoc),
                    "reason", reason,
                    "duration", DurationFormatUtil.banMuteLabel(durationMillis, adminLoc)
            ));
        }
    }

    public static void warn(Player admin, Player target, String reason) {
        if (denySelfPunishment(admin, target.getUniqueId())) {
            return;
        }
        MessageUtil.sendConfigLineList(target, "target-notify.warn", Map.of(
                "reason", reason,
                "admin", admin.getName()
        ));
        var cfg = SimpleAdminManager.getInstance().getConfig();
        if (cfg.getBoolean("warn-title-enabled", true)) {
            LocaleManager lm = SimpleAdminManager.getInstance().getLocaleManager();
            String title = MessageUtil.colorize(MessageUtil.applyPlaceholders(
                    lm.text(target, "warn-title"), Map.of("reason", reason)));
            String sub = MessageUtil.colorize(MessageUtil.applyPlaceholders(
                    lm.text(target, "warn-subtitle"), Map.of("reason", reason)));
            target.sendTitle(
                    title,
                    sub,
                    cfg.getInt("warn-title-fade-in", 5),
                    cfg.getInt("warn-title-stay", 50),
                    cfg.getInt("warn-title-fade-out", 10)
            );
        }
        MessageUtil.send(admin, "warn-applied-admin", Map.of(
                "player", target.getName(),
                "reason", reason
        ));
        SoundEffects.playGuiSuccess(admin);
    }

    public static void teleportTo(Player admin, Player target) {
        admin.teleport(target.getLocation());
        admin.closeInventory();
        MessageUtil.send(admin, "tp-to-success", Map.of("player", target.getName()));
        SoundEffects.playGuiSuccess(admin);
    }

    public static void teleportHere(Player admin, Player target) {
        target.teleport(admin.getLocation());
        admin.closeInventory();
        MessageUtil.send(admin, "tp-here-success", Map.of("player", target.getName()));
        SoundEffects.playGuiSuccess(admin);
    }

    public static @org.jetbrains.annotations.Nullable Player resolveOnlineTarget(UUID targetId) {
        return Bukkit.getPlayer(targetId);
    }
}
