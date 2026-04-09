package com.thalissondev.gamerulepanel;

import com.thalissondev.gamerulepanel.command.CommandGRP;
import com.thalissondev.gamerulepanel.manager.*;
import com.thalissondev.gamerulepanel.menu.*;
import org.bukkit.plugin.java.JavaPlugin;

public class GameRulePanel extends JavaPlugin {

    private static GameRulePanel instance;

    // managers
    private LanguageManager langManager;
    private GameRuleManager ruleManager;
    private StorageManager storageManager;
    private HistoryManager historyManager;
    private ExportManager exportManager;
    private PresetManager presetManager;
    private TaskScheduler taskScheduler;
    private DiscordWebhookManager webhookManager;

    // menus
    private MenuManager menuManager;
    private WorldSelectorMenu worldSelector;
    private HistoryMenu historyMenu;
    private ComparisonMenu compareMenu;
    private PresetMenu presetMenu;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        initManagers();
        initMenus();
        registerEventsAndCommands();

        getLogger().info("GameRule Panel enabled successfully!");
    }

    private void initManagers() {
        langManager    = new LanguageManager(this);
        ruleManager    = new GameRuleManager(this);
        storageManager = new StorageManager(this);
        historyManager = new HistoryManager();
        exportManager  = new ExportManager(this);
        presetManager  = new PresetManager(this);
        taskScheduler  = new TaskScheduler(this);
        webhookManager = new DiscordWebhookManager(this);
    }

    private void initMenus() {
        menuManager   = new MenuManager(this);
        worldSelector = new WorldSelectorMenu(this);
        historyMenu   = new HistoryMenu(this);
        compareMenu   = new ComparisonMenu(this);
        presetMenu    = new PresetMenu(this);
    }

    private void registerEventsAndCommands() {
        getCommand("gamerulepanel").setExecutor(new CommandGRP(this));
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatInputListener(this), this);

        // PlaceholderAPI is optional, only register if present
        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new GRPPlaceholderExpansion(this).register();
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("GameRule Panel disabled.");
    }

    // shortcut to avoid calling langManager.getMessage() everywhere
    public String getMessage(String path) {
        return langManager.getMessage(path);
    }

    public String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
    }

    public static GameRulePanel getInstance()         { return instance; }
    public GameRuleManager     getGameRuleManager()   { return ruleManager; }
    public LanguageManager     getLanguageManager()   { return langManager; }
    public MenuManager         getMenuManager()       { return menuManager; }
    public WorldSelectorMenu   getWorldSelectorMenu() { return worldSelector; }
    public HistoryManager      getHistoryManager()    { return historyManager; }
    public HistoryMenu         getHistoryMenu()       { return historyMenu; }
    public StorageManager      getStorageManager()    { return storageManager; }
    public ExportManager       getExportManager()     { return exportManager; }
    public ComparisonMenu      getComparisonMenu()    { return compareMenu; }
    public PresetManager       getPresetManager()     { return presetManager; }
    public PresetMenu          getPresetMenu()        { return presetMenu; }
    public TaskScheduler       getTaskScheduler()     { return taskScheduler; }
    public DiscordWebhookManager getWebhookManager()  { return webhookManager; }
}
