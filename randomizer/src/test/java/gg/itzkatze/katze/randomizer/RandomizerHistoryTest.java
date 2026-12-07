package gg.itzkatze.katze.randomizer;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RandomizerHistoryTest {

    @Test void emptyMappingsAreNotArchived() {
        assertFalse(RandomizerHistory.hasMappings(new RandomizerMappings.SaveData()));
    }

    @Test void sharedMappingsAreArchived() {
        RandomizerMappings.SaveData data = new RandomizerMappings.SaveData();
        data.itemMappings.put("COAL", "DIAMOND");

        assertTrue(RandomizerHistory.hasMappings(data));
    }

    @Test void scopedMappingsAreArchived() {
        RandomizerMappings.SaveData data = new RandomizerMappings.SaveData();
        data.scopedMappings.put("team:1", Map.of("COAL", "DIAMOND"));

        assertTrue(RandomizerHistory.hasMappings(data));
    }
}