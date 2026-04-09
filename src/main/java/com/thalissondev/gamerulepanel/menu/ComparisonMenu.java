package com.thalissondev.gamerulepanel.menu;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.manager.GameRuleEntry;
import com.thalissondev.gamerulepanel.manager.LanguageManager;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ComparisonMenu {

    private final GameRulePanel plugin;

    public ComparisonMenu(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public void open(Player p, World worldA, World worldB, int page) {
        LanguageManager lang = plugin.getLanguageManager();
        List<GameRuleEntry> rules = plugin.getGameRuleManager().getGameRuleEntries(worldA);

        int totalPages = (int) Math.ceil(rules.size() / 15.0);
        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;

        String title = plugin.color("&8" + worldA.getName() + " vs " + worldB.getName()
                + " &a(" + (page + 1) + "/" + totalPages + ")");
        Inventory inv = Bukkit.createInventory(null, 54, title);

        inv.setItem(3, buildWorldHeader(worldA));
        inv.setItem(4, buildPageHeader(page + 1, totalPages));
        inv.setItem(5, buildWorldHeader(worldB));

        int start = page * 15;
        int end   = Math.min(start + 15, rules.size());

        for (int i = start; i < end; i++) {
            GameRuleEntry entry = rules.get(i);
            GameRule<?> rule   = entry.getRule();
            Object valA = getSafeValue(worldA, rule);
            Object valB = getSafeValue(worldB, rule);
            boolean different = !String.valueOf(valA).equals(String.valueOf(valB));
            String ruleName   = lang.getRuleName(rule);

            int row      = (i - start) / 3;
            int col      = (i - start) % 3;
            int baseSlot = 9 + (row * 9) + (col * 3);

            inv.setItem(baseSlot,     buildRuleIndicator(ruleName, worldA.getName(), valA));
            inv.setItem(baseSlot + 1, buildSeparator(different, ruleName));
            inv.setItem(baseSlot + 2, buildRuleIndicator(ruleName, worldB.getName(), valB));
        }

        inv.setItem(48, navItem(Material.ARROW,   lang.getGuiString("previous-page")));
        inv.setItem(49, navItem(Material.BARRIER, lang.getGuiString("back-to-selector"), lang.getGuiString("back-desc")));
        inv.setItem(50, navItem(Material.ARROW,   lang.getGuiString("next-page")));

        p.openInventory(inv);
    }

    private Object getSafeValue(World world, GameRule<?> rule) {
        try { return world.getGameRuleValue(rule); }
        catch (Exception e) { return null; }
    }

    private ItemStack buildRuleIndicator(String name, String world, Object val) {
        LanguageManager lang = plugin.getLanguageManager();
        boolean active = val instanceof Boolean && (Boolean) val;
        ItemStack item = new ItemStack(active ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color("&f" + name));
        List<String> lore = new ArrayList<>();
        lore.add(plugin.color(lang.getGuiString("entry-world") + world));
        lore.add(plugin.color(lang.getGuiString("compare-value") + val));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack buildSeparator(boolean different, String ruleName) {
        LanguageManager lang = plugin.getLanguageManager();
        Material mat = different ? Material.RED_STAINED_GLASS_PANE : Material.WHITE_STAINED_GLASS_PANE;
        ItemStack item = new ItemStack(mat);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color(different
                ? lang.getGuiString("compare-different")
                : lang.getGuiString("compare-equal")));
        List<String> lore = new ArrayList<>();
        lore.add(plugin.color(lang.getGuiString("compare-rule") + ruleName));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack buildWorldHeader(World world) {
        ItemStack item = new ItemStack(Material.GRASS_BLOCK);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color("&b" + world.getName()));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack buildPageHeader(int page, int total) {
        LanguageManager lang = plugin.getLanguageManager();
        String label = lang.getGuiString("history-page")
                .replace("%page%",  String.valueOf(page))
                .replace("%total%", String.valueOf(total));
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color(label));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack navItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color(name));
        if (lore.length > 0) {
            List<String> lines = new ArrayList<>();
            for (String l : lore) lines.add(plugin.color(l));
            meta.setLore(lines);
        }
        item.setItemMeta(meta);
        return item;
    }
}
