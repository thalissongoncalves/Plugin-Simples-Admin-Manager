package com.simpleadminmanager.commands;

import com.simpleadminmanager.gui.GuiMenus;
import com.simpleadminmanager.utils.MessageUtil;
import com.simpleadminmanager.utils.SimpleAdminPerms;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/** Comando que abre o menu de jogadores online. */
public final class SimpleAdminCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, "only-players");
            return true;
        }
        if (!SimpleAdminPerms.canUseMenu(player)) {
            MessageUtil.send(player, "no-permission");
            return true;
        }
        GuiMenus.openPlayerList(player, 0);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        return Collections.emptyList();
    }
}
