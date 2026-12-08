package gg.itzkatze.katze.randomizer;

import gg.itzkatze.katze.KatzeGames;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class RandomizerBlacklist {

    private static final String FILE = "data/randomizer-blacklist.yml";

    private RandomizerBlacklist() {}

    static Set<Material> load() {
        File file = new File(KatzeGames.get().getDataDirectory(), FILE);
        if (!file.exists()) KatzeGames.get().saveResource(FILE, false);
        List<String> names;
        try {
            names = YamlConfiguration.loadConfiguration(file).getStringList("blacklist");
        } catch (ClassCastException exception) {
            KatzeGames.get().getLogger().warning("Could not read " + FILE + ": " + exception.getMessage());
            return Set.of();
        }
        Set<Material> blacklist = parse(names);
        List<String> unknown = names.stream().filter(name -> Material.matchMaterial(name) == null).toList();
        if (!unknown.isEmpty()) {
            KatzeGames.get().getLogger().warning("Ignoring unknown items in " + FILE + ": " + String.join(", ", unknown));
        }
        return blacklist;
    }

    static Set<Material> parse(List<String> names) {
        Set<Material> blacklist = new HashSet<>();
        for (String name : names) {
            Material material = Material.matchMaterial(name);
            if (material != null) blacklist.add(material);
        }
        return blacklist;
    }
}
