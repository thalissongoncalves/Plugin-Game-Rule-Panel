package com.thalissondev.gamerulepanel.manager;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class HistoryManager {

    private final LinkedList<GameruleChange> log = new LinkedList<>();
    private static final int LIMIT = 50;

    public void logChange(String player, String world, String rule, String oldVal, String newVal) {
        log.addFirst(new GameruleChange(player, world, rule, oldVal, newVal));
        if (log.size() > LIMIT) log.removeLast();
    }

    public List<GameruleChange> getRecentChanges() {
        return new ArrayList<>(log);
    }
}
