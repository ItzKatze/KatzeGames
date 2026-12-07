package gg.itzkatze.katze.randomizer;

import gg.itzkatze.katze.util.WorldStorage;

import java.util.UUID;

final class RandomizerHistory {

    static final String FILE_NAME = "randomizer_history.json";

    private RandomizerHistory() {}

    static boolean hasMappings(RandomizerMappings.SaveData data) {
        return !data.itemMappings.isEmpty() || !data.scopedMappings.isEmpty();
    }

    static void archive(UUID roundId, RandomizerMappings.SaveData mappings) {
        WorldStorage.save(FILE_NAME, new Archive(roundId, System.currentTimeMillis(), mappings));
    }

    record Archive(UUID roundId, long archivedAt, RandomizerMappings.SaveData mappings) {}
}