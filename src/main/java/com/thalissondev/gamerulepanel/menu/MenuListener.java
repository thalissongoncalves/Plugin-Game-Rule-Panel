package com.thalissondev.gamerulepanel.menu;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.manager.GameRuleEntry;
import com.thalissondev.gamerulepanel.manager.GameRuleManager;
import com.thalissondev.gamerulepanel.menu.MenuManager.PlayerSession;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MenuListener implements Listener {

    private final GameRulePanel plugin;

    public MenuListener(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();

        String selectorTitle  = plugin.color(plugin.getLanguageManager().getGuiString("select-world"));
        String compareTitle   = plugin.color(plugin.getLanguageManager().getGuiString("compare-title"));
        String historyTitle   = plugin.color(plugin.getLanguageManager().getGuiString("history-title"));
        String presetsTitleStripped = org.bukkit.ChatColor.stripColor(
                plugin.getLanguageManager().getGuiString("presets-title"));

        if (title.equals(selectorTitle) || title.equals(compareTitle)) {
            event.setCancelled(true);
            handleWorldSelector(player, event);
            return;
        }

        if (title.equals(historyTitle)) {
            event.setCancelled(true);
            handleHistoryClick(player, event);
            return;
        }

        // use startsWith because the preset title includes the world name at the end
        if (org.bukkit.ChatColor.stripColor(title).startsWith(presetsTitleStripped)) {
            event.setCancelled(true);
            handlePresetClick(player, event);
            return;
        }

        if (org.bukkit.ChatColor.stripColor(title).contains(" vs ")) {
            event.setCancelled(true);
            handleCompareClick(player, event);
            return;
        }

        // identify the main menu by the first word of its title
        String guiWord = org.bukkit.ChatColor.stripColor(plugin.getLanguageManager().getGuiString("title")).split(" ")[0];
        if (!org.bukkit.ChatColor.stripColor(title).contains(guiWord)) return;

        event.setCancelled(true);
        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return;

        PlayerSession s = plugin.getMenuManager().getSession(player.getUniqueId());
        if (s == null) return;

        int slot = event.getSlot();

        // slots 0-7 are category tabs
        if (slot <= 7) {
            GameRuleEntry.Category[] cats = GameRuleEntry.Category.values();
            if (slot < cats.length) {
                plugin.getMenuManager().openMenu(player, s.world, cats[slot], 0, s.filter);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1f);
            }
            return;
        }

        if (slot == 8) {
            // toggle global mode — applies changes to all worlds at once
            s.globalMode = !s.globalMode;
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, s.globalMode ? 1.5f : 0.5f);
            player.sendMessage(plugin.getMessage(s.globalMode ? "global-mode-on" : "global-mode-off"));
            plugin.getMenuManager().openMenu(player, s.world, s.category, s.page, s.filter);
            return;
        }

        if (slot >= 9 && slot <= 44) {
            handleRuleClick(player, s, slot, event.getClick());
            return;
        }

        switch (slot) {
            case 45:
                player.closeInventory();
                player.sendMessage(plugin.getMessage("confirm-reset-all").replace("%world%", s.world.getName()));
                ChatInputListener.awaitResetConfirm(player, s);
                break;
            case 46:
                player.closeInventory();
                player.sendMessage(plugin.getMessage("search-prompt"));
                ChatInputListener.awaitSearch(player, s);
                break;
            case 47:
                plugin.getHistoryMenu().open(player);
                player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1f, 1f);
                break;
            case 48:
                plugin.getMenuManager().openMenu(player, s.world, s.category, s.page - 1, s.filter);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f);
                break;
            case 49:
                plugin.getPresetMenu().open(player, s.world);
                player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1f, 1f);
                break;
            case 50:
                plugin.getMenuManager().openMenu(player, s.world, s.category, s.page + 1, s.filter);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f);
                break;
            case 52:
                plugin.getMenuManager().openMenu(player, s.world, s.category, s.page, s.filter);
                player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1f, 1.5f);
                break;
            case 53:
                plugin.getWorldSelectorMenu().open(player);
                player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_DOOR_CLOSE, 1f, 1f);
                break;
        }
    }

    private void handleHistoryClick(Player player, InventoryClickEvent event) {
        int slot    = event.getSlot();
        int curPage = readPageFromSlot4(event);

        if (slot == 49) {
            PlayerSession s = plugin.getMenuManager().getSession(player.getUniqueId());
            if (s != null) plugin.getMenuManager().openMenu(player, s.world, s.category, s.page, s.filter);
            else plugin.getWorldSelectorMenu().open(player);
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1f);
        } else if (slot == 48) {
            plugin.getHistoryMenu().open(player, curPage - 1);
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1f);
        } else if (slot == 50) {
            plugin.getHistoryMenu().open(player, curPage + 1);
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1f);
        }
    }

    private void handleCompareClick(Player player, InventoryClickEvent event) {
        String stripped = org.bukkit.ChatColor.stripColor(event.getView().getTitle());
        String[] parts = stripped.split(" vs ");
        if (parts.length < 2) return;

        String nameA = parts[0];
        String nameB = parts[1].split(" \\(")[0];

        World wA = Bukkit.getWorld(nameA);
        World wB = Bukkit.getWorld(nameB);
        if (wA == null || wB == null) return;

        int page = readPageFromSlot4(event);
        int slot = event.getSlot();

        if (slot == 49) {
            plugin.getWorldSelectorMenu().open(player);
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
        } else if (slot == 48) {
            plugin.getComparisonMenu().open(player, wA, wB, page - 1);
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1f);
        } else if (slot == 50) {
            plugin.getComparisonMenu().open(player, wA, wB, page + 1);
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1f);
        }
    }

    private void handleWorldSelector(Player player, InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;

        if (event.getSlot() == 27) {
            cycleLanguage(player);
            return;
        }

        if (event.getSlot() == 31) {
            if (WorldSelectorMenu.comparisonSubject.containsKey(player.getUniqueId()))
                WorldSelectorMenu.comparisonSubject.remove(player.getUniqueId());
            else
                WorldSelectorMenu.comparisonSubject.put(player.getUniqueId(), null);
            plugin.getWorldSelectorMenu().open(player);
            return;
        }

        // match by suffix to support any language prefix
        String stripped = org.bukkit.ChatColor.stripColor(item.getItemMeta().getDisplayName());
        World world = null;
        for (World w : Bukkit.getWorlds()) {
            if (stripped.endsWith(w.getName())) {
                world = w;
                break;
            }
        }
        if (world == null) return;

        if (WorldSelectorMenu.comparisonSubject.containsKey(player.getUniqueId())) {
            World first = WorldSelectorMenu.comparisonSubject.get(player.getUniqueId());
            if (first == null) {
                // first world selected — save and reopen to pick the second
                WorldSelectorMenu.comparisonSubject.put(player.getUniqueId(), world);
                plugin.getWorldSelectorMenu().open(player);
            } else {
                // second world selected — open comparison
                WorldSelectorMenu.comparisonSubject.remove(player.getUniqueId());
                plugin.getComparisonMenu().open(player, first, world, 0);
            }
        } else {
            plugin.getMenuManager().openMenu(player, world, GameRuleEntry.Category.WORLD, 0, "");
            player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
        }
    }

    private void handlePresetClick(Player player, InventoryClickEvent event) {
        int slot = event.getSlot();
        PlayerSession s = plugin.getMenuManager().getSession(player.getUniqueId());
        if (s == null) return;

        if (slot == 35) {
            plugin.getMenuManager().openMenu(player, s.world, s.category, s.page, s.filter);
            return;
        }
        if (slot == 31) {
            // use timestamp in name to avoid collisions
            String name = "Preset_" + System.currentTimeMillis();
            plugin.getPresetManager().savePreset(name, s.world);
            player.sendMessage(plugin.getMessage("preset-created").replace("%name%", name));
            plugin.getPresetMenu().open(player, s.world);
            return;
        }

        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType() != Material.BOOKSHELF) return;

        String presetPrefix = org.bukkit.ChatColor.stripColor(plugin.getLanguageManager().getGuiString("preset-item-prefix"));
        String name = org.bukkit.ChatColor.stripColor(item.getItemMeta().getDisplayName()).replace(presetPrefix, "");
        if (event.getClick() == ClickType.SHIFT_RIGHT) {
            plugin.getPresetManager().deletePreset(name);
            player.sendMessage(plugin.getMessage("preset-deleted").replace("%name%", name));
        } else {
            plugin.getPresetManager().applyPreset(name, s.world);
            player.sendMessage(plugin.getMessage("preset-applied").replace("%name%", name));
        }
        plugin.getPresetMenu().open(player, s.world);
    }

    private void handleRuleClick(Player player, PlayerSession s, int slot, ClickType click) {
        GameRuleManager mgr = plugin.getGameRuleManager();

        // filter must match MenuManager exactly to get the correct index
        List<GameRuleEntry> visible = mgr.getGameRuleEntries(s.world).stream()
                .filter(e -> {
                    if (s.category == GameRuleEntry.Category.FAVORITES)
                        return plugin.getStorageManager().isFavorite(player.getUniqueId(), e.getTechnicalName());
                    return e.getCategory() == s.category || s.category == GameRuleEntry.Category.OTHER;
                })
                .filter(e -> {
                    if (s.filter == null || s.filter.isEmpty()) return true;
                    String f = s.filter.toLowerCase();
                    return plugin.getLanguageManager().getRuleName(e.getRule()).toLowerCase().contains(f)
                            || e.getTechnicalName().toLowerCase().contains(f);
                })
                .toList();

        int idx = (s.page * 36) + (slot - 9);
        if (idx >= visible.size()) return;

        GameRuleEntry entry = visible.get(idx);
        GameRule<?> rule = entry.getRule();

        // shift+click = toggle favorite
        if (click == ClickType.SHIFT_LEFT || click == ClickType.SHIFT_RIGHT) {
            plugin.getStorageManager().toggleFavorite(player.getUniqueId(), rule.getName());
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.5f);
            plugin.getMenuManager().openMenu(player, s.world, s.category, s.page, s.filter);
            return;
        }

        // right click = reset to default
        if (click == ClickType.RIGHT) {
            resetSingleRule(player, s, rule);
            return;
        }

        if (mgr.isBoolean(rule)) {
            toggleBoolean(player, s, mgr, rule);
        } else if (mgr.isInteger(rule)) {
            player.closeInventory();
            player.sendMessage(plugin.getMessage("integer-prompt").replace("%rule%", rule.getName()));
            ChatInputListener.awaitInput(player, rule);
        }
    }

    private void toggleBoolean(Player player, PlayerSession s, GameRuleManager mgr, GameRule<?> rule) {
        boolean current = (Boolean) mgr.getValue(s.world, rule);
        String oldVal = String.valueOf(current);
        String newVal = String.valueOf(!current);

        if (s.globalMode) {
            for (World w : Bukkit.getWorlds()) {
                mgr.setValue(w, rule, newVal);
                plugin.getHistoryManager().logChange(player.getName(), w.getName() + " (Global)", rule.getName(), oldVal, newVal);
                plugin.getWebhookManager().sendAlert(player.getName(), w.getName() + " (Global)", rule.getName(), oldVal, newVal);
            }
        } else {
            mgr.setValue(s.world, rule, newVal);
            plugin.getHistoryManager().logChange(player.getName(), s.world.getName(), rule.getName(), oldVal, newVal);
            plugin.getWebhookManager().sendAlert(player.getName(), s.world.getName(), rule.getName(), oldVal, newVal);
        }

        boolean toggled = Boolean.parseBoolean(newVal);
        player.playSound(player.getLocation(),
                toggled ? Sound.BLOCK_BEACON_ACTIVATE : Sound.BLOCK_BEACON_DEACTIVATE, 1f, 1.5f);
        player.spawnParticle(toggled ? resolveParticle("HAPPY_VILLAGER", "VILLAGER_HAPPY")
                                     : resolveParticle("LARGE_SMOKE", "CAMPFIRE_COSY_SMOKE", "SMOKE_NORMAL"),
                player.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0.05);

        plugin.getMenuManager().openMenu(player, s.world, s.category, s.page, s.filter);
    }

    @SuppressWarnings("unchecked")
    private void resetSingleRule(Player player, PlayerSession s, GameRule<?> rule) {
        String oldV = String.valueOf(s.world.getGameRuleValue(rule));
        String newV = rule.getType() == Boolean.class ? "false" : "3";

        if (s.globalMode) {
            for (World w : Bukkit.getWorlds()) {
                applyDefault(w, rule);
                plugin.getHistoryManager().logChange(player.getName(), w.getName() + " (Global)", rule.getName(), oldV, newV);
                plugin.getWebhookManager().sendAlert(player.getName(), w.getName() + " (Global)", rule.getName(), oldV, newV);
            }
            player.sendMessage(plugin.getMessage("global-reset-success").replace("%rule%", rule.getName()));
        } else {
            applyDefault(s.world, rule);
            plugin.getHistoryManager().logChange(player.getName(), s.world.getName(), rule.getName(), oldV, newV);
            plugin.getWebhookManager().sendAlert(player.getName(), s.world.getName(), rule.getName(), oldV, newV);
            player.sendMessage(plugin.getMessage("reset-success")
                    .replace("%rule%", rule.getName()).replace("%world%", s.world.getName()));
        }

        player.spawnParticle(resolveParticle("FLAME"), player.getLocation().add(0, 1, 0), 15, 0.5, 0.5, 0.5, 0.05);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.5f, 1f);
        plugin.getMenuManager().openMenu(player, s.world, s.category, s.page, s.filter);
    }

    @SuppressWarnings("unchecked")
    private void applyDefault(World world, GameRule<?> rule) {
        if (rule.getType() == Boolean.class)
            world.setGameRule((GameRule<Boolean>) rule, false);
        else if (rule.getType() == Integer.class)
            world.setGameRule((GameRule<Integer>) rule, 3);
    }

    private void cycleLanguage(Player player) {
        List<String> langs = plugin.getLanguageManager().getAvailableLanguages();
        String cur = plugin.getLanguageManager().getCurrentLanguage();
        int idx = langs.indexOf(cur);
        String next = langs.get((idx + 1) % langs.size());
        plugin.getLanguageManager().setLanguage(next);
        player.sendMessage(plugin.getMessage("lang-changed").replace("%lang%", next));
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1f, 1f);
        plugin.getWorldSelectorMenu().open(player);
    }

    // tries each name in order — Bukkit renamed some particles between 1.20.4 and 1.20.5+
    private static Particle resolveParticle(String... candidates) {
        for (String name : candidates) {
            try { return Particle.valueOf(name); } catch (IllegalArgumentException ignored) {}
        }
        return Particle.CRIT;
    }

    // reads the current page from the info item in slot 4 — a bit fragile but works
    private int readPageFromSlot4(InventoryClickEvent event) {
        try {
            ItemStack info = event.getInventory().getItem(4);
            if (info != null && info.hasItemMeta()) {
                String txt = org.bukkit.ChatColor.stripColor(info.getItemMeta().getDisplayName());
                return Integer.parseInt(txt.split(" ")[1]) - 1;
            }
        } catch (Exception ignored) {}
        return 0;
    }
}
