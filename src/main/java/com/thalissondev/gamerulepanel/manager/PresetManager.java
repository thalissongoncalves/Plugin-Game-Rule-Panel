package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PresetManager {

    private final GameRulePanel plugin;
    private final File dir;

    public PresetManager(GameRulePanel plugin) {
        this.plugin = plugin;
        this.dir = new File(plugin.getDataFolder(), "presets");
        if (!dir.exists()) dir.mkdirs();
        if (getPresetNames().isEmpty()) savePreset("Equilibrado", null);
    }

    public void savePreset(String name, World src) {
        File f = new File(dir, name + ".yml");
        FileConfiguration cfg = new YamlConfiguration();

        if (src != null) {
            for (String rName : src.getGameRules()) {
                GameRule<?> r = GameRule.getByName(rName);
                if (r != null) cfg.set(rName, src.getGameRuleValue(r));
            }
        } else {
            cfg.set("keepInventory", false);
            cfg.set("mobGriefing", true);
            cfg.set("doDaylightCycle", true);
        }

        try {
            cfg.save(f);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void applyPreset(String name, World target) {
        File f = new File(dir, name + ".yml");
        if (!f.exists()) return;

        FileConfiguration cfg = YamlConfiguration.loadConfiguration(f);
        for (String rName : cfg.getKeys(false)) {
            GameRule<?> r = GameRule.getByName(rName);
            if (r != null) plugin.getGameRuleManager().setValue(target, r, String.valueOf(cfg.get(rName)));
        }
    }

    public List<String> getPresetNames() {
        List<String> names = new ArrayList<>();
        File[] files = dir.listFiles((d, n) -> n.endsWith(".yml"));
        if (files != null) {
            for (File f : files) names.add(f.getName().replace(".yml", ""));
        }
        return names;
    }

    public void deletePreset(String name) {
        File f = new File(dir, name + ".yml");
        if (f.exists()) f.delete();
    }
}
