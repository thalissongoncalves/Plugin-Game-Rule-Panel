package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class ExportManager {

    private final GameRulePanel plugin;

    public ExportManager(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public void exportWorld(World world) {
        File exportDir = new File(plugin.getDataFolder(), "exports");
        if (!exportDir.exists()) exportDir.mkdirs();

        File out = new File(exportDir, world.getName() + ".yml");
        FileConfiguration cfg = new YamlConfiguration();

        for (String rName : world.getGameRules()) {
            GameRule<?> r = GameRule.getByName(rName);
            if (r != null) cfg.set(rName, world.getGameRuleValue(r));
        }

        try {
            cfg.save(out);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void importWorld(World world, String fileName) {
        File src = new File(plugin.getDataFolder(), "exports/" + fileName);
        if (!src.exists()) return;

        FileConfiguration cfg = YamlConfiguration.loadConfiguration(src);
        for (String rName : cfg.getKeys(false)) {
            GameRule<?> r = GameRule.getByName(rName);
            if (r != null) plugin.getGameRuleManager().setValue(world, r, String.valueOf(cfg.get(rName)));
        }
    }
}
