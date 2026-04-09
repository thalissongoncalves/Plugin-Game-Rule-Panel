package com.thalissondev.gamerulepanel.manager;

import org.bukkit.GameRule;
import org.bukkit.Material;

public class GameRuleEntry {

    private final GameRule<?> rule;
    private final Material icon;
    private final Category category;
    private String warning;

    public GameRuleEntry(GameRule<?> rule, Material icon, Category category) {
        this.rule     = rule;
        this.icon     = icon;
        this.category = category;
    }

    public GameRule<?> getRule()           { return rule; }
    public String      getTechnicalName()  { return rule.getName(); }
    public Material    getIcon()           { return icon; }
    public Category    getCategory()       { return category; }
    public String      getWarning()        { return warning; }
    public void        setWarning(String w){ this.warning = w; }

    // display names here are fallback only — actual names come from LanguageManager
    public enum Category {
        FAVORITES("Favorites"),
        WORLD("World"),
        PLAYER("Player"),
        MOBS("Mobs"),
        DROPS("Drops & Loot"),
        ADMIN("Chat & Admin"),
        OTHER("Other");

        private final String display;

        Category(String display) {
            this.display = display;
        }

        public String getDisplayName() {
            return display;
        }
    }
}
