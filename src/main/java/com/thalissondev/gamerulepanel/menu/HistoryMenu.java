package com.thalissondev.gamerulepanel.menu;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.manager.GameruleChange;
import com.thalissondev.gamerulepanel.manager.LanguageManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class HistoryMenu {

    private final GameRulePanel plugin;
    private static final int PER_PAGE = 45;

    public HistoryMenu(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        open(player, 0);
    }

    public void open(Player p, int page) {
        LanguageManager lang = plugin.getLanguageManager();
        List<GameruleChange> history = plugin.getHistoryManager().getRecentChanges();

        int totalPages = Math.max(1, (int) Math.ceil((double) history.size() / PER_PAGE));
        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;

        Inventory inv = Bukkit.createInventory(null, 54, plugin.color(lang.getGuiString("history-title")));

        int start = page * PER_PAGE;
        int end   = Math.min(start + PER_PAGE, history.size());
        for (int i = start; i < end; i++) {
            inv.setItem(i - start, buildEntry(history.get(i)));
        }

        String pageLabel = lang.getGuiString("history-page")
                .replace("%page%",  String.valueOf(page + 1))
                .replace("%total%", String.valueOf(totalPages));

        inv.setItem(4,  makeItem(Material.PAPER,   pageLabel));
        inv.setItem(48, makeItem(Material.ARROW,   lang.getGuiString("history-prev")));
        inv.setItem(49, makeItem(Material.BARRIER, lang.getGuiString("history-back"), lang.getGuiString("history-back-desc")));
        inv.setItem(50, makeItem(Material.ARROW,   lang.getGuiString("history-next")));

        p.openInventory(inv);
    }

    private ItemStack buildEntry(GameruleChange change) {
        LanguageManager lang = plugin.getLanguageManager();
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color("&b&l📜 &f" + change.getRuleName()));

        List<String> lore = new ArrayList<>();
        lore.add(plugin.color(lang.getGuiString("entry-world")     + change.getWorldName()));
        lore.add(plugin.color(lang.getGuiString("entry-player")    + change.getPlayerName()));
        lore.add(plugin.color(lang.getGuiString("entry-old-value") + change.getOldValue()));
        lore.add(plugin.color(lang.getGuiString("entry-new-value") + change.getNewValue()));
        lore.add("");
        lore.add(plugin.color("&8🕒 " + change.getFormattedDate(lang.getGuiString("date-format"))));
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
