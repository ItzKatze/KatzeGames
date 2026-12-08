package gg.itzkatze.katze.lobbyservice;

import gg.itzkatze.katze.player.KatzePlayer;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LobbyServiceTest {

    private static final class RecordingHandler implements LobbyService.Handler {
        final List<String> calls = new ArrayList<>();
        @Override public void ensureLobby() { calls.add("ensureLobby"); }
        @Override public Location getSpawn() { calls.add("getSpawn"); return null; }
        @Override public boolean isActive() { calls.add("isActive"); return true; }
        @Override public void onPlayerJoin(KatzePlayer player) { calls.add("onPlayerJoin"); }
        @Override public void onGameStart() { calls.add("onGameStart"); }
    }

    @AfterEach void uninstall() { LobbyService.install(null); }

    @Test void facadeFailsFastWithoutHandler() {
        assertThrows(IllegalStateException.class, LobbyService::ensureLobby);
        assertThrows(IllegalStateException.class, LobbyService::isActive);
    }

    @Test void facadeDelegatesToInstalledHandler() {
        RecordingHandler handler = new RecordingHandler();
        LobbyService.install(handler);
        LobbyService.ensureLobby();
        assertTrue(LobbyService.isActive());
        assertNull(LobbyService.getSpawn());
        LobbyService.onPlayerJoin(null);
        LobbyService.onGameStart();
        assertEquals(List.of("ensureLobby", "isActive", "getSpawn", "onPlayerJoin", "onGameStart"), handler.calls);
    }
}