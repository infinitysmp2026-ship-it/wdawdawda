package com.pixy.hardcoredeath;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/** Tick-based queue that keeps insertion order. Server thread only. */
final class DelayQueue {
    private static final class Entry {
        final UUID owner;
        final Runnable action;
        int ticks;

        Entry(UUID owner, int ticks, Runnable action) {
            this.owner = owner;
            this.ticks = ticks;
            this.action = action;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    void add(UUID owner, int delayTicks, Runnable action) {
        if (delayTicks <= 0) {
            action.run();
        } else {
            entries.add(new Entry(owner, delayTicks, action));
        }
    }

    void tick() {
        for (Iterator<Entry> it = entries.iterator(); it.hasNext(); ) {
            Entry e = it.next();
            if (--e.ticks <= 0) {
                it.remove();
                e.action.run();
            }
        }
    }

    void cancel(UUID owner) { entries.removeIf(e -> e.owner.equals(owner)); }

    void clear() { entries.clear(); }
}
