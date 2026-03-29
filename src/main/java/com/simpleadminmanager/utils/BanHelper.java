package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.BanList;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.profile.PlayerProfile;

import java.time.Duration;
import java.util.Map;

/** Ban pelo Paper (perfil); jogador online leva kick com texto do locale. */
public final class BanHelper {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private BanHelper() {
    }

    /** Ban temporário ou permanente (duração 0 = sem expiração). */
    public static void ban(OfflinePlayer target, String reason, long durationMillis, String sourceName) {
        Duration duration = durationMillis <= 0 ? null : Duration.ofMillis(durationMillis);
        Player online = target.getPlayer();
        if (online != null && online.isOnline()) {
            online.ban(reason, duration, sourceName, false);
            kickWithBanScreen(online, reason, durationMillis, sourceName);
        } else {
            target.ban(reason, duration, sourceName);
        }
    }

    private static void kickWithBanScreen(Player online, String reason, long durationMillis, String sourceName) {
        LocaleManager lm = SimpleAdminManager.getInstance().getLocaleManager();
        String tLoc = lm.getLocaleKey(online.getUniqueId());
        String durationLabel = DurationFormatUtil.banMuteLabel(durationMillis, tLoc);
        String kickText = MessageUtil.joinColoredLinesForUuid(online.getUniqueId(), "target-ban-screen", Map.of(
                "duration", durationLabel,
                "reason", reason,
                "admin", sourceName
        ));
        if (kickText.isEmpty()) {
            kickText = MessageUtil.colorize(MessageUtil.applyPlaceholders(
                    lm.textForPlayerUuid(online.getUniqueId(), "target-ban-screen-fallback"),
                    Map.of("reason", reason)));
        }
        online.kick(LEGACY.deserialize(kickText));
    }

    public static void unban(OfflinePlayer target) {
        PlayerProfile profile = target.getPlayerProfile();
        BanList<PlayerProfile> list = Bukkit.getBanList(BanList.Type.PROFILE);
        if (list.isBanned(profile)) {
            list.pardon(profile);
        }
    }

    public static boolean isBanned(OfflinePlayer target) {
        return target.isBanned();
    }
}
