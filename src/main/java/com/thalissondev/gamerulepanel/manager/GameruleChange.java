package com.thalissondev.gamerulepanel.manager;

import java.text.SimpleDateFormat;
import java.util.Date;

public class GameruleChange {

    private final String player;
    private final String world;
    private final String rule;
    private final String oldVal;
    private final String newVal;
    private final long timestamp;

    public GameruleChange(String player, String world, String rule, String oldVal, String newVal) {
        this.player    = player;
        this.world     = world;
        this.rule      = rule;
        this.oldVal    = oldVal;
        this.newVal    = newVal;
        this.timestamp = System.currentTimeMillis();
    }

    public String getPlayerName() { return player; }
    public String getWorldName()  { return world; }
    public String getRuleName()   { return rule; }
    public String getOldValue()   { return oldVal; }
    public String getNewValue()   { return newVal; }
    public long   getTimestamp()  { return timestamp; }

    public String getFormattedDate() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date(timestamp));
    }

    // overload that accepts the date pattern from the active language
    public String getFormattedDate(String pattern) {
        try {
            return new SimpleDateFormat(pattern).format(new Date(timestamp));
        } catch (IllegalArgumentException e) {
            return getFormattedDate();
        }
    }
}
