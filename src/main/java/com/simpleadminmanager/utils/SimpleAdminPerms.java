package com.simpleadminmanager.utils;

import org.bukkit.entity.Player;

/** Nós simpleadmin.* usados no menu e nas ações. */
public final class SimpleAdminPerms {

    public static final String USE = "simpleadmin.use";
    public static final String KICK = "simpleadmin.kick";
    public static final String BAN = "simpleadmin.ban";
    public static final String MUTE = "simpleadmin.mute";
    public static final String WARN = "simpleadmin.warn";
    public static final String TELEPORT = "simpleadmin.teleport";
    public static final String INVENTORY = "simpleadmin.inventory";

    private SimpleAdminPerms() {
    }

    public static boolean canUseMenu(Player player) {
        return player.hasPermission(USE) || player.hasPermission("simpleadmin.*");
    }

    public static boolean canKick(Player player) {
        return player.hasPermission(KICK) || player.hasPermission("simpleadmin.*");
    }

    public static boolean canBan(Player player) {
        return player.hasPermission(BAN) || player.hasPermission("simpleadmin.*");
    }

    public static boolean canMute(Player player) {
        return player.hasPermission(MUTE) || player.hasPermission("simpleadmin.*");
    }

    public static boolean canWarn(Player player) {
        return player.hasPermission(WARN) || player.hasPermission("simpleadmin.*");
    }

    public static boolean canTeleport(Player player) {
        return player.hasPermission(TELEPORT) || player.hasPermission("simpleadmin.*");
    }

    public static boolean canViewInventory(Player player) {
        return player.hasPermission(INVENTORY) || player.hasPermission("simpleadmin.*");
    }
}
