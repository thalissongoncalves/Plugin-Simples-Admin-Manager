package com.simpleadminmanager.utils;

import com.simpleadminmanager.SimpleAdminManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;

/** mutes.yml na pasta do plugin. */
public final class MuteStorage {

    private final SimpleAdminManager plugin;
    private final File file;

    public MuteStorage(SimpleAdminManager plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "mutes.yml");
    }

    public void loadInto(MuteManager muteManager) {
        muteManager.clearAllForReload();
        if (!file.exists()) {
            try {
                if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                    plugin.getLogger().warning("Não foi possível criar a pasta do plugin.");
                }
                if (!file.createNewFile()) {
                    plugin.getLogger().warning("Não foi possível criar mutes.yml.");
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Erro ao criar mutes.yml", e);
            }
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection mutes = yaml.getConfigurationSection("mutes");
        if (mutes == null) {
            return;
        }
        for (String key : mutes.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                long expires = mutes.getLong(key + ".expires-at");
                String reason = mutes.getString(key + ".reason", "");
                muteManager.loadEntryFromDisk(id, expires, reason);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("UUID inválido em mutes.yml: " + key);
            }
        }
        muteManager.purgeExpired();
        plugin.getLogger().info("Mutes carregados de mutes.yml.");
    }

    public void saveFrom(MuteManager muteManager) {
        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection root = yaml.createSection("mutes");
        long now = System.currentTimeMillis();
        for (UUID id : muteManager.getActiveMuteIds()) {
            long exp = muteManager.getRawExpiration(id);
            if (exp < Long.MAX_VALUE - 1_000_000L && exp <= now) {
                continue;
            }
            String path = id.toString();
            root.set(path + ".expires-at", exp);
            root.set(path + ".reason", muteManager.getMuteReason(id));
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao salvar mutes.yml", e);
        }
    }
}
