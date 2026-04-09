package com.thalissondev.gamerulepanel.command;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.menu.WorldSelectorMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandGRP implements CommandExecutor {

    private final GameRulePanel plugin;
    private final WorldSelectorMenu selector;

    public CommandGRP(GameRulePanel plugin) {
        this.plugin   = plugin;
        this.selector = new WorldSelectorMenu(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessage("only-players"));
            return true;
        }

        Player p = (Player) sender;

        if (!p.hasPermission("gamerulepanel.use")) {
            p.sendMessage(plugin.getMessage("no-permission"));
            return true;
        }

        if (args.length > 0) {
            return processSubCommand(p, args);
        }

        selector.open(p);
        return true;
    }

    private boolean processSubCommand(Player p, String[] args) {
        switch (args[0].toLowerCase()) {
            case "reload":
                if (!p.hasPermission("gamerulepanel.reload")) {
                    p.sendMessage(plugin.getMessage("no-permission"));
                    return true;
                }
                plugin.reloadConfig();
                plugin.getLanguageManager().loadLanguages();
                p.sendMessage(plugin.getMessage("reloaded"));
                return true;

            case "lang":
                return processLangCommand(p, args);

            default:
                selector.open(p);
                return true;
        }
    }

    private boolean processLangCommand(Player p, String[] args) {
        if (args.length < 2) {
            String list = String.join(", ", plugin.getLanguageManager().getAvailableLanguages());
            p.sendMessage(plugin.getMessage("lang-list").replace("%langs%", list));
            return true;
        }

        String lang = args[1];
        if (plugin.getLanguageManager().getAvailableLanguages().contains(lang)) {
            plugin.getLanguageManager().setLanguage(lang);
            p.sendMessage(plugin.getMessage("lang-changed").replace("%lang%", lang));
        } else {
            p.sendMessage(plugin.getMessage("lang-not-found"));
        }
        return true;
    }
}
