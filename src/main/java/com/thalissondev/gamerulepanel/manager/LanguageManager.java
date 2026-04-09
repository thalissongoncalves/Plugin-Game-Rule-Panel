package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import org.bukkit.GameRule;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LanguageManager {

    private final GameRulePanel plugin;
    private final Map<String, FileConfiguration> languages = new HashMap<>();
    private String activeLang;

    private static final String[] DEFAULT_LANGS = { "pt_BR.yml", "en_US.yml", "es_ES.yml" };

    public LanguageManager(GameRulePanel plugin) {
        this.plugin = plugin;
        loadLanguages();
    }

    public void loadLanguages() {
        languages.clear();

        File langsDir = new File(plugin.getDataFolder(), "languages");
        if (!langsDir.exists()) langsDir.mkdirs();

        // extract default files if they don't exist
        for (String filename : DEFAULT_LANGS) {
            File f = new File(langsDir, filename);
            if (!f.exists()) plugin.saveResource("languages/" + filename, false);
            languages.put(filename.replace(".yml", ""), YamlConfiguration.loadConfiguration(f));
        }

        // load any extra language files the server may have added
        File[] extras = langsDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (extras != null) {
            for (File f : extras) {
                String key = f.getName().replace(".yml", "");
                if (!languages.containsKey(key))
                    languages.put(key, YamlConfiguration.loadConfiguration(f));
            }
        }

        activeLang = plugin.getConfig().getString("language", "pt_BR");
        if (!languages.containsKey(activeLang)) activeLang = "en_US";
    }

    public String getMessage(String path) {
        String raw = resolve("messages." + path);
        if (raw == null) return "§cMissing: " + path;

        FileConfiguration cfg = languages.get(activeLang);
        String prefix = cfg != null ? cfg.getString("messages.prefix", "&8[&bGameRule&8] &f") : "&8[&bGameRule&8] &f";
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', prefix + raw);
    }

    public String getGuiString(String path) {
        String raw = resolve("gui." + path);
        if (raw == null) return "§cMissing: " + path;
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', raw);
    }

    public String getRuleName(GameRule<?> rule) {
        String v = resolve("translations." + rule.getName() + ".name");
        return v != null ? v : rule.getName();
    }

    public String getRuleDescription(GameRule<?> rule) {
        String v = resolve("translations." + rule.getName() + ".description");
        return v != null ? v : "Minecraft Gamerule.";
    }

    // returns null if the rule has no warning registered in the active language
    public String getRuleWarning(GameRule<?> rule) {
        return resolve("translations." + rule.getName() + ".warning");
    }

    public String getCategoryName(GameRuleEntry.Category cat) {
        String v = resolve("categories." + cat.name());
        return v != null ? v : cat.getDisplayName();
    }

    public String getCurrentLanguage()           { return activeLang; }
    public List<String> getAvailableLanguages()  { return new ArrayList<>(languages.keySet()); }

    public void setLanguage(String lang) {
        if (!languages.containsKey(lang)) return;
        activeLang = lang;
        plugin.getConfig().set("language", lang);
        plugin.saveConfig();
    }

    // tries active language, then bundled jar, then en_US as fallback
    private String resolve(String path) {
        FileConfiguration cfg = languages.get(activeLang);
        if (cfg != null && cfg.contains(path))
            return cfg.getString(path);

        InputStream stream = plugin.getResource("languages/" + activeLang + ".yml");
        if (stream != null) {
            FileConfiguration bundled = YamlConfiguration.loadConfiguration(new InputStreamReader(stream));
            if (bundled.contains(path))
                return bundled.getString(path);
        }

        // last resort: try en_US
        if (!activeLang.equals("en_US")) {
            FileConfiguration en = languages.get("en_US");
            if (en != null && en.contains(path))
                return en.getString(path);

            InputStream enStream = plugin.getResource("languages/en_US.yml");
            if (enStream != null) {
                FileConfiguration enBundled = YamlConfiguration.loadConfiguration(new InputStreamReader(enStream));
                if (enBundled.contains(path))
                    return enBundled.getString(path);
            }
        }

        return null;
    }
}
