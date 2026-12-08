package gg.itzkatze.katze.player.data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class PlayerProfileCosmeticsPersistenceTest {

    @TempDir
    Path directory;

    @Test
    void legacyCosmeticsJsonLoadsUnchanged() throws IOException {
        UUID id = UUID.randomUUID();
        PlayerDataStore data = storeWithLegacyCosmetics(id);

        PlayerProfile profile = data.find(id);

        assertNotNull(profile);
        assertEquals(42, profile.cosmetics().get("points").getAsInt());
        assertEquals(100, profile.cosmetics().get("earned").getAsInt());
        assertEquals(7, profile.cosmetics().get("best").getAsInt());
        assertEquals(1, profile.cosmetics().get("owned").getAsJsonArray().size());
        assertEquals(3, profile.cosmetics().get("caseCount").getAsInt());
    }

    @Test
    void transactionRollbackPreservesCosmetics() throws IOException {
        UUID id = UUID.randomUUID();
        PlayerDataStore data = storeWithLegacyCosmetics(id);

        assertThrows(IllegalStateException.class,
                () -> data.transaction(id, () -> {
                    throw new IllegalStateException("boom");
                }));

        PlayerProfile profile = data.find(id);

        assertNotNull(profile);
        assertEquals(42, profile.cosmetics().get("points").getAsInt());
        assertEquals(1, profile.cosmetics().get("owned").getAsJsonArray().size());
    }

    private PlayerDataStore storeWithLegacyCosmetics(UUID id) throws IOException {
        Path file = directory.resolve("players.json");
        Files.writeString(file, """
                {"version": 4, "players": {"%s": {"name": "legacy", "xp": 0, "customAchievementNames": false, \
                "achievements": {}, \
                "cosmetics": {"points": 42, "earned": 100, "best": 7, "casesOpened": 2, "duplicateStreak": 1, \
                "caseCount": 3, "owned": ["a"], "equipped": [], "randomCategories": [], "randomPerJumpCategories": []}}}}
                """.formatted(id));
        return new PlayerDataStore(file, (task, ticks) -> {});
    }
}