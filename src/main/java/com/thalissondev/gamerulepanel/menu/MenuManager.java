package com.thalissondev.gamerulepanel.menu;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.manager.GameRuleEntry;
import com.thalissondev.gamerulepanel.manager.GameRuleManager;
import com.thalissondev.gamerulepanel.manager.LanguageManager;
import com.thalissondev.gamerulepanel.util.SkullUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class MenuManager {

    private final GameRulePanel plugin;
    private final Map<UUID, PlayerSession> sessions = new HashMap<>();

    private static final int SIZE     = 54;
    private static final int PER_PAGE = 36;

    // tab head textures — order must match the Category enum
    private final String[] tabTextures = {
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTRiMzk2N2UxZjllY2RjMDJkOTMxNTU2NTI5ZTU4NGVkMTBjNWMxNTQwYmFkMjQwZmFjMTE1ZTllZTc2ZCJ9fX0=",
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODlhYmZkYzI1M2E0Y2M0ZDhkZDNkY2E2NGE0NjEzZjg3MTU3MGFkYmYxMWViZGE1OWQ2N2QyNTVhZjg0In19fQ==",
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzdhZWU5YTc1YmYwZGY3ODk3MTgzMDE1Y2NhMGIyYTdkNzU1YzVjMTFkYWUyYzdlYjA3ZTMyZWQzZTFmIn19fQ==",
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNhOGVjYzIzYTM2ZTk2OTFjNGVjYzlhMDkxYmI1NGYyNjAzMmYxYjRlOTRlYzY4OTczZWU3M2IzYmFmIn19fQ==",
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjY4N2M3ZmU4YjBkYmNlYmRjMWYwN2E0YTEzYmY3OGUwNmFjYTM3YjI1OTNjMWExMmE0NmE1MjYzYTYxYTYifX19",
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTFlYTRmNWYwNzI5MzVmZTI2MTI0ZWViYTEzYTJjMTFlNjU0YTJlODUyMzE3OTNmYTczYjlmOTI4NmFlZTMifX19",
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFmYmI1NWRmOGExM2MxODg0M2Q5M2U5NzU2Y2VlZTUyYjcxMGJlMmEzZGY3YThjMmI3Mzg1YzU3M2I3In19fQ=="
    };

    public MenuManager(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public void openMenu(Player player, World world, GameRuleEntry.Category cat, int page, String filter) {
        PlayerSession s = sessions.computeIfAbsent(player.getUniqueId(),
                k -> new PlayerSession(world, cat, page, filter));
        s.world    = world;
        s.category = cat;
        s.filter   = filter;

        List<GameRuleEntry> visible = filterEntries(player, world, cat, filter);

        int totalPages = Math.max(1, (int) Math.ceil((double) visible.size() / PER_PAGE));
        int pg = Math.max(0, Math.min(page, totalPages - 1));
        s.page = pg;

        String rawTitle = plugin.getLanguageManager().getGuiString("title")
                .replace("%world%", world.getName())
                .replace("%page%",  String.valueOf(pg + 1))
                .replace("%total%", String.valueOf(totalPages));

        String prefix = s.globalMode ? "&6&l[GLOBAL] " : "";
        Inventory inv = Bukkit.createInventory(null, SIZE, plugin.color(prefix + rawTitle));

        buildTabs(inv, cat);

        int start = pg * PER_PAGE;
        int end   = Math.min(start + PER_PAGE, visible.size());
        for (int i = start; i < end; i++) {
            inv.setItem(9 + (i - start), buildRuleItem(player, world, visible.get(i)));
        }

        buildFooter(inv, filter);
        inv.setItem(8, buildGlobalButton(s.globalMode));

        player.openInventory(inv);
    }

    private List<GameRuleEntry> filterEntries(Player player, World world, GameRuleEntry.Category cat, String filter) {
        return plugin.getGameRuleManager().getGameRuleEntries(world).stream()
                .filter(e -> {
                    if (cat == GameRuleEntry.Category.FAVORITES)
                        return plugin.getStorageManager().isFavorite(player.getUniqueId(), e.getTechnicalName());
                    return e.getCategory() == cat || cat == GameRuleEntry.Category.OTHER;
                })
                .filter(e -> {
                    if (filter == null || filter.isEmpty()) return true;
                    String f = filter.toLowerCase();
                    return plugin.getLanguageManager().getRuleName(e.getRule()).toLowerCase().contains(f)
                            || e.getTechnicalName().toLowerCase().contains(f);
                })
                .collect(Collectors.toList());
    }

    private void buildTabs(Inventory inv, GameRuleEntry.Category current) {
        GameRuleEntry.Category[] cats = GameRuleEntry.Category.values();
        for (int i = 0; i < cats.length; i++) {
            ItemStack head = SkullUtils.getCustomHead(tabTextures[i]);
            ItemMeta m = head.getItemMeta();
            String name = plugin.getLanguageManager().getCategoryName(cats[i]);
            m.setDisplayName(plugin.color((cats[i] == current ? "&b&l» &f&l" : "&7") + name));
            head.setItemMeta(m);
            inv.setItem(i, head);
        }
    }

    private void buildFooter(Inventory inv, String filter) {
        LanguageManager lang = plugin.getLanguageManager();
        String noFilter    = lang.getGuiString("filter-none");
        String filterLabel = (filter == null || filter.isEmpty()) ? noFilter : filter;

        inv.setItem(45, makeItem(Material.TNT,           lang.getGuiString("reset-all-btn"),   lang.getGuiString("reset-all-desc")));
        inv.setItem(46, makeItem(Material.COMPASS,       lang.getGuiString("search-btn"),       lang.getGuiString("filter-label") + filterLabel));
        inv.setItem(47, buildHistoryButton());
        inv.setItem(48, makeItem(Material.ARROW,         lang.getGuiString("prev-page-btn"),    lang.getGuiString("prev-page-desc")));
        inv.setItem(49, makeItem(Material.BREWING_STAND, lang.getGuiString("presets-btn"),      lang.getGuiString("presets-desc")));
        inv.setItem(50, makeItem(Material.ARROW,         lang.getGuiString("next-page-btn"),    lang.getGuiString("next-page-desc")));
        inv.setItem(52, makeItem(Material.SUNFLOWER,     lang.getGuiString("refresh-button"),   lang.getGuiString("refresh-desc")));
        inv.setItem(53, makeItem(Material.BARRIER,       lang.getGuiString("back-to-selector"), lang.getGuiString("back-desc")));
    }

    private ItemStack buildRuleItem(Player player, World world, GameRuleEntry entry) {
        LanguageManager lang = plugin.getLanguageManager();
        GameRuleManager mgr  = plugin.getGameRuleManager();

        String name = lang.getRuleName(entry.getRule());
        String desc = lang.getRuleDescription(entry.getRule());

        ItemStack item = new ItemStack(entry.getIcon());
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color("&b&l" + name));

        List<String> lore = new ArrayList<>();

        if (plugin.getStorageManager().isFavorite(player.getUniqueId(), entry.getTechnicalName()))
            lore.add(plugin.color(lang.getGuiString("rule-favorite")));

        lore.add(plugin.color("&8&m                                     "));
        lore.add(plugin.color("&7" + desc));

        String warning = lang.getRuleWarning(entry.getRule());
        if (warning != null) {
            lore.add("");
            lore.add(plugin.color(lang.getGuiString("warning-label") + warning));
        }

        lore.add(plugin.color("&8&m                                     "));
        lore.add(plugin.color(lang.getGuiString("rule-state") + resolveStatus(mgr, world, entry, lang)));
        lore.add(plugin.color("&8&m                                     "));
        lore.add(plugin.color(lang.getGuiString("rule-left-click")));
        lore.add(plugin.color(lang.getGuiString("rule-right-click")));
        lore.add(plugin.color(lang.getGuiString("rule-shift-click")));
        lore.add(plugin.color("&8&m                                     "));

        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private String resolveStatus(GameRuleManager mgr, World world, GameRuleEntry entry, LanguageManager lang) {
        Object val = mgr.getValue(world, entry.getRule());
        if (val instanceof Boolean)
            return (Boolean) val ? lang.getGuiString("status-enabled") : lang.getGuiString("status-disabled");
        if (val != null)
            return "&e&l" + val;
        return "&8N/A";
    }

    private ItemStack buildGlobalButton(boolean active) {
        String tex = active
                ? "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmU0ZGE5ZWI4YzE4M2VmYTIzNThlNmI2NDMyYWI4Zjc4MjVjMzY3YjA5Njk1YTllZjI5OTgyZGEyY2E3MWIifX19"
                : "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFmYmI1NWRmOGExM2MxODg0M2Q5M2U5NzU2Y2VlZTUyYjcxMGJlMmEzZGY3YThjMmI3Mzg1YzU3M2I3In19fQ==";
        LanguageManager lang = plugin.getLanguageManager();
        ItemStack item = SkullUtils.getCustomHead(tex);
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color(active ? lang.getGuiString("global-on") : lang.getGuiString("global-off")));
        List<String> lore = new ArrayList<>();
        lore.add(plugin.color(lang.getGuiString("global-desc1")));
        lore.add(plugin.color(lang.getGuiString("global-desc2")));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack buildHistoryButton() {
        LanguageManager lang = plugin.getLanguageManager();
        ItemStack item = SkullUtils.getCustomHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmU0ZGE5ZWI4YzE4M2VmYTIzNThlNmI2NDMyYWI4Zjc4MjVjMzY3YjA5Njk1YTllZjI5OTgyZGEyY2E3MWIifX19");
        ItemMeta meta  = item.getItemMeta();
        meta.setDisplayName(plugin.color(lang.getGuiString("history-btn")));
        meta.setLore(Collections.singletonList(plugin.color(lang.getGuiString("history-desc"))));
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

    public PlayerSession getSession(UUID uuid) {
        return sessions.get(uuid);
    }

    public static class PlayerSession {
        public World world;
        public GameRuleEntry.Category category;
        public int    page;
        public String filter;
        public boolean globalMode = false;

        public PlayerSession(World world, GameRuleEntry.Category category, int page, String filter) {
            this.world    = world;
            this.category = category;
            this.page     = page;
            this.filter   = filter;
        }
    }
}
