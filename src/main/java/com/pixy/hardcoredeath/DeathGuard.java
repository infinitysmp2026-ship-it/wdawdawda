package com.pixy.hardcoredeath;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Allows one notification per life. Compares the player object by identity:
 * a respawn creates a new ServerPlayer (with the same id), so it counts as a new life.
 */
final class DeathGuard {
    private final Map<UUID, Object> handled = new HashMap<>();

    boolean firstTime(UUID id, Object life) {
        return handled.put(id, life) != life;
    }

    void forget(UUID id) { handled.remove(id); }

    void clear() { handled.clear(); }
}
