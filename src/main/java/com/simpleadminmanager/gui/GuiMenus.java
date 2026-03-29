package com.simpleadminmanager.gui;

import com.simpleadminmanager.SimpleAdminManager;
import com.simpleadminmanager.utils.GuiKeys;
import com.simpleadminmanager.utils.ItemStacks;
import com.simpleadminmanager.utils.LocaleManager;
import com.simpleadminmanager.utils.MessageUtil;
import com.simpleadminmanager.utils.MuteManager;
import com.simpleadminmanager.utils.PlayerStatusFormatter;
import com.simpleadminmanager.utils.SimpleAdminPerms;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class GuiMenus {

    public static final int PLAYER_SLOT_START = 9;
    public static final int PLAYER_SLOT_END = 35;
    public static final int PLAYERS_PER_PAGE = 27;

    public static final int SLOT_PREV_PAGE = 45;
    public static final int SLOT_NAV_BACK = 48;
    public static final int SLOT_PAGE_INFO = 49;
    public static final int SLOT_CLOSE = 50;
    public static final int SLOT_LANGUAGE = 4;
    public static final int SLOT_CUSTOM_REASON = 52;
    public static final int SLOT_NEXT_PAGE = 53;
    public static final int SLOT_UNMUTE = 32;
    public static final int SLOT_UNBAN = 33;

    private static final Material[] DURATION_MATERIALS = {
            Material.LIME_DYE,
            Material.GREEN_DYE,
            Material.CYAN_DYE,
            Material.LIGHT_BLUE_DYE,
            Material.BLUE_DYE,
            Material.PURPLE_DYE,
            Material.NETHER_STAR
    };

    private GuiMenus() {
    }

    public static boolean isFastNavigationOrCloseSlot(int slot) {
        return slot == SLOT_NAV_BACK
                || slot == SLOT_CLOSE
                || slot == SLOT_PREV_PAGE
                || slot == SLOT_NEXT_PAGE
                || slot == SLOT_PAGE_INFO;
    }

    private static LocaleManager locales() {
        return SimpleAdminManager.getInstance().getLocaleManager();
    }

    private static String loc(Player viewer, String path) {
        return locales().text(viewer, path);
    }

    private static List<String> locList(Player viewer, String path) {
        return locales().stringList(viewer, path);
    }

    private static Component guiTitle(Player viewer, String path, Map<String, String> placeholders) {
        String raw = loc(viewer, "gui-titles." + path);
        return MessageUtil.componentFromConfig(MessageUtil.applyPlaceholders(raw, placeholders));
    }

    private static void fillBorder(Player viewer, Inventory inv) {
        ItemStack f = ItemStacks.filler(viewer);
        int size = inv.getSize();
        for (int i = 0; i < size; i++) {
            int row = i / 9;
            int col = i % 9;
            boolean edge = row == 0 || row == (size / 9 - 1) || col == 0 || col == 8;
            if (edge && inv.getItem(i) == null) {
                inv.setItem(i, f.clone());
            }
        }
    }

    private static ItemStack closeButton(Player viewer) {
        return ItemStacks.named(Material.BARRIER, loc(viewer, "items.close"),
                List.of(loc(viewer, "items.close-lore")));
    }

    private static ItemStack navBackButton(Player viewer) {
        return ItemStacks.named(Material.ARROW, loc(viewer, "items.back"), List.of());
    }

    private static void placeNavBackAndClose(Inventory inv, Player viewer) {
        inv.setItem(SLOT_NAV_BACK, navBackButton(viewer));
        inv.setItem(SLOT_CLOSE, closeButton(viewer));
    }

    private static ItemStack languagePickerItem(Player viewer) {
        return ItemStacks.named(Material.BOOK, loc(viewer, "items.language-button-name"),
                locList(viewer, "items.language-button-lore"));
    }

    public static void openPlayerList(Player viewer, int page) {
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        online.sort(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER));
        int total = online.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) PLAYERS_PER_PAGE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        Map<String, String> titlePh = Map.of(
                "online", String.valueOf(total),
                "max", String.valueOf(Bukkit.getMaxPlayers())
        );
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.PLAYER_LIST, null, page, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "player-list", titlePh));
        holder.setInventory(inv);

        int start = page * PLAYERS_PER_PAGE;
        for (int i = 0; i < PLAYERS_PER_PAGE; i++) {
            int listIndex = start + i;
            int slot = PLAYER_SLOT_START + i;
            if (listIndex < total) {
                Player p = online.get(listIndex);
                List<String> headLore = new ArrayList<>();
                headLore.add(loc(viewer, "items.player-head-click-hint"));
                headLore.addAll(PlayerStatusFormatter.statusLoreForList(p, viewer));
                inv.setItem(slot, ItemStacks.playerHead(viewer, p, headLore));
            } else {
                inv.setItem(slot, null);
            }
        }

        inv.setItem(SLOT_LANGUAGE, languagePickerItem(viewer));

        String prevName = loc(viewer, "items.prev-page");
        String nextName = loc(viewer, "items.next-page");
        if (page > 0) {
            inv.setItem(SLOT_PREV_PAGE, ItemStacks.named(Material.ARROW, prevName, List.of()));
        }
        if (page < totalPages - 1) {
            inv.setItem(SLOT_NEXT_PAGE, ItemStacks.named(Material.ARROW, nextName, List.of()));
        }
        String pageInfo = MessageUtil.applyPlaceholders(
                loc(viewer, "messages.page-info"),
                Map.of("current", String.valueOf(page + 1), "total", String.valueOf(totalPages))
        );
        String onlineLine = MessageUtil.applyPlaceholders(
                loc(viewer, "items.player-list-online-lore"),
                Map.of("online", String.valueOf(total), "max", String.valueOf(Bukkit.getMaxPlayers()))
        );
        String infoName = loc(viewer, "items.player-list-info-name");
        inv.setItem(SLOT_PAGE_INFO, ItemStacks.named(Material.BOOK, infoName, List.of(onlineLine, pageInfo)));
        inv.setItem(SLOT_CLOSE, closeButton(viewer));

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openLanguageSelect(Player viewer, int returnPage) {
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.LANGUAGE_SELECT, null, returnPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "language-select", Map.of()));
        holder.setInventory(inv);

        int[] slots = {11, 13, 15};
        List<String> keys = locales().getAvailableLocaleKeys();
        for (int i = 0; i < keys.size() && i < slots.length; i++) {
            String k = keys.get(i);
            String base = "languages." + k + ".";
            String name = locales().textForLocale(k, base + "name");
            List<String> lore = locales().stringListForLocale(k, base + "lore");
            ItemStack stack = new ItemStack(Material.WRITABLE_BOOK);
            ItemMeta meta = stack.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(MessageUtil.colorize(name));
                if (lore != null && !lore.isEmpty()) {
                    List<String> colored = new ArrayList<>();
                    for (String line : lore) {
                        colored.add(MessageUtil.colorize(line));
                    }
                    meta.setLore(colored);
                }
                meta.getPersistentDataContainer().set(GuiKeys.localeChoiceKey(), PersistentDataType.STRING, k);
                stack.setItemMeta(meta);
            }
            inv.setItem(slots[i], stack);
        }

        placeNavBackAndClose(inv, viewer);
        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openPlayerActions(Player viewer, UUID targetUuid, int playerListPage) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            return;
        }
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.PLAYER_ACTIONS, targetUuid, playerListPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "player-actions", Map.of("player", target.getName())));
        holder.setInventory(inv);

        String vLoc = locales().getLocaleKey(viewer);
        inv.setItem(20, actionOrLocked(viewer, SimpleAdminPerms::canKick, "kick", Material.BARRIER));
        inv.setItem(21, actionOrLocked(viewer, SimpleAdminPerms::canBan, "ban", Material.ANVIL));
        inv.setItem(22, actionOrLocked(viewer, SimpleAdminPerms::canMute, "mute", Material.PAPER));
        inv.setItem(23, actionOrLocked(viewer, SimpleAdminPerms::canTeleport, "tp-to", Material.ENDER_PEARL,
                Map.of("player", target.getName())));
        inv.setItem(24, actionOrLocked(viewer, SimpleAdminPerms::canTeleport, "tp-here", Material.ENDER_PEARL, Map.of()));
        inv.setItem(29, actionOrLocked(viewer, SimpleAdminPerms::canViewInventory, "view-inv", Material.CHEST, Map.of()));
        inv.setItem(30, actionOrLocked(viewer, SimpleAdminPerms::canViewInventory, "view-ender", Material.ENDER_CHEST, Map.of()));
        inv.setItem(31, actionOrLocked(viewer, SimpleAdminPerms::canWarn, "warn", Material.YELLOW_WOOL, Map.of()));

        MuteManager mm = SimpleAdminManager.getInstance().getMuteManager();
        OfflinePlayer off = Bukkit.getOfflinePlayer(targetUuid);
        if (mm.isMuted(targetUuid)) {
            if (SimpleAdminPerms.canMute(viewer)) {
                String remaining = mm.formatRemainingDuration(targetUuid, vLoc);
                List<String> uLore = List.of(
                        MessageUtil.applyPlaceholders(
                                loc(viewer, "items.unmute-lore"),
                                Map.of("remaining", remaining.isEmpty() ? "—" : remaining)
                        )
                );
                inv.setItem(SLOT_UNMUTE, ItemStacks.named(
                        Material.GREEN_WOOL,
                        loc(viewer, "items.unmute"),
                        uLore
                ));
            } else {
                inv.setItem(SLOT_UNMUTE, ItemStacks.lockedActionPreview(viewer, "unmute"));
            }
        }
        if (off.isBanned()) {
            if (SimpleAdminPerms.canBan(viewer)) {
                inv.setItem(SLOT_UNBAN, ItemStacks.named(
                        Material.BARRIER,
                        loc(viewer, "items.unban"),
                        List.of(loc(viewer, "items.unban-lore"))
                ));
            } else {
                inv.setItem(SLOT_UNBAN, ItemStacks.lockedActionPreview(viewer, "unban"));
            }
        }

        inv.setItem(SLOT_NAV_BACK, ItemStacks.named(Material.ARROW, loc(viewer, "items.back"),
                List.of(loc(viewer, "items.actions-back-lore"))));
        inv.setItem(SLOT_CLOSE, closeButton(viewer));

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    @FunctionalInterface
    private interface PermCheck {
        boolean test(Player p);
    }

    private static ItemStack actionOrLocked(Player viewer, PermCheck perm, String actionId, Material mat) {
        return actionOrLocked(viewer, perm, actionId, mat, Map.of());
    }

    private static ItemStack actionOrLocked(Player viewer, PermCheck perm, String actionId, Material mat,
                                            Map<String, String> ph) {
        if (perm.test(viewer)) {
            String name = loc(viewer, "actions." + actionId + ".name");
            List<String> rawLore = locList(viewer, "actions." + actionId + ".lore");
            List<String> lore = new ArrayList<>();
            for (String line : rawLore) {
                lore.add(MessageUtil.applyPlaceholders(line, ph));
            }
            return ItemStacks.named(mat, name, lore);
        }
        return ItemStacks.lockedActionPreview(viewer, actionId);
    }

    public static void openKickReasons(Player viewer, UUID targetUuid, int playerListPage) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            return;
        }
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.KICK_REASONS, targetUuid, playerListPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "kick-reasons", Map.of("player", target.getName())));
        holder.setInventory(inv);

        List<String> reasons = locales().stringList(viewer, "kick-reasons");
        placeReasonGrid(inv, reasons, GuiKeys.reasonIndexKey(), viewer);
        placeReasonFooter(inv, viewer);

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openBanDuration(Player viewer, UUID targetUuid, int playerListPage) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            return;
        }
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.BAN_DURATION, targetUuid, playerListPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "ban-duration", Map.of("player", target.getName())));
        holder.setInventory(inv);

        placeDurationRow(inv, 19, viewer);
        placeNavBackAndClose(inv, viewer);

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openBanReasons(Player viewer, UUID targetUuid, long durationMillis, int playerListPage) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            return;
        }
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.BAN_REASONS, targetUuid, playerListPage, durationMillis);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "ban-reasons", Map.of("player", target.getName())));
        holder.setInventory(inv);

        List<String> reasons = locales().stringList(viewer, "ban-reasons");
        placeReasonGrid(inv, reasons, GuiKeys.reasonIndexKey(), viewer);
        placeReasonFooter(inv, viewer);

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openMuteDuration(Player viewer, UUID targetUuid, int playerListPage) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            return;
        }
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.MUTE_DURATION, targetUuid, playerListPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "mute-duration", Map.of("player", target.getName())));
        holder.setInventory(inv);

        placeDurationRow(inv, 19, viewer);
        placeNavBackAndClose(inv, viewer);

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openMuteReasons(Player viewer, UUID targetUuid, long durationMillis, int playerListPage) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            return;
        }
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.MUTE_REASONS, targetUuid, playerListPage, durationMillis);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "mute-reasons", Map.of("player", target.getName())));
        holder.setInventory(inv);

        List<String> reasons = locales().stringList(viewer, "mute-reasons");
        placeReasonGrid(inv, reasons, GuiKeys.reasonIndexKey(), viewer);
        placeReasonFooter(inv, viewer);

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openWarnReasons(Player viewer, UUID targetUuid, int playerListPage) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            return;
        }
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.WARN_REASONS, targetUuid, playerListPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "warn-reasons", Map.of("player", target.getName())));
        holder.setInventory(inv);

        List<String> reasons = locales().stringList(viewer, "warn-reasons");
        placeReasonGrid(inv, reasons, GuiKeys.reasonIndexKey(), viewer);
        placeReasonFooter(inv, viewer);

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openViewInventory(Player viewer, Player target, int playerListPage) {
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.VIEW_INVENTORY, target.getUniqueId(), playerListPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "view-inventory", Map.of("player", target.getName())));
        holder.setInventory(inv);

        ItemStack[] storage = target.getInventory().getStorageContents();
        for (int i = 0; i < storage.length && i < 36; i++) {
            inv.setItem(9 + i, storage[i] == null ? null : storage[i].clone());
        }
        ItemStack[] armor = target.getInventory().getArmorContents();
        inv.setItem(5, armor.length > 0 && armor[0] != null ? armor[0].clone() : null);
        inv.setItem(6, armor.length > 1 && armor[1] != null ? armor[1].clone() : null);
        inv.setItem(7, armor.length > 2 && armor[2] != null ? armor[2].clone() : null);
        inv.setItem(8, armor.length > 3 && armor[3] != null ? armor[3].clone() : null);
        ItemStack off = target.getInventory().getItemInOffHand();
        inv.setItem(4, off != null ? off.clone() : null);

        placeNavBackAndClose(inv, viewer);
        inv.setItem(SLOT_NAV_BACK, ItemStacks.named(Material.ARROW, loc(viewer, "items.back"),
                List.of(loc(viewer, "items.view-inv-back-lore-1"), loc(viewer, "items.view-inv-back-lore-2"))));

        decorateViewInventoryFrame(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    public static void openViewEnder(Player viewer, Player target, int playerListPage) {
        SamInventoryHolder holder = new SamInventoryHolder(GuiType.VIEW_ENDER, target.getUniqueId(), playerListPage, -1);
        Inventory inv = Bukkit.createInventory(holder, 54, guiTitle(viewer, "view-ender", Map.of("player", target.getName())));
        holder.setInventory(inv);

        ItemStack[] contents = target.getEnderChest().getContents();
        for (int i = 0; i < contents.length && i < 27; i++) {
            inv.setItem(9 + i, contents[i] == null ? null : contents[i].clone());
        }
        placeNavBackAndClose(inv, viewer);
        inv.setItem(SLOT_NAV_BACK, ItemStacks.named(Material.ARROW, loc(viewer, "items.back"),
                List.of(loc(viewer, "items.view-ender-back-lore"))));

        fillBorder(viewer, inv);
        viewer.openInventory(inv);
        MessageUtil.playMenuOpenEffects(viewer);
    }

    private static void placeReasonGrid(Inventory inv, List<String> reasons, NamespacedKey key, Player viewer) {
        if (reasons == null) {
            return;
        }
        String prefix = loc(viewer, "items.reason-item-prefix");
        for (int i = 0; i < reasons.size(); i++) {
            int row = i / 7;
            int col = i % 7;
            int slot = 10 + row * 9 + col;
            if (slot >= 44) {
                break;
            }
            ItemStack paper = new ItemStack(Material.PAPER);
            ItemMeta meta = paper.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(MessageUtil.colorize(prefix + reasons.get(i)));
                meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, i);
                paper.setItemMeta(meta);
            }
            inv.setItem(slot, paper);
        }
    }

    private static void placeReasonFooter(Inventory inv, Player viewer) {
        inv.setItem(SLOT_CUSTOM_REASON, ItemStacks.named(Material.WRITABLE_BOOK,
                loc(viewer, "items.custom-reason"),
                List.of(loc(viewer, "items.custom-reason-lore"))));
        placeNavBackAndClose(inv, viewer);
    }

    private static void decorateViewInventoryFrame(Player viewer, Inventory inv) {
        ItemStack f = ItemStacks.filler(viewer);
        for (int i = 0; i < 4; i++) {
            inv.setItem(i, f.clone());
        }
        for (int s = 45; s < 54; s++) {
            if (s != SLOT_NAV_BACK && s != SLOT_CLOSE && inv.getItem(s) == null) {
                inv.setItem(s, f.clone());
            }
        }
    }

    private static void placeDurationRow(Inventory inv, int startSlot, Player viewer) {
        String[] ids = DurationIds.orderedIds();
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            String label = loc(viewer, "durations." + id);
            Material mat = DURATION_MATERIALS[Math.min(i, DURATION_MATERIALS.length - 1)];
            ItemStack stack = new ItemStack(mat);
            ItemMeta meta = stack.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(MessageUtil.colorize("&e" + label));
                List<String> lore = new ArrayList<>();
                lore.add(MessageUtil.colorize(MessageUtil.applyPlaceholders(
                        loc(viewer, "items.duration-id-lore"), Map.of("id", id))));
                meta.setLore(lore);
                meta.getPersistentDataContainer().set(GuiKeys.durationIdKey(), PersistentDataType.STRING, id);
                stack.setItemMeta(meta);
            }
            inv.setItem(startSlot + i, stack);
        }
    }
}
