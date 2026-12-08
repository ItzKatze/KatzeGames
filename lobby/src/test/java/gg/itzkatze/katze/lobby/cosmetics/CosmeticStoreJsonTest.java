package gg.itzkatze.katze.lobby.cosmetics;

import gg.itzkatze.katze.player.data.PlayerDataStore;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CosmeticStoreJsonTest {

    @TempDir
    Path directory;

    @Test
    void parseSerializeRoundTrip() {
        PlayerDataStore data = store();
        UUID id = UUID.randomUUID();
        CosmeticProfile parsed = new CosmeticProfile();
        parsed.addPoints(25);

        CosmeticStore.serialize(data.profile(id, "steve"), parsed);

        assertEquals(25, CosmeticStore.parse(data.find(id)).getPoints());
    }

    @Test
    void mutatorsWriteBack() {
        PlayerDataStore data = store();
        UUID id = UUID.randomUUID();
        CosmeticStore store = new CosmeticStore(data, CosmeticCatalog.of(List.of()));

        store.addPoints(player(id, "steve"), 10);

        assertEquals(10, CosmeticStore.parse(data.find(id)).getPoints());
        assertEquals(10, store.points(id));
    }

    @Test
    void mutatorsSurviveFlushRoundTrip() {
        Path file = directory.resolve("players.json");
        PlayerDataStore data = new PlayerDataStore(file, (task, ticks) -> {});
        UUID id = UUID.randomUUID();
        new CosmeticStore(data, CosmeticCatalog.of(List.of())).addPoints(player(id, "steve"), 10);

        data.flush();
        PlayerDataStore reloaded = new PlayerDataStore(file, (task, ticks) -> {});

        assertEquals(10, new CosmeticStore(reloaded, CosmeticCatalog.of(List.of())).points(id));
    }

    private PlayerDataStore store() {
        return new PlayerDataStore(directory.resolve("players.json"), (task, ticks) -> {});
    }

    private static Player player(UUID id, String name) {
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class},
                (instance, method, args) -> switch (method.getName()) {
                    case "getUniqueId" -> id;
                    case "getName" -> name;
                    default -> throw new AssertionError(method.getName());
                });
    }
}