package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class StorageManager {

    private final GameRulePanel plugin;
    private final File dataFile;
    private FileConfiguration dataCfg;
    private final Map<UUID, Set<String>> favorites = new HashMap<>();

    public StorageManager(GameRulePanel plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data/favorites.yml");
        loadFavorites();
    }

    public void loadFavorites() {
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Não foi possível criar o arquivo de favoritos!");
            }
        }

        dataCfg = YamlConfiguration.loadConfiguration(dataFile);
        favorites.clear();

        for (String raw : dataCfg.getKeys(false)) {
            try {
                UUID uid = UUID.fromString(raw);
                favorites.put(uid, new HashSet<>(dataCfg.getStringList(raw)));
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void toggleFavorite(UUID uid, String ruleName) {
        Set<String> set = favorites.computeIfAbsent(uid, k -> new HashSet<>());
        if (!set.remove(ruleName)) set.add(ruleName);
        persist();
    }

    public boolean isFavorite(UUID uid, String ruleName) {
        Set<String> set = favorites.get(uid);
        return set != null && set.contains(ruleName);
    }

    public Set<String> getFavorites(UUID uid) {
        return favorites.getOrDefault(uid, Collections.emptySet());
    }

    private void persist() {
        for (Map.Entry<UUID, Set<String>> e : favorites.entrySet()) {
            dataCfg.set(e.getKey().toString(), new ArrayList<>(e.getValue()));
        }
        try {
            dataCfg.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Não foi possível salvar os favoritos!");
        }
    }
}
