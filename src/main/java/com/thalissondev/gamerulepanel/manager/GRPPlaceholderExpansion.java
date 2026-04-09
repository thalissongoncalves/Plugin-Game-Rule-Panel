package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public class GRPPlaceholderExpansion extends PlaceholderExpansion {

    @SuppressWarnings("unused")
    private final GameRulePanel plugin;

    public GRPPlaceholderExpansion(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    @Override public @NotNull String getIdentifier() { return "gamerulepanel"; }
    @Override public @NotNull String getAuthor()     { return "zpygb"; }
    @Override public @NotNull String getVersion()    { return "1.0.0"; }
    @Override public boolean persist()               { return true; }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        // %gamerulepanel_value_<world>_<rule>%  ou  %gamerulepanel_value_<rule>%
        if (!params.startsWith("value_")) return null;

        String sub = params.substring(6);
        String[] parts = sub.split("_");

        String worldName;
        String ruleName;

        if (parts.length >= 2) {
            worldName = parts[0];
            ruleName = parts[1];
        } else {
            if (player != null && player.isOnline() && player.getPlayer() != null) {
                worldName = player.getPlayer().getWorld().getName();
            } else {
                worldName = Bukkit.getWorlds().get(0).getName();
            }
            ruleName = parts[0];
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) return "WorldNotFound";

        GameRule<?> rule = GameRule.getByName(ruleName);
        if (rule == null) return "RuleNotFound";

        Object val = world.getGameRuleValue(rule);
        return val != null ? String.valueOf(val) : "null";
    }
}
