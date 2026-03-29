package com.simpleadminmanager.utils;

import org.bukkit.entity.Player;

import java.util.UUID;

public final class ModerationGuard {

    private ModerationGuard() {
    }

    public static boolean isSelf(Player admin, UUID targetId) {
        return admin.getUniqueId().equals(targetId);
    }
}
