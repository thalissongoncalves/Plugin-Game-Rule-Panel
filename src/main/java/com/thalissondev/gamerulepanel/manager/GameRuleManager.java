package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.manager.GameRuleEntry.Category;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GameRuleManager {

    private final List<GameRuleEntry> entries = new ArrayList<>();

    public GameRuleManager(GameRulePanel plugin) {
        registerRules();
    }

    private void registerRules() {
        // world
        add(GameRule.DO_DAYLIGHT_CYCLE, Material.CLOCK,          Category.WORLD, "doDaylightCycle");
        add(GameRule.DO_WEATHER_CYCLE,  Material.WATER_BUCKET,   Category.WORLD, null);
        add(GameRule.DO_FIRE_TICK,      Material.FLINT_AND_STEEL,Category.WORLD, "doFireTick");
        add(GameRule.DO_VINES_SPREAD,   Material.VINE,           Category.WORLD, null);
        add(GameRule.RANDOM_TICK_SPEED, Material.SUGAR_CANE,     Category.WORLD, "randomTickSpeed");

        // player
        add(GameRule.KEEP_INVENTORY,           Material.CHEST,             Category.PLAYER, null);
        add(GameRule.NATURAL_REGENERATION,     Material.GOLDEN_APPLE,      Category.PLAYER, null);
        add(GameRule.FALL_DAMAGE,              Material.LEATHER_BOOTS,     Category.PLAYER, null);
        add(GameRule.FIRE_DAMAGE,              Material.LAVA_BUCKET,       Category.PLAYER, null);
        add(GameRule.FREEZE_DAMAGE,            Material.POWDER_SNOW_BUCKET,Category.PLAYER, null);
        add(GameRule.DO_IMMEDIATE_RESPAWN,     Material.TOTEM_OF_UNDYING,  Category.PLAYER, null);
        add(GameRule.DO_INSOMNIA,              Material.PHANTOM_MEMBRANE,  Category.PLAYER, null);
        add(GameRule.PLAYERS_SLEEPING_PERCENTAGE, Material.WHITE_BED,      Category.PLAYER, null);

        // mobs
        add(GameRule.DO_MOB_SPAWNING,   Material.ZOMBIE_HEAD,    Category.MOBS, null);
        add(GameRule.MOB_GRIEFING,      Material.CREEPER_HEAD,   Category.MOBS, "mobGriefing");
        add(GameRule.DO_ENTITY_DROPS,   Material.BONE,           Category.MOBS, null);
        add(GameRule.DO_WARDEN_SPAWNING,Material.SCULK_SHRIEKER, Category.MOBS, null);

        // drops
        add(GameRule.DO_MOB_LOOT,      Material.ROTTEN_FLESH, Category.DROPS, null);
        add(GameRule.DO_TILE_DROPS,    Material.COBBLESTONE,  Category.DROPS, null);
        add(GameRule.DO_TRADER_SPAWNING,Material.EMERALD,     Category.DROPS, null);

        // admin
        add(GameRule.SEND_COMMAND_FEEDBACK,         Material.PAPER,        Category.ADMIN, null);
        add(GameRule.LOG_ADMIN_COMMANDS,            Material.WRITABLE_BOOK,Category.ADMIN, null);
        add(GameRule.SHOW_DEATH_MESSAGES,           Material.SKELETON_SKULL,Category.ADMIN, null);
        add(GameRule.COMMAND_BLOCK_OUTPUT,          Material.COMMAND_BLOCK, Category.ADMIN, null);
        add(GameRule.COMMAND_MODIFICATION_BLOCK_LIMIT, Material.COMMAND_BLOCK, Category.ADMIN, null);

        // anything Bukkit has that wasn't registered manually goes here
        Set<String> alreadyAdded = entries.stream()
                .map(GameRuleEntry::getTechnicalName)
                .collect(Collectors.toCollection(HashSet::new));

        for (GameRule<?> rule : GameRule.values()) {
            if (!alreadyAdded.contains(rule.getName()))
                add(rule, Material.COMPARATOR, Category.OTHER, null);
        }
    }

    // warning is the rule key (used in LanguageManager to look up translations.<key>.warning)
    // pass null if the rule has no warning
    private void add(GameRule<?> rule, Material icon, Category cat, String warningKey) {
        GameRuleEntry entry = new GameRuleEntry(rule, icon, cat);
        entry.setWarning(warningKey);
        entries.add(entry);
    }

    public List<GameRuleEntry> getGameRuleEntries(World world) {
        Set<String> available = new HashSet<>(Arrays.asList(world.getGameRules()));
        return entries.stream()
                .filter(e -> available.contains(e.getTechnicalName()))
                .collect(Collectors.toList());
    }

    public Object getValue(World world, GameRule<?> rule) {
        try {
            return world.getGameRuleValue(rule);
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public <T> boolean setValue(World world, GameRule<T> rule, String value) {
        try {
            if (rule.getType() == Boolean.class)
                return world.setGameRule((GameRule<Boolean>) rule, Boolean.parseBoolean(value));

            if (rule.getType() == Integer.class)
                return world.setGameRule((GameRule<Integer>) rule, Integer.parseInt(value));

        } catch (Exception ex) {
            // invalid value, silently ignore
        }
        return false;
    }

    public boolean isBoolean(GameRule<?> rule) { return rule.getType() == Boolean.class; }
    public boolean isInteger(GameRule<?> rule)  { return rule.getType() == Integer.class; }
}
