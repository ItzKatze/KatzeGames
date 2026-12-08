package gg.itzkatze.katze.lobbyservice;

import gg.itzkatze.katze.player.KatzePlayer;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LobbyService {

    public interface Handler {
        void ensureLobby();
        @Nullable Location getSpawn();
        boolean isActive();
        void onPlayerJoin(@NotNull KatzePlayer player);
        void onGameStart();
    }

    private static @Nullable Handler handler;

    private LobbyService() {
    }

    public static void install(@Nullable Handler handler) {
        LobbyService.handler = handler;
    }

    public static void ensureLobby() {
        require().ensureLobby();
    }

    public static @Nullable Location getSpawn() {
        return require().getSpawn();
    }

    public static boolean isActive() {
        return require().isActive();
    }

    public static void onPlayerJoin(@NotNull KatzePlayer player) {
        require().onPlayerJoin(player);
    }

    public static void onGameStart() {
        require().onGameStart();
    }

    private static @NotNull Handler require() {
        if (handler == null) {
            throw new IllegalStateException("The lobby bootstrap has not been installed");
        }
        return handler;
    }
}