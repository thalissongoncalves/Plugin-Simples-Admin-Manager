package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/** Traduções em locales/*.yml e idioma por jogador em player-locale.yml. */
public final class LocaleManager {

    public static final String LOCALE_PT_BR = "pt_BR";
    public static final String LOCALE_EN = "en";
    public static final String LOCALE_ES = "es";

    private static final Map<String, String> FILE_BY_LOCALE = Map.of(
            LOCALE_PT_BR, "pt_br.yml",
            LOCALE_EN, "en.yml",
            LOCALE_ES, "es.yml"
    );

    private final SimpleAdminManager plugin;
    private final Map<String, FileConfiguration> bundles = new HashMap<>();
    private FileConfiguration playerLocaleYaml;
    private File playerLocaleFile;

    public LocaleManager(SimpleAdminManager plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File localesDir = new File(plugin.getDataFolder(), "locales");
        if (!localesDir.exists()) {
            localesDir.mkdirs();
        }
        for (Map.Entry<String, String> e : FILE_BY_LOCALE.entrySet()) {
            String key = e.getKey();
            String fileName = e.getValue();
            File out = new File(localesDir, fileName);
            if (!out.exists()) {
                plugin.saveResource("locales/" + fileName, false);
            }
            bundles.put(key, YamlConfiguration.loadConfiguration(out));
        }
        playerLocaleFile = new File(plugin.getDataFolder(), "player-locale.yml");
        playerLocaleYaml = YamlConfiguration.loadConfiguration(playerLocaleFile);
    }

    public void savePlayerLocales() {
        try {
            playerLocaleYaml.save(playerLocaleFile);
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao salvar player-locale.yml", ex);
        }
    }

    public String getDefaultLocaleKey() {
        String raw = plugin.getConfig().getString("default-locale", LOCALE_PT_BR);
        return normalizeLocaleKey(raw);
    }

    public String normalizeLocaleKey(@Nullable String raw) {
        if (raw == null || raw.isBlank()) {
            return LOCALE_PT_BR;
        }
        String s = raw.trim().replace('-', '_');
        if (s.equalsIgnoreCase("pt_br") || s.equalsIgnoreCase("pt_BR")) {
            return LOCALE_PT_BR;
        }
        if (s.equalsIgnoreCase("en")) {
            return LOCALE_EN;
        }
        if (s.equalsIgnoreCase("es")) {
            return LOCALE_ES;
        }
        return bundles.containsKey(s) ? s : LOCALE_PT_BR;
    }

    public String getLocaleKey(UUID playerId) {
        String path = "players." + playerId;
        String stored = playerLocaleYaml.getString(path);
        if (stored != null && !stored.isBlank()) {
            return normalizeLocaleKey(stored);
        }
        return getDefaultLocaleKey();
    }

    public String getLocaleKey(Player player) {
        return getLocaleKey(player.getUniqueId());
    }

    public void setPlayerLocale(UUID playerId, String localeKey) {
        String norm = normalizeLocaleKey(localeKey);
        if (!bundles.containsKey(norm)) {
            norm = getDefaultLocaleKey();
        }
        playerLocaleYaml.set("players." + playerId, norm);
        savePlayerLocales();
    }

    public List<String> getAvailableLocaleKeys() {
        return List.of(LOCALE_PT_BR, LOCALE_EN, LOCALE_ES);
    }

    private FileConfiguration bundle(String localeKey) {
        return bundles.getOrDefault(localeKey, bundles.get(LOCALE_PT_BR));
    }

    public String text(@Nullable Player player, String path) {
        String loc = player != null ? getLocaleKey(player) : getDefaultLocaleKey();
        return textForLocale(loc, path);
    }

    public String textDefault(String path) {
        return textForLocale(getDefaultLocaleKey(), path);
    }

    public String textForPlayerUuid(UUID uuid, String path) {
        return textForLocale(getLocaleKey(uuid), path);
    }

    public String textForLocale(String localeKey, String path) {
        String norm = normalizeLocaleKey(localeKey);
        FileConfiguration fc = bundle(norm);
        String v = fc.getString(path);
        if (v == null && !LOCALE_PT_BR.equals(norm)) {
            v = bundle(LOCALE_PT_BR).getString(path);
        }
        return v != null ? v : path;
    }

    public List<String> stringList(@Nullable Player player, String path) {
        String loc = player != null ? getLocaleKey(player) : getDefaultLocaleKey();
        return stringListForLocale(loc, path);
    }

    public List<String> stringListForLocale(String localeKey, String path) {
        String norm = normalizeLocaleKey(localeKey);
        FileConfiguration fc = bundle(norm);
        List<String> list = fc.getStringList(path);
        if ((list == null || list.isEmpty()) && !LOCALE_PT_BR.equals(norm)) {
            list = bundle(LOCALE_PT_BR).getStringList(path);
        }
        return list != null ? list : Collections.emptyList();
    }

    public List<String> stringListForUuid(UUID uuid, String path) {
        return stringListForLocale(getLocaleKey(uuid), path);
    }

    public boolean isCancelChatInput(@Nullable Player admin, String message) {
        if (message == null) {
            return false;
        }
        String trimmed = message.trim();
        for (String word : stringList(admin, "chat.cancel-triggers")) {
            if (trimmed.equalsIgnoreCase(word.trim())) {
                return true;
            }
        }
        return false;
    }
}
