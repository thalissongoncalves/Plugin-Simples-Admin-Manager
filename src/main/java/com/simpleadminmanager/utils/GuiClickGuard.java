package com.simpleadminmanager.utils;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Cooldown entre cliques “pesados” (gui-click-cooldown-ms). */
public final class GuiClickGuard {

    private final Map<UUID, Long> lastClickMs = new ConcurrentHashMap<>();

    public boolean tryConsumeClick(UUID playerId, long cooldownMs) {
        long now = System.currentTimeMillis();
        long minGap = Math.max(50L, cooldownMs);
        Long prev = lastClickMs.get(playerId);
        if (prev != null && now - prev < minGap) {
            return false;
        }
        lastClickMs.put(playerId, now);
        return true;
    }

    public void clear(UUID playerId) {
        lastClickMs.remove(playerId);
    }
}
