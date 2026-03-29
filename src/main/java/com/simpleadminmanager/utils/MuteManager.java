package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Mutes em RAM; expira em epoch ms. Valor alto = permanente. Persistência: setPersistHook. */
public final class MuteManager {

    private static final long PERMANENT_THRESHOLD = Long.MAX_VALUE - 1_000_000L;

    private final Map<UUID, Long> muteExpiration = new ConcurrentHashMap<>();
    private final Map<UUID, String> muteReasons = new ConcurrentHashMap<>();
    private Runnable persistHook = () -> { };

    public void setPersistHook(Runnable persistHook) {
        this.persistHook = persistHook != null ? persistHook : () -> { };
    }

    private void notifyPersist() {
        persistHook.run();
    }

    public void clearAllForReload() {
        muteExpiration.clear();
        muteReasons.clear();
    }

    public void loadEntryFromDisk(UUID playerId, long expiresAtEpochMillis, String reason) {
        muteExpiration.put(playerId, expiresAtEpochMillis);
        muteReasons.put(playerId, reason == null ? "" : reason);
    }

    public long getRawExpiration(UUID playerId) {
        return muteExpiration.getOrDefault(playerId, 0L);
    }

    public Set<UUID> getActiveMuteIds() {
        long now = System.currentTimeMillis();
        Set<UUID> out = new HashSet<>();
        for (Map.Entry<UUID, Long> e : muteExpiration.entrySet()) {
            long until = e.getValue();
            if (until >= PERMANENT_THRESHOLD) {
                out.add(e.getKey());
            } else if (until > now) {
                out.add(e.getKey());
            }
        }
        return out;
    }

    public void mute(UUID playerId, long expiresAtEpochMillis, String reason) {
        muteExpiration.put(playerId, expiresAtEpochMillis);
        muteReasons.put(playerId, reason == null || reason.isBlank() ? "" : reason);
        notifyPersist();
    }

    public boolean isMuted(UUID playerId) {
        Long until = muteExpiration.get(playerId);
        if (until == null) {
            return false;
        }
        if (until >= PERMANENT_THRESHOLD) {
            return true;
        }
        if (System.currentTimeMillis() >= until) {
            muteExpiration.remove(playerId);
            muteReasons.remove(playerId);
            notifyPersist();
            return false;
        }
        return true;
    }

    public String getMuteReason(UUID playerId) {
        return muteReasons.getOrDefault(playerId, "");
    }

    public String formatRemainingDuration(UUID playerId, String localeKey) {
        Long until = muteExpiration.get(playerId);
        if (until == null) {
            return "";
        }
        if (until >= PERMANENT_THRESHOLD) {
            return SimpleAdminManager.getInstance().getLocaleManager().textForLocale(localeKey, "durations.perm");
        }
        long msLeft = until - System.currentTimeMillis();
        if (msLeft <= 0) {
            return "";
        }
        return DurationFormatUtil.formatMillis(msLeft, localeKey);
    }

    public void unmute(UUID playerId) {
        muteExpiration.remove(playerId);
        muteReasons.remove(playerId);
        notifyPersist();
    }

    public void purgeExpired() {
        long now = System.currentTimeMillis();
        boolean removed = muteExpiration.entrySet().removeIf(e -> {
            boolean expired = e.getValue() < PERMANENT_THRESHOLD && e.getValue() <= now;
            if (expired) {
                muteReasons.remove(e.getKey());
            }
            return expired;
        });
        if (removed) {
            notifyPersist();
        }
    }

    public String formatUntil(long expiresAtEpochMillis, String localeKey) {
        if (expiresAtEpochMillis >= PERMANENT_THRESHOLD) {
            return SimpleAdminManager.getInstance().getLocaleManager().textForLocale(localeKey, "durations.perm");
        }
        return java.time.Instant.ofEpochMilli(expiresAtEpochMillis)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDateTime()
                .toString();
    }
}
