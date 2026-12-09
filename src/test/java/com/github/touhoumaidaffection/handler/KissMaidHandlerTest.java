package com.github.touhoumaidaffection.handler;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KissMaidHandlerTest {

    @Test
    void retainsNewCooldownAfterServerTickRollback() {
        KissMaidHandler.SessionState state = new KissMaidHandler.SessionState();
        UUID playerId = UUID.randomUUID();
        UUID maidId = UUID.randomUUID();

        assertTrue(state.tryConsumeCooldown(playerId, maidId, 100L, 20L, false));
        assertFalse(state.tryConsumeCooldown(playerId, maidId, 110L, 20L, false));

        // Server tick rollback resets stale state and records the new kiss tick
        assertTrue(state.tryConsumeCooldown(playerId, maidId, 10L, 20L, false));
        assertFalse(state.tryConsumeCooldown(playerId, maidId, 11L, 20L, false));
        assertFalse(state.tryConsumeCooldown(playerId, maidId, 29L, 20L, false));
        assertTrue(state.tryConsumeCooldown(playerId, maidId, 30L, 20L, false));
    }

    @Test
    void rollbackClearsStaleCooldownsForOtherMaidsOfSamePlayer() {
        KissMaidHandler.SessionState state = new KissMaidHandler.SessionState();
        UUID playerId = UUID.randomUUID();
        UUID maidA = UUID.randomUUID();
        UUID maidB = UUID.randomUUID();

        assertTrue(state.tryConsumeCooldown(playerId, maidA, 100L, 50L, false));
        assertTrue(state.tryConsumeCooldown(playerId, maidB, 100L, 50L, false));

        assertTrue(state.tryConsumeCooldown(playerId, maidA, 20L, 50L, false));
        assertTrue(state.tryConsumeCooldown(playerId, maidB, 25L, 50L, false));
        assertFalse(state.tryConsumeCooldown(playerId, maidB, 30L, 50L, false));
    }

    @Test
    void buffTimestampWindowDropsFutureTicksAfterRollback() {
        KissMaidHandler.SessionState state = new KissMaidHandler.SessionState();
        UUID playerId = UUID.randomUUID();

        assertFalse(state.recordBuffKiss(playerId, 1000L, 2, 100L));
        assertFalse(state.recordBuffKiss(playerId, 10L, 2, 100L));
        assertTrue(state.recordBuffKiss(playerId, 20L, 2, 100L));
    }

    @Test
    void removingPlayerClearsCooldownAndBuffState() {
        KissMaidHandler.SessionState state = new KissMaidHandler.SessionState();
        UUID playerId = UUID.randomUUID();
        UUID maidId = UUID.randomUUID();

        assertTrue(state.tryConsumeCooldown(playerId, maidId, 100L, 20L, false));
        assertFalse(state.recordBuffKiss(playerId, 100L, 2, 100L));
        assertFalse(state.isEmpty());

        state.removePlayer(playerId);
        assertTrue(state.isEmpty());
        assertTrue(state.tryConsumeCooldown(playerId, maidId, 105L, 20L, false));
    }
}
