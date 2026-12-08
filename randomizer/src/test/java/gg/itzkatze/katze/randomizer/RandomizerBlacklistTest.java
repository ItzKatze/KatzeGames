package gg.itzkatze.katze.randomizer;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomizerBlacklistTest {

    @Test void parseKeepsKnownMaterialsAndIgnoresUnknownNames() {
        Set<Material> blacklist = RandomizerBlacklist.parse(
                List.of("ENCHANTED_GOLDEN_APPLE", "totem_of_undying", "NOT_A_REAL_ITEM"));
        assertEquals(Set.of(Material.ENCHANTED_GOLDEN_APPLE, Material.TOTEM_OF_UNDYING), blacklist);
    }

    @Test void parseTreatsAMissingBlacklistAsEmpty() {
        assertTrue(RandomizerBlacklist.parse(List.of()).isEmpty());
    }
}
