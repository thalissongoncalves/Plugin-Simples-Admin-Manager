package com.simpleadminmanager;

import com.simpleadminmanager.commands.SimpleAdminCommand;
import com.simpleadminmanager.listeners.AdminChatInputListener;
import com.simpleadminmanager.listeners.InventoryGuiListener;
import com.simpleadminmanager.listeners.MuteChatListener;
import com.simpleadminmanager.listeners.PlayerQuitListener;
import com.simpleadminmanager.utils.GuiClickGuard;
import com.simpleadminmanager.utils.LocaleManager;
import com.simpleadminmanager.utils.MuteManager;
import com.simpleadminmanager.utils.MuteStorage;
import com.simpleadminmanager.utils.PendingInputRegistry;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

/** Moderação via inventário (GUI), sem depender de outros plugins. */
public final class SimpleAdminManager extends JavaPlugin {

    private static SimpleAdminManager instance;

    private final MuteManager muteManager = new MuteManager();
    private final PendingInputRegistry pendingInputs = new PendingInputRegistry();
    private final GuiClickGuard guiClickGuard = new GuiClickGuard();
    private MuteStorage muteStorage;
    private BukkitTask mutePurgeTask;
    private LocaleManager localeManager;

    public static @NotNull SimpleAdminManager getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        localeManager = new LocaleManager(this);
        localeManager.load();

        muteStorage = new MuteStorage(this);
        muteManager.setPersistHook(() -> muteStorage.saveFrom(muteManager));
        muteStorage.loadInto(muteManager);

        registerCommand();
        getServer().getPluginManager().registerEvents(new InventoryGuiListener(this), this);
        getServer().getPluginManager().registerEvents(new MuteChatListener(this), this);
        getServer().getPluginManager().registerEvents(new AdminChatInputListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);

        mutePurgeTask = Bukkit.getScheduler().runTaskTimer(this, muteManager::purgeExpired, 20L, 20L);

        getLogger().info("Simple Admin Manager habilitado (v" + getPluginMeta().getVersion() + ").");
    }

    @Override
    public void onDisable() {
        if (mutePurgeTask != null) {
            mutePurgeTask.cancel();
            mutePurgeTask = null;
        }
        if (muteStorage != null) {
            muteStorage.saveFrom(muteManager);
        }
        pendingInputs.clearAll();
        instance = null;
    }

    private void registerCommand() {
        PluginCommand cmd = getCommand("simpleadmin");
        if (cmd == null) {
            getLogger().severe("Comando 'simpleadmin' não encontrado no plugin.yml!");
            return;
        }
        SimpleAdminCommand executor = new SimpleAdminCommand();
        cmd.setExecutor(executor);
        cmd.setTabCompleter(executor);
    }

    public @NotNull MuteManager getMuteManager() {
        return muteManager;
    }

    public @NotNull PendingInputRegistry getPendingInputs() {
        return pendingInputs;
    }

    public @NotNull GuiClickGuard getGuiClickGuard() {
        return guiClickGuard;
    }

    public @NotNull LocaleManager getLocaleManager() {
        return localeManager;
    }

    public MuteStorage getMuteStorage() {
        return muteStorage;
    }
}
