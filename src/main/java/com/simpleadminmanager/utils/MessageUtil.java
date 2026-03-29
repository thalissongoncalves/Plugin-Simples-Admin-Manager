package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Cores & e mensagens a partir de locales/*.yml. */
public final class MessageUtil {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private MessageUtil() {
    }

    private static LocaleManager locales() {
        return SimpleAdminManager.getInstance().getLocaleManager();
    }

    public static String colorize(String input) {
        if (input == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    public static Component componentFromConfig(String input) {
        return LEGACY.deserialize(ChatColor.translateAlternateColorCodes('&', input == null ? "" : input));
    }

    public static String prefixFor(CommandSender sender) {
        if (sender instanceof Player p) {
            return colorize(locales().text(p, "prefix"));
        }
        return colorize(locales().textDefault("prefix"));
    }

    public static void send(CommandSender sender, String path, Map<String, String> placeholders) {
        String raw;
        if (sender instanceof Player p) {
            raw = locales().text(p, "messages." + path);
        } else {
            raw = locales().textDefault("messages." + path);
        }
        if (raw == null) {
            raw = path;
        }
        raw = applyPlaceholders(raw, placeholders);
        sender.sendMessage(componentFromConfig(prefixFor(sender) + raw));
    }

    public static void send(CommandSender sender, String path) {
        send(sender, path, Map.of());
    }

    public static void sendPlain(CommandSender sender, String path, Map<String, String> placeholders) {
        String raw;
        if (sender instanceof Player p) {
            raw = locales().text(p, "messages." + path);
        } else {
            raw = locales().textDefault("messages." + path);
        }
        if (raw == null) {
            raw = path;
        }
        raw = applyPlaceholders(raw, placeholders);
        sender.sendMessage(componentFromConfig(raw));
    }

    public static String applyPlaceholders(String template, Map<String, String> placeholders) {
        if (template == null) {
            return "";
        }
        String out = template;
        for (Map.Entry<String, String> e : placeholders.entrySet()) {
            out = out.replace("{" + e.getKey() + "}", e.getValue() == null ? "" : e.getValue());
        }
        return out;
    }

    public static String joinColoredLinesForUuid(UUID uuid, String listPath, Map<String, String> placeholders) {
        List<String> lines = locales().stringListForUuid(uuid, listPath);
        if (lines == null || lines.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            if (!sb.isEmpty()) {
                sb.append('\n');
            }
            sb.append(colorize(applyPlaceholders(line, placeholders)));
        }
        return sb.toString();
    }

    public static void sendConfigLineList(Player player, String listPath, Map<String, String> placeholders) {
        List<String> lines = locales().stringList(player, listPath);
        if (lines == null) {
            return;
        }
        for (String line : lines) {
            player.sendMessage(componentFromConfig(applyPlaceholders(line, placeholders)));
        }
    }

    public static void playMenuOpenEffects(Player player) {
        var cfg = SimpleAdminManager.getInstance().getConfig();
        String soundName = cfg.getString("menu-open-sound", "");
        if (soundName != null && !soundName.isBlank()) {
            try {
                var sound = org.bukkit.Sound.valueOf(soundName.trim().toUpperCase().replace('-', '_'));
                float vol = (float) cfg.getDouble("menu-open-sound-volume", 0.35);
                float pitch = (float) cfg.getDouble("menu-open-sound-pitch", 1.0);
                player.playSound(player.getLocation(), sound, vol, pitch);
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (cfg.getBoolean("menu-open-title-enabled", true)) {
            String title = colorize(locales().text(player, "menu-open-title"));
            String sub = colorize(locales().text(player, "menu-open-subtitle"));
            int in = cfg.getInt("menu-title-fade-in", 5);
            int stay = cfg.getInt("menu-title-stay", 25);
            int out = cfg.getInt("menu-title-fade-out", 10);
            player.sendTitle(title, sub, in, stay, out);
        }
    }
}
