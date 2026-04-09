package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public class TaskScheduler {

    private final GameRulePanel plugin;
    private final Map<String, Integer> pending = new HashMap<>();

    public TaskScheduler(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public <T> void scheduleTemporaryRule(World world, GameRule<T> rule, String tempVal, String originalVal, int minutes) {
        String key = world.getName() + "_" + rule.getName();

        Integer existing = pending.get(key);
        if (existing != null) Bukkit.getScheduler().cancelTask(existing);

        plugin.getGameRuleManager().setValue(world, rule, tempVal);
        plugin.getHistoryManager().logChange("SISTEMA", world.getName(), rule.getName() + " (Temp)", originalVal, tempVal);

        int tid = new BukkitRunnable() {
            @Override
            public void run() {
                plugin.getGameRuleManager().setValue(world, rule, originalVal);
                plugin.getHistoryManager().logChange("SISTEMA", world.getName(), rule.getName() + " (Expirado)", tempVal, originalVal);
                pending.remove(key);
            }
        }.runTaskLater(plugin, minutes * 1200L).getTaskId();

        pending.put(key, tid);
    }
}
