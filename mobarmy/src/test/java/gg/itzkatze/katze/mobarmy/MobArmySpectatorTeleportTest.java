package gg.itzkatze.katze.mobarmy;

import gg.itzkatze.katze.game.entry.GameEntryPolicy;
import gg.itzkatze.katze.spectator.SpectatorManager;
import gg.itzkatze.katze.spectator.SpectatorReason;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobArmySpectatorTeleportTest {

    @Test void collectionSpectatorsAreTeleportedToTheArenaRoofWhenConfigurationStarts() throws Exception {
        MobArmyGame game = new MobArmy().game;
        game.match = new MobArmyMatch();
        game.match.phase = MobArmyMatch.Phase.CONFIGURATION;
        MobArmyMatch.Side active = side("active");
        MobArmyMatch.Side finished = side("finished");
        finished.finished = true;
        game.match.sides.addAll(List.of(active, finished));

        World collection = world(new NamespacedKey("katzegames", "game"));
        World arenaWorld = world(MobArmyArena.worldKey(0));
        inject(game.arena, "worlds", Map.of(0, arenaWorld));
        inject(game.arena, "surfaces", Map.of(0, List.of()));

        Map<UUID, Location> teleports = new LinkedHashMap<>();
        UUID activeId = UUID.randomUUID();
        UUID sidelessId = UUID.randomUUID();
        UUID markedId = UUID.randomUUID();
        UUID finishedSideId = UUID.randomUUID();
        UUID alreadyWatchingId = UUID.randomUUID();
        active.members.put(activeId, "Active");
        active.members.put(markedId, "Marked");
        finished.members.put(finishedSideId, "FinishedSide");
        SpectatorManager.restore(markedId, SpectatorReason.CHOSEN);
        List<Player> players = List.of(
                player(activeId, collection, teleports),
                player(sidelessId, collection, teleports),
                player(markedId, collection, teleports),
                player(finishedSideId, collection, teleports),
                player(alreadyWatchingId, arenaWorld, teleports));
        Location roof = game.arena.roof(0);
        Object previous = fakeServer(players, collection);
        try {
            game.teleportCollectionSpectators();
        } finally {
            restoreServer(previous);
            SpectatorManager.remove(markedId);
        }

        assertEquals(roof, teleports.get(sidelessId));
        assertEquals(roof, teleports.get(markedId));
        assertEquals(roof, teleports.get(finishedSideId));
        assertFalse(teleports.containsKey(activeId));
        assertFalse(teleports.containsKey(alreadyWatchingId));
    }

    @Test void spectatorsJoiningDuringConfigurationAreTargetedAtTheRoof() throws Exception {
        MobArmy mode = new MobArmy();
        mode.game.match = new MobArmyMatch();
        mode.game.match.phase = MobArmyMatch.Phase.CONFIGURATION;
        mode.game.match.sides.add(side("active"));
        prepareArena(mode.game.arena);

        GameEntryPolicy policy = mode.getEntryPolicy();
        List<Location> targets = policy.spectatorTargets();

        assertEquals(1, targets.size());
        assertEquals(mode.game.arena.roof(0), targets.getFirst());
    }

    @Test void spectatorTargetsOutsideConfigurationKeepExistingBehavior() throws Exception {
        MobArmy mode = new MobArmy();
        mode.game.match = new MobArmyMatch();
        mode.game.match.phase = MobArmyMatch.Phase.COLLECTION;
        mode.game.match.sides.add(side("active"));
        prepareArena(mode.game.arena);

        GameEntryPolicy policy = mode.getEntryPolicy();

        assertTrue(policy.spectatorTargets().isEmpty());
        mode.game.match.phase = MobArmyMatch.Phase.CONFIGURATION;
        inject(mode.game.arena, "surfaces", Map.of());
        assertTrue(policy.spectatorTargets().isEmpty());
    }

    private static MobArmyMatch.Side side(String id) {
        MobArmyMatch.Side side = new MobArmyMatch.Side();
        side.id = id;
        return side;
    }

    private static void prepareArena(MobArmyArena arena) throws Exception {
        inject(arena, "worlds", Map.of(0, world(MobArmyArena.worldKey(0))));
        inject(arena, "surfaces", Map.of(0, List.of()));
    }

    private static World world(NamespacedKey key) {
        return (World) Proxy.newProxyInstance(World.class.getClassLoader(), new Class<?>[]{World.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("getKey")) return key;
                    throw new AssertionError(method.getName());
                });
    }

    private static Player player(UUID uuid, World world, Map<UUID, Location> teleports) {
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getUniqueId" -> uuid;
                    case "getWorld" -> world;
                    case "teleport" -> {
                        teleports.put(uuid, (Location) arguments[0]);
                        yield true;
                    }
                    default -> throw new AssertionError(method.getName());
                });
    }

    @SuppressWarnings("unchecked")
    private static <V> void inject(Object target, String name, Map<Integer, V> value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        Map<Integer, V> map = (Map<Integer, V>) field.get(target);
        map.clear();
        map.putAll(value);
    }

    private static Object fakeServer(List<Player> players, World collection) throws Exception {
        Field field = Bukkit.class.getDeclaredField("server");
        field.setAccessible(true);
        Object previous = field.get(null);
        Server server = (Server) Proxy.newProxyInstance(Server.class.getClassLoader(), new Class<?>[]{Server.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getOnlinePlayers" -> players;
                    case "getWorld" -> collection;
                    default -> throw new AssertionError(method.getName());
                });
        field.set(null, server);
        return previous;
    }

    private static void restoreServer(Object previous) throws Exception {
        Field field = Bukkit.class.getDeclaredField("server");
        field.setAccessible(true);
        field.set(null, previous);
    }
}