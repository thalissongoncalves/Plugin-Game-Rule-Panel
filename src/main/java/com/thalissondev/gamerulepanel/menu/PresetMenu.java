package com.thalissondev.gamerulepanel.menu;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.manager.LanguageManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class PresetMenu {

    private final GameRulePanel plugin;

    public PresetMenu(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public void open(Player p, World world) {
        LanguageManager lang = plugin.getLanguageManager();
        String title = plugin.color(lang.getGuiString("presets-title") + ": " + world.getName());
        Inventory inv = Bukkit.createInventory(null, 36, title);

        List<String> presets = plugin.getPresetManager().getPresetNames();
        for (int i = 0; i < presets.size() && i < 27; i++) {
            inv.setItem(i, buildPresetItem(presets.get(i)));
        }

        inv.setItem(31, makeItem(Material.ANVIL, lang.getGuiString("preset-create-btn"),
                lang.getGuiString("preset-create-desc1"),
                lang.getGuiString("preset-create-desc2")));
        inv.setItem(35, makeItem(Material.ARROW, lang.getGuiString("preset-back")));

        p.openInventory(inv);
    }

    private ItemStack buildPresetItem(String name) {
        LanguageManager lang = plugin.getLanguageManager();
        ItemStack item = new ItemStack(Material.BOOKSHELF);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color(lang.getGuiString("preset-item-prefix") + "&f" + name));

        List<String> lore = new ArrayList<>();
        lore.add(plugin.color(lang.getGuiString("preset-left-click")));
        lore.add(plugin.color(lang.getGuiString("preset-shift-right")));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack makeItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color(name));
        List<String> lines = new ArrayList<>();
        for (String l : lore) lines.add(plugin.color(l));
        meta.setLore(lines);
        item.setItemMeta(meta);
        return item;
    }
}
