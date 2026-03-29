package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ItemStacks {

    private ItemStacks() {
    }

    private static LocaleManager locales() {
        return SimpleAdminManager.getInstance().getLocaleManager();
    }

    public static ItemStack filler(Player viewer) {
        String name = locales().text(viewer, "items.filler-name");
        return named(Material.GRAY_STAINED_GLASS_PANE, name, List.of());
    }

    public static ItemStack named(Material mat, String displayName, List<String> loreLines) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(MessageUtil.colorize(displayName));
            if (loreLines != null && !loreLines.isEmpty()) {
                List<String> lore = new ArrayList<>();
                for (String line : loreLines) {
                    lore.add(MessageUtil.colorize(line));
                }
                meta.setLore(lore);
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public static ItemStack playerHead(Player viewer, Player target, List<String> extraLore) {
        ItemStack stack = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) stack.getItemMeta();
        if (meta != null) {
            meta.setPlayerProfile(target.getPlayerProfile());
            meta.setDisplayName(MessageUtil.colorize("&f" + target.getName()));
            List<String> lore = new ArrayList<>();
            String uuidLine = MessageUtil.applyPlaceholders(
                    locales().text(viewer, "items.player-head-uuid"),
                    Map.of("uuid", target.getUniqueId().toString())
            );
            lore.add(MessageUtil.colorize(uuidLine));
            if (extraLore != null) {
                for (String line : extraLore) {
                    lore.add(MessageUtil.colorize(line));
                }
            }
            meta.setLore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public static ItemStack lockedActionPreview(Player viewer, String hintKey) {
        String name = locales().text(viewer, "items.locked-action");
        String loreLine = locales().text(viewer, "items.locked-lore");
        String hint = locales().text(viewer, "locked-hints." + hintKey);
        return named(Material.GRAY_STAINED_GLASS_PANE, name, List.of(loreLine, hint));
    }
}
