package com.thalissondev.gamerulepanel.manager;

import com.thalissondev.gamerulepanel.GameRulePanel;
import org.bukkit.Bukkit;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class DiscordWebhookManager {

    private final GameRulePanel plugin;

    public DiscordWebhookManager(GameRulePanel plugin) {
        this.plugin = plugin;
    }

    public void sendAlert(String player, String world, String rule, String oldVal, String newVal) {
        String webhookUrl = plugin.getConfig().getString("webhook-url", "");
        if (webhookUrl.isEmpty() || !webhookUrl.startsWith("http")) return;

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(webhookUrl).openConnection();
                con.setRequestMethod("POST");
                con.addRequestProperty("Content-Type", "application/json");
                con.addRequestProperty("User-Agent", "Java-GameRulePanel");
                con.setDoOutput(true);

                StringBuilder sb = new StringBuilder();
                sb.append("{\"embeds\": [{");
                sb.append("\"title\": \"Gamerule Alterada\",");
                sb.append("\"color\": 3066993,");
                sb.append("\"fields\": [");
                sb.append("{\"name\": \"Jogador\", \"value\": \"").append(player).append("\", \"inline\": true},");
                sb.append("{\"name\": \"Mundo\", \"value\": \"").append(world).append("\", \"inline\": true},");
                sb.append("{\"name\": \"Regra\", \"value\": \"").append(rule).append("\", \"inline\": true},");
                sb.append("{\"name\": \"Antes\", \"value\": \"").append(oldVal).append("\", \"inline\": true},");
                sb.append("{\"name\": \"Depois\", \"value\": \"").append(newVal).append("\", \"inline\": true}");
                sb.append("]}]}");

                byte[] body = sb.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = con.getOutputStream()) {
                    os.write(body, 0, body.length);
                }

                con.getResponseCode();
                con.disconnect();
            } catch (Exception e) {
                plugin.getLogger().warning("Falha ao enviar webhook do Discord.");
            }
        });
    }
}
