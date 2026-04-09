package com.thalissondev.gamerulepanel.menu;

import com.thalissondev.gamerulepanel.GameRulePanel;
import com.thalissondev.gamerulepanel.menu.MenuManager.PlayerSession;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatInputListener implements Listener {

    private final GameRulePanel plugin;

    private static final Map<UUID, GameRule<?>>   pendingInt    = new HashMap<>();
    private static final Map<UUID, PlayerSession> pendingSearch = new HashMap<>();
    private static final Map<UUID, PlayerSession> pendingReset  = new HashMap<>();
    private static final Map<UUID, Long>          timeouts      = new HashMap<>();

    public ChatInputListener(GameRulePanel plugin) {
        this.plugin = plugin;
        startCleanupTask();
    }

    public static void awaitInput(Player p, GameRule<?> rule) {
        pendingInt.put(p.getUniqueId(), rule);
        timeouts.put(p.getUniqueId(), System.currentTimeMillis() + 30_000L);
    }

    public static void awaitSearch(Player p, PlayerSession session) {
        pendingSearch.put(p.getUniqueId(), session);
        timeouts.put(p.getUniqueId(), System.currentTimeMillis() + 30_000L);
    }

    public static void awaitResetConfirm(Player p, PlayerSession session) {
        pendingReset.put(p.getUniqueId(), session);
        timeouts.put(p.getUniqueId(), System.currentTimeMillis() + 30_000L);
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player p   = event.getPlayer();
        UUID uid   = p.getUniqueId();
        String msg = event.getMessage();

        if (pendingInt.containsKey(uid)) {
            event.setCancelled(true);
            GameRule<?> rule = pendingInt.remove(uid);
            timeouts.remove(uid);
            if (isCancelWord(msg)) {
                p.sendMessage(plugin.getMessage("operation-cancelled"));
                return;
            }
            processIntegerInput(p, rule, msg);
            return;
        }

        if (pendingSearch.containsKey(uid)) {
            event.setCancelled(true);
            PlayerSession session = pendingSearch.remove(uid);
            timeouts.remove(uid);
            if (isCancelWord(msg)) {
                session.filter = "";
                p.sendMessage(plugin.getMessage("operation-cancelled"));
                reopenMenuAsync(p, session);
                return;
            }
            session.filter = msg;
            reopenMenuAsync(p, session);
            return;
        }

        if (pendingReset.containsKey(uid)) {
            event.setCancelled(true);
            PlayerSession session = pendingReset.remove(uid);
            timeouts.remove(uid);
            if (msg.equalsIgnoreCase("confirmar") || msg.equalsIgnoreCase("confirm")) {
                resetAll(p, session);
            } else {
                p.sendMessage(plugin.getMessage("operation-cancelled"));
                reopenMenuAsync(p, session);
            }
        }
    }

    private void processIntegerInput(Player p, GameRule<?> rule, String msg) {
        String[] parts = msg.split(":");
        String rawValue = parts[0];
        Integer scheduleMinutes = null;

        if (parts.length > 1) {
            try { scheduleMinutes = Integer.parseInt(parts[1]); }
            catch (NumberFormatException ignored) {}
        }

        final Integer mins = scheduleMinutes;
        try {
            int value = Integer.parseInt(rawValue);
            new BukkitRunnable() {
                @Override
                public void run() {
                    World world        = p.getWorld();
                    String currentValue = String.valueOf(world.getGameRuleValue(rule));
                    PlayerSession s    = plugin.getMenuManager().getSession(p.getUniqueId());

                    if (mins != null && mins > 0) {
                        plugin.getTaskScheduler().scheduleTemporaryRule(world, rule, String.valueOf(value), currentValue, mins);
                        p.sendMessage(plugin.getMessage("temporary-rule")
                                .replace("%rule%",  rule.getName())
                                .replace("%value%", String.valueOf(value))
                                .replace("%mins%",  String.valueOf(mins)));
                    } else {
                        if (s != null && s.globalMode) {
                            for (World w : Bukkit.getWorlds()) {
                                plugin.getGameRuleManager().setValue(w, rule, String.valueOf(value));
                                plugin.getHistoryManager().logChange(p.getName(), w.getName() + " (Global)", rule.getName(), currentValue, String.valueOf(value));
                            }
                        } else {
                            plugin.getGameRuleManager().setValue(world, rule, String.valueOf(value));
                            plugin.getHistoryManager().logChange(p.getName(), world.getName(), rule.getName(), currentValue, String.valueOf(value));
                        }
                        p.sendMessage(plugin.getMessage("integer-success")
                                .replace("%rule%",  rule.getName())
                                .replace("%value%", String.valueOf(value)));
                    }

                    if (s != null)
                        plugin.getMenuManager().openMenu(p, s.world, s.category, s.page, s.filter);
                }
            }.runTask(plugin);
        } catch (NumberFormatException ex) {
            p.sendMessage(plugin.getMessage("integer-invalid"));
        }
    }

    @SuppressWarnings("unchecked")
    private void resetAll(Player p, PlayerSession s) {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (GameRule<?> rule : GameRule.values()) {
                    if (rule.getType() == Boolean.class)
                        s.world.setGameRule((GameRule<Boolean>) rule, false);
                    else if (rule.getType() == Integer.class)
                        s.world.setGameRule((GameRule<Integer>) rule, 3);
                }
                p.sendMessage(plugin.getMessage("reset-all-success").replace("%world%", s.world.getName()));
                plugin.getHistoryManager().logChange(p.getName(), s.world.getName(), "ALL_RULES", "VARIOUS", "DEFAULT");
                plugin.getMenuManager().openMenu(p, s.world, s.category, s.page, s.filter);
            }
        }.runTask(plugin);
    }

    private void reopenMenuAsync(Player p, PlayerSession session) {
        new BukkitRunnable() {
            @Override
            public void run() {
                plugin.getMenuManager().openMenu(p, session.world, session.category, session.page, session.filter);
            }
        }.runTask(plugin);
    }

    private void startCleanupTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                pendingInt.entrySet().removeIf(e    -> checkTimeout(e.getKey(), now));
                pendingSearch.entrySet().removeIf(e -> checkTimeout(e.getKey(), now));
                pendingReset.entrySet().removeIf(e  -> checkTimeout(e.getKey(), now));
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private boolean checkTimeout(UUID uid, long now) {
        Long expiry = timeouts.get(uid);
        if (expiry == null || expiry > now) return false;
        timeouts.remove(uid);
        Player p = Bukkit.getPlayer(uid);
        if (p != null) p.sendMessage(plugin.getMessage("integer-timeout"));
        return true;
    }

    private boolean isCancelWord(String msg) {
        return msg.equalsIgnoreCase("cancelar") || msg.equalsIgnoreCase("cancel");
    }
}
