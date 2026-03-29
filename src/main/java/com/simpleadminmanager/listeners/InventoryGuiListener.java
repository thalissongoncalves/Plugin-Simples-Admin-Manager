package com.simpleadminmanager.listeners;

import com.simpleadminmanager.SimpleAdminManager;
import com.simpleadminmanager.gui.DurationIds;
import com.simpleadminmanager.gui.GuiMenus;
import com.simpleadminmanager.gui.SamInventoryHolder;
import com.simpleadminmanager.utils.AdministrationActions;
import com.simpleadminmanager.utils.GuiKeys;
import com.simpleadminmanager.utils.MessageUtil;
import com.simpleadminmanager.utils.PendingChatInput;
import com.simpleadminmanager.utils.SimpleAdminPerms;
import com.simpleadminmanager.utils.SoundEffects;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class InventoryGuiListener implements Listener {

    private final SimpleAdminManager plugin;

    public InventoryGuiListener(SimpleAdminManager plugin) {
        this.plugin = plugin;
    }

    private void denyAction(Player viewer) {
        MessageUtil.send(viewer, "no-permission-action");
        SoundEffects.playGuiError(viewer);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof SamInventoryHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player viewer)) {
            return;
        }
        if (event.getClickedInventory() == null || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == GuiMenus.SLOT_CLOSE) {
            viewer.closeInventory();
            return;
        }

        long cooldownMs = plugin.getConfig().getLong("gui-click-cooldown-ms", 500L);
        if (!GuiMenus.isFastNavigationOrCloseSlot(slot)
                && !plugin.getGuiClickGuard().tryConsumeClick(viewer.getUniqueId(), cooldownMs)) {
            return;
        }

        UUID targetUuid = holder.getTargetUuid();
        int listPage = holder.getPage();

        switch (holder.getGuiType()) {
            case PLAYER_LIST -> handlePlayerList(viewer, holder, slot);
            case PLAYER_ACTIONS -> handlePlayerActions(viewer, targetUuid, listPage, slot);
            case KICK_REASONS -> handleKickReasons(viewer, targetUuid, listPage, slot, event.getCurrentItem());
            case BAN_DURATION -> handleBanDuration(viewer, targetUuid, listPage, slot, event.getCurrentItem());
            case BAN_REASONS -> handleBanReasons(viewer, targetUuid, listPage, holder.getDurationMillis(), slot, event.getCurrentItem());
            case MUTE_DURATION -> handleMuteDuration(viewer, targetUuid, listPage, slot, event.getCurrentItem());
            case MUTE_REASONS -> handleMuteReasons(viewer, targetUuid, listPage, holder.getDurationMillis(), slot, event.getCurrentItem());
            case WARN_REASONS -> handleWarnReasons(viewer, targetUuid, listPage, slot, event.getCurrentItem());
            case VIEW_INVENTORY, VIEW_ENDER -> handleViewOnly(viewer, targetUuid, listPage, slot);
            case LANGUAGE_SELECT -> handleLanguageSelect(viewer, holder, slot, event.getCurrentItem());
            default -> { }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof SamInventoryHolder) {
            event.setCancelled(true);
        }
    }

    private void handlePlayerList(Player viewer, SamInventoryHolder holder, int slot) {
        int page = holder.getPage();
        if (slot == GuiMenus.SLOT_PREV_PAGE && page > 0) {
            GuiMenus.openPlayerList(viewer, page - 1);
            return;
        }
        if (slot == GuiMenus.SLOT_NEXT_PAGE) {
            List<Player> online = sortedOnline();
            int totalPages = Math.max(1, (int) Math.ceil(online.size() / (double) GuiMenus.PLAYERS_PER_PAGE));
            if (page < totalPages - 1) {
                GuiMenus.openPlayerList(viewer, page + 1);
            }
            return;
        }
        if (slot == GuiMenus.SLOT_PAGE_INFO) {
            return;
        }
        if (slot == GuiMenus.SLOT_LANGUAGE) {
            GuiMenus.openLanguageSelect(viewer, page);
            return;
        }
        if (slot >= GuiMenus.PLAYER_SLOT_START && slot <= GuiMenus.PLAYER_SLOT_END) {
            int idx = slot - GuiMenus.PLAYER_SLOT_START + page * GuiMenus.PLAYERS_PER_PAGE;
            List<Player> online = sortedOnline();
            if (idx >= 0 && idx < online.size()) {
                GuiMenus.openPlayerActions(viewer, online.get(idx).getUniqueId(), page);
            }
        }
    }

    private List<Player> sortedOnline() {
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        online.sort(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER));
        return online;
    }

    private void handlePlayerActions(Player viewer, UUID targetUuid, int listPage, int slot) {
        if (targetUuid == null) {
            return;
        }
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null) {
            MessageUtil.send(viewer, "player-offline");
            viewer.closeInventory();
            return;
        }
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openPlayerList(viewer, listPage);
            return;
        }
        switch (slot) {
            case 20 -> {
                if (!SimpleAdminPerms.canKick(viewer)) {
                    denyAction(viewer);
                    return;
                }
                GuiMenus.openKickReasons(viewer, targetUuid, listPage);
            }
            case 21 -> {
                if (!SimpleAdminPerms.canBan(viewer)) {
                    denyAction(viewer);
                    return;
                }
                GuiMenus.openBanDuration(viewer, targetUuid, listPage);
            }
            case 22 -> {
                if (!SimpleAdminPerms.canMute(viewer)) {
                    denyAction(viewer);
                    return;
                }
                GuiMenus.openMuteDuration(viewer, targetUuid, listPage);
            }
            case 23 -> {
                if (!SimpleAdminPerms.canTeleport(viewer)) {
                    denyAction(viewer);
                    return;
                }
                AdministrationActions.teleportTo(viewer, target);
            }
            case 24 -> {
                if (!SimpleAdminPerms.canTeleport(viewer)) {
                    denyAction(viewer);
                    return;
                }
                AdministrationActions.teleportHere(viewer, target);
            }
            case 29 -> {
                if (!SimpleAdminPerms.canViewInventory(viewer)) {
                    denyAction(viewer);
                    return;
                }
                GuiMenus.openViewInventory(viewer, target, listPage);
            }
            case 30 -> {
                if (!SimpleAdminPerms.canViewInventory(viewer)) {
                    denyAction(viewer);
                    return;
                }
                GuiMenus.openViewEnder(viewer, target, listPage);
            }
            case 31 -> {
                if (!SimpleAdminPerms.canWarn(viewer)) {
                    denyAction(viewer);
                    return;
                }
                GuiMenus.openWarnReasons(viewer, targetUuid, listPage);
            }
            case GuiMenus.SLOT_UNMUTE -> {
                if (!SimpleAdminPerms.canMute(viewer)) {
                    denyAction(viewer);
                    return;
                }
                if (!plugin.getMuteManager().isMuted(targetUuid)) {
                    GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
                    return;
                }
                AdministrationActions.unmute(viewer, target);
                GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
            }
            case GuiMenus.SLOT_UNBAN -> {
                if (!SimpleAdminPerms.canBan(viewer)) {
                    denyAction(viewer);
                    return;
                }
                OfflinePlayer off = Bukkit.getOfflinePlayer(targetUuid);
                if (!off.isBanned()) {
                    GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
                    return;
                }
                AdministrationActions.unban(viewer, off);
                GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
            }
            default -> { }
        }
    }

    private void handleKickReasons(Player viewer, UUID targetUuid, int listPage, int slot, ItemStack item) {
        if (!SimpleAdminPerms.canKick(viewer)) {
            denyAction(viewer);
            return;
        }
        if (targetUuid == null) {
            return;
        }
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
            return;
        }
        if (slot == GuiMenus.SLOT_CUSTOM_REASON) {
            registerPending(viewer, new PendingChatInput(PendingChatInput.Kind.KICK_REASON, targetUuid, -1));
            MessageUtil.sendPlain(viewer, "chat-input-prompt-kick", java.util.Map.of());
            viewer.closeInventory();
            return;
        }
        Integer idx = readReasonIndex(item);
        if (idx != null) {
            List<String> reasons = plugin.getLocaleManager().stringList(viewer, "kick-reasons");
            if (idx >= 0 && idx < reasons.size()) {
                Player target = Bukkit.getPlayer(targetUuid);
                if (target != null) {
                    AdministrationActions.kick(viewer, target, reasons.get(idx));
                } else {
                    MessageUtil.send(viewer, "player-offline");
                }
                viewer.closeInventory();
            }
        }
    }

    private void handleBanDuration(Player viewer, UUID targetUuid, int listPage, int slot, ItemStack item) {
        if (!SimpleAdminPerms.canBan(viewer)) {
            denyAction(viewer);
            return;
        }
        if (targetUuid == null) {
            return;
        }
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
            return;
        }
        String durId = readDurationId(item);
        Long ms = DurationIds.millisForBanMute(durId);
        if (ms != null) {
            GuiMenus.openBanReasons(viewer, targetUuid, ms, listPage);
        }
    }

    private void handleBanReasons(Player viewer, UUID targetUuid, int listPage, long durationMs, int slot, ItemStack item) {
        if (!SimpleAdminPerms.canBan(viewer)) {
            denyAction(viewer);
            return;
        }
        if (targetUuid == null) {
            return;
        }
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openBanDuration(viewer, targetUuid, listPage);
            return;
        }
        if (slot == GuiMenus.SLOT_CUSTOM_REASON) {
            registerPending(viewer, new PendingChatInput(PendingChatInput.Kind.BAN_REASON, targetUuid, durationMs));
            MessageUtil.sendPlain(viewer, "chat-input-prompt-ban", java.util.Map.of());
            viewer.closeInventory();
            return;
        }
        Integer idx = readReasonIndex(item);
        if (idx != null) {
            List<String> reasons = plugin.getLocaleManager().stringList(viewer, "ban-reasons");
            if (idx >= 0 && idx < reasons.size()) {
                Player target = Bukkit.getPlayer(targetUuid);
                if (target != null) {
                    AdministrationActions.ban(viewer, target, reasons.get(idx), durationMs);
                } else {
                    MessageUtil.send(viewer, "player-offline");
                }
                viewer.closeInventory();
            }
        }
    }

    private void handleMuteDuration(Player viewer, UUID targetUuid, int listPage, int slot, ItemStack item) {
        if (!SimpleAdminPerms.canMute(viewer)) {
            denyAction(viewer);
            return;
        }
        if (targetUuid == null) {
            return;
        }
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
            return;
        }
        String durId = readDurationId(item);
        Long ms = DurationIds.millisForBanMute(durId);
        if (ms != null) {
            GuiMenus.openMuteReasons(viewer, targetUuid, ms, listPage);
        }
    }

    private void handleMuteReasons(Player viewer, UUID targetUuid, int listPage, long durationMs, int slot, ItemStack item) {
        if (!SimpleAdminPerms.canMute(viewer)) {
            denyAction(viewer);
            return;
        }
        if (targetUuid == null) {
            return;
        }
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openMuteDuration(viewer, targetUuid, listPage);
            return;
        }
        if (slot == GuiMenus.SLOT_CUSTOM_REASON) {
            registerPending(viewer, new PendingChatInput(PendingChatInput.Kind.MUTE_REASON, targetUuid, durationMs));
            MessageUtil.sendPlain(viewer, "chat-input-prompt-mute", java.util.Map.of());
            viewer.closeInventory();
            return;
        }
        Integer idx = readReasonIndex(item);
        if (idx != null) {
            List<String> reasons = plugin.getLocaleManager().stringList(viewer, "mute-reasons");
            if (idx >= 0 && idx < reasons.size()) {
                Player target = Bukkit.getPlayer(targetUuid);
                if (target != null) {
                    AdministrationActions.mute(viewer, target, reasons.get(idx), durationMs);
                } else {
                    MessageUtil.send(viewer, "player-offline");
                }
                viewer.closeInventory();
            }
        }
    }

    private void handleWarnReasons(Player viewer, UUID targetUuid, int listPage, int slot, ItemStack item) {
        if (!SimpleAdminPerms.canWarn(viewer)) {
            denyAction(viewer);
            return;
        }
        if (targetUuid == null) {
            return;
        }
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
            return;
        }
        if (slot == GuiMenus.SLOT_CUSTOM_REASON) {
            registerPending(viewer, new PendingChatInput(PendingChatInput.Kind.WARN_REASON, targetUuid, -1));
            MessageUtil.sendPlain(viewer, "chat-input-prompt-warn", java.util.Map.of());
            viewer.closeInventory();
            return;
        }
        Integer idx = readReasonIndex(item);
        if (idx != null) {
            List<String> reasons = plugin.getLocaleManager().stringList(viewer, "warn-reasons");
            if (idx >= 0 && idx < reasons.size()) {
                Player target = Bukkit.getPlayer(targetUuid);
                if (target != null) {
                    AdministrationActions.warn(viewer, target, reasons.get(idx));
                } else {
                    MessageUtil.send(viewer, "player-offline");
                }
                viewer.closeInventory();
            }
        }
    }

    private void handleLanguageSelect(Player viewer, SamInventoryHolder holder, int slot, ItemStack item) {
        int returnPage = holder.getPage();
        if (slot == GuiMenus.SLOT_NAV_BACK) {
            GuiMenus.openPlayerList(viewer, returnPage);
            return;
        }
        if (slot == GuiMenus.SLOT_CLOSE) {
            viewer.closeInventory();
            return;
        }
        String choice = readLocaleChoice(item);
        if (choice != null) {
            plugin.getLocaleManager().setPlayerLocale(viewer.getUniqueId(), choice);
            SoundEffects.playGuiSuccess(viewer);
            GuiMenus.openPlayerList(viewer, returnPage);
        }
    }

    private void handleViewOnly(Player viewer, UUID targetUuid, int listPage, int slot) {
        if (slot != GuiMenus.SLOT_NAV_BACK) {
            return;
        }
        if (targetUuid == null) {
            return;
        }
        Player target = Bukkit.getPlayer(targetUuid);
        if (target != null) {
            GuiMenus.openPlayerActions(viewer, targetUuid, listPage);
        } else {
            MessageUtil.send(viewer, "player-offline");
            viewer.closeInventory();
        }
    }

    private void registerPending(Player viewer, PendingChatInput input) {
        plugin.getPendingInputs().set(viewer.getUniqueId(), input);
    }

    private static Integer readReasonIndex(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(GuiKeys.reasonIndexKey(), PersistentDataType.INTEGER);
    }

    private static String readDurationId(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(GuiKeys.durationIdKey(), PersistentDataType.STRING);
    }

    private static String readLocaleChoice(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(GuiKeys.localeChoiceKey(), PersistentDataType.STRING);
    }
}
