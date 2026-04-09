package com.thalissondev.gamerulepanel.menu;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.util.SkullUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class WorldSelectorMenu {

    private final GameRulePanel plugin;

    // key = player UUID, value = first world selected for comparison (null = second not chosen yet)
    public static final Map<UUID, World> comparisonSubject = new HashMap<>();

    public WorldSelectorMenu(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        boolean comparing = comparisonSubject.containsKey(player.getUniqueId());
        String title = comparing
                ? plugin.color(plugin.getLanguageManager().getGuiString("compare-title"))
                : plugin.color(plugin.getLanguageManager().getGuiString("select-world"));

        Inventory inv = Bukkit.createInventory(null, 36, title);

        List<World> worlds = Bukkit.getWorlds();
        for (int i = 0; i < worlds.size() && i < 27; i++) {
            inv.setItem(i, buildWorldItem(worlds.get(i), comparing));
        }

        inv.setItem(27, buildLanguageButton());
        inv.setItem(31, comparing ? buildCancelCompareButton() : buildCompareButton());

        player.openInventory(inv);
    }

    private ItemStack buildWorldItem(World world, boolean comparing) {
        Material mat;
        switch (world.getEnvironment()) {
            case NETHER:  mat = Material.NETHERRACK; break;
            case THE_END: mat = Material.END_STONE;  break;
            default:      mat = Material.GRASS_BLOCK;
        }

        String prefix = plugin.getLanguageManager().getGuiString("world-item-prefix");
        ItemStack item = new ItemStack(mat);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color((comparing ? "&e&l" : "&b&l") + prefix + "&f" + world.getName()));

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(plugin.color(plugin.getLanguageManager().getGuiString("world-environment") + world.getEnvironment().name()));
        lore.add(plugin.color(plugin.getLanguageManager().getGuiString("world-active-rules") + world.getGameRules().length));
        lore.add("");
        lore.add(plugin.color(comparing
                ? plugin.getLanguageManager().getGuiString("world-click-compare")
                : plugin.getLanguageManager().getGuiString("world-click-open")));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack buildLanguageButton() {
        return makeItem(Material.GLOBE_BANNER_PATTERN,
                plugin.getLanguageManager().getGuiString("lang-selector"),
                plugin.getLanguageManager().getGuiString("lang-selector-desc"));
    }

    private ItemStack buildCompareButton() {
        // TODO: maybe add a preview of what will be compared
        ItemStack btn = SkullUtils.getCustomHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFmYmI1NWRmOGExM2MxODg0M2Q5M2U5NzU2Y2VlZTUyYjcxMGJlMmEzZGY3YThjMmI3Mzg1YzU3M2I3In19fQ==");
        ItemMeta meta = btn.getItemMeta();
        meta.setDisplayName(plugin.color(plugin.getLanguageManager().getGuiString("compare-mode-btn")));
        List<String> lore = new ArrayList<>();
        lore.add(plugin.color(plugin.getLanguageManager().getGuiString("compare-mode-desc1")));
        lore.add(plugin.color(plugin.getLanguageManager().getGuiString("compare-mode-desc2")));
        meta.setLore(lore);
        btn.setItemMeta(meta);
        return btn;
    }

    private ItemStack buildCancelCompareButton() {
        return makeItem(Material.BARRIER,
                plugin.color(plugin.getLanguageManager().getGuiString("cancel-compare")));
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
