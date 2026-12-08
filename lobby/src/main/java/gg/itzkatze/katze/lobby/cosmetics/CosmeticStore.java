package gg.itzkatze.katze.lobby.cosmetics;

import gg.itzkatze.katze.lobby.leaderbord.LeaderboardMetric;
import gg.itzkatze.katze.player.data.PlayerDataStore;
import gg.itzkatze.katze.player.data.PlayerProfile;
import com.google.gson.Gson;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class CosmeticStore {

    private static final Logger logger = LoggerFactory.getLogger("KatzeGames/" + CosmeticStore.class.getSimpleName());
    private static final Gson GSON = new Gson();
    private static final int SHORT_ID_LENGTH = 8;

    private static @Nullable CosmeticStore installed;

    private final PlayerDataStore data;
    private final CosmeticCatalog catalog;
    private final Clock clock;
    private final List<Consumer<UUID>> balanceListeners = new ArrayList<>();

    public CosmeticStore(@NotNull PlayerDataStore data, @NotNull CosmeticCatalog catalog) {
        this(data, catalog, Clock.systemDefaultZone());
    }

    public CosmeticStore(@NotNull PlayerDataStore data, @NotNull CosmeticCatalog catalog, @NotNull Clock clock) {
        this.data = data;
        this.catalog = catalog;
        this.clock = clock;
        data.profiles().values().forEach(profile -> {
            CosmeticProfile parsed = parse(profile);
            parsed.normalize(catalog);
            serialize(profile, parsed);
        });
    }

    public static @NotNull CosmeticStore get() {
        if (installed == null) {
            throw new IllegalStateException("The cosmetic store has not been loaded");
        }
        return installed;
    }

    public static void install(@Nullable CosmeticStore store) {
        installed = store;
    }

    public static void load() {
        install(new CosmeticStore(PlayerDataStore.get(), CosmeticCatalog.standard()));
    }

    public static @NotNull CosmeticProfile parse(@NotNull PlayerProfile profile) {
        CosmeticProfile parsed = GSON.fromJson(profile.cosmetics(), CosmeticProfile.class);
        return parsed == null ? new CosmeticProfile() : parsed;
    }

    public static void serialize(@NotNull PlayerProfile profile, @NotNull CosmeticProfile cosmetics) {
        profile.setCosmetics(GSON.toJsonTree(cosmetics).getAsJsonObject());
    }

    public @NotNull CosmeticCatalog catalog() {
        return catalog;
    }

    public @NotNull LocalDate today() {
        return LocalDate.now(clock);
    }

    public int points(@NotNull UUID player) {
        CosmeticProfile profile = cosmetics(player);
        return profile == null ? 0 : profile.getPoints();
    }

    public int earned(@NotNull UUID player) {
        CosmeticProfile profile = cosmetics(player);
        return profile == null ? 0 : profile.getEarned();
    }

    public int best(@NotNull UUID player) {
        CosmeticProfile profile = cosmetics(player);
        return profile == null ? 0 : profile.getBest();
    }

    public int casesOpened(@NotNull UUID player) {
        CosmeticProfile profile = cosmetics(player);
        return profile == null ? 0 : profile.getCasesOpened();
    }

    public int duplicateStreak(@NotNull UUID player) {
        CosmeticProfile profile = cosmetics(player);
        return profile == null ? 0 : profile.getDuplicateStreak();
    }

    public int caseCount(@NotNull UUID player) {
        CosmeticProfile profile = cosmetics(player);
        return profile == null ? 1 : profile.getCaseCount();
    }

    public boolean owns(@NotNull UUID player, @NotNull Cosmetic cosmetic) {
        CosmeticProfile profile = cosmetics(player);
        return profile != null && profile.owns(cosmetic.id());
    }

    public @NotNull Optional<Cosmetic> equipped(@NotNull UUID player, @NotNull CosmeticCategory category) {
        CosmeticProfile profile = cosmetics(player);
        return profile == null ? Optional.empty() : profile.equipped(category, catalog);
    }

    public boolean isRandom(@NotNull UUID player, @NotNull CosmeticCategory category) {
        CosmeticProfile profile = cosmetics(player);
        return profile != null && profile.isRandom(category);
    }

    public void equipRandom(@NotNull Player player, @NotNull CosmeticCategory category) {
        PlayerProfile stored = data.profile(player.getUniqueId(), player.getName());
        CosmeticProfile parsed = parse(stored);
        parsed.equipRandom(category, catalog);
        serialize(stored, parsed);
        data.markDirty();
    }

    public boolean isRandomPerJump(@NotNull UUID player, @NotNull CosmeticCategory category) {
        CosmeticProfile profile = cosmetics(player);
        return profile != null && profile.isRandomPerJump(category);
    }

    public @NotNull Optional<Cosmetic> selectForRun(@NotNull UUID player, @NotNull CosmeticCategory category) {
        return selectForRun(player, category, cosmetic -> true);
    }

    public @NotNull Optional<Cosmetic> selectForRun(@NotNull UUID player, @NotNull CosmeticCategory category,
                                                 @NotNull Predicate<Cosmetic> eligible) {
        if (!isRandom(player, category)) return equipped(player, category).filter(eligible);

        List<Cosmetic> unlocked = catalog.in(category).stream().filter(cosmetic -> owns(player, cosmetic)).filter(eligible).toList();
        return unlocked.isEmpty() ? Optional.empty()
                : Optional.of(unlocked.get(ThreadLocalRandom.current().nextInt(unlocked.size())));
    }

    public @NotNull Optional<BlockCosmetic> equippedBlock(@NotNull UUID player) {
        return equipped(player, CosmeticCategory.BLOCK).filter(BlockCosmetic.class::isInstance).map(BlockCosmetic.class::cast);
    }

    public @NotNull Optional<SoundCosmetic> equippedSound(@NotNull UUID player) {
        return equipped(player, CosmeticCategory.SOUND).filter(SoundCosmetic.class::isInstance).map(SoundCosmetic.class::cast);
    }

    public @NotNull Optional<MusicCosmetic> equippedMusic(@NotNull UUID player) {
        return equipped(player, CosmeticCategory.MUSIC).filter(MusicCosmetic.class::isInstance).map(MusicCosmetic.class::cast);
    }

    public @NotNull List<Standing> top(@NotNull LeaderboardMetric metric, int limit) {
        return data.profiles().entrySet().stream()
                .filter(entry -> metric.qualifies(entry.getValue()))
                .sorted(boardOrder(metric))
                .limit(Math.max(limit, 0))
                .map(entry -> new Standing(displayName(entry), metric.read(entry.getValue())))
                .toList();
    }

    public @NotNull OptionalInt rank(@NotNull LeaderboardMetric metric, @NotNull UUID player) {
        PlayerProfile profile = data.find(player);
        if (profile == null || !metric.qualifies(profile)) return OptionalInt.empty();

        Map.Entry<UUID, PlayerProfile> own = Map.entry(player, profile);
        Comparator<Map.Entry<UUID, PlayerProfile>> order = boardOrder(metric);
        long ahead = data.profiles().entrySet().stream()
                .filter(entry -> metric.qualifies(entry.getValue()) && order.compare(entry, own) < 0)
                .count();
        return OptionalInt.of((int) ahead + 1);
    }

    public void recordLanding(@NotNull Player player, int runScore) {
        recordLanding(player, runScore, 1);
    }

    public void recordLanding(@NotNull Player player, int runScore, int pointsToGain) {
        PlayerProfile stored = data.profile(player.getUniqueId(), player.getName());
        CosmeticProfile parsed = parse(stored);
        int before = parsed.getPoints();
        parsed.recordLanding(runScore, pointsToGain);
        serialize(stored, parsed);
        data.markDirty();

        if (parsed.getPoints() != before) {
            notifyBalance(player.getUniqueId());
        }
    }

    public boolean openCases(@NotNull Player player, int price, int count) {
        PlayerProfile stored = data.find(player.getUniqueId());
        if (stored == null) return false;

        CosmeticProfile parsed = parse(stored);
        int before = parsed.getPoints();
        if (!parsed.openCases(price, count)) return false;

        serialize(stored, parsed);
        changed(player, parsed, before);
        return true;
    }

    public void rememberCaseCount(@NotNull Player player, int count) {
        PlayerProfile stored = data.profile(player.getUniqueId(), player.getName());
        CosmeticProfile parsed = parse(stored);
        parsed.rememberCaseCount(count);
        serialize(stored, parsed);
        data.markDirty();
    }

    public void addPoints(@NotNull Player player, int amount) {
        if (amount <= 0) return;

        PlayerProfile stored = data.profile(player.getUniqueId(), player.getName());
        CosmeticProfile parsed = parse(stored);
        int before = parsed.getPoints();
        parsed.addPoints(amount);
        serialize(stored, parsed);
        changed(player, parsed, before);
    }

    public boolean winCosmetic(@NotNull Player player, @NotNull Cosmetic cosmetic, int refund) {
        PlayerProfile stored = data.profile(player.getUniqueId(), player.getName());
        CosmeticProfile parsed = parse(stored);
        int before = parsed.getPoints();
        boolean won = parsed.winCosmetic(cosmetic, refund);
        serialize(stored, parsed);
        changed(player, parsed, before);
        return won;
    }

    public int addEventPoints(@NotNull Player player, int amount) {
        PlayerProfile stored = data.profile(player.getUniqueId(), player.getName());
        CosmeticProfile parsed = parse(stored);
        int before = parsed.getPoints();
        int applied = parsed.addEventPoints(amount);
        serialize(stored, parsed);
        changed(player, parsed, before);
        return applied;
    }

    public boolean equip(@NotNull Player player, @NotNull Cosmetic cosmetic) {
        PlayerProfile stored = data.find(player.getUniqueId());
        if (stored == null) return false;

        CosmeticProfile parsed = parse(stored);
        if (!parsed.equip(cosmetic, catalog)) return false;

        serialize(stored, parsed);
        data.profile(player.getUniqueId(), player.getName());
        data.markDirty();
        return true;
    }

    public void unequip(@NotNull Player player, @NotNull CosmeticCategory category) {
        PlayerProfile stored = data.find(player.getUniqueId());
        if (stored == null) return;

        CosmeticProfile parsed = parse(stored);
        if (parsed.equipped(category, catalog).isEmpty() && !parsed.isRandom(category)) return;

        parsed.unequip(category, catalog);
        serialize(stored, parsed);
        data.profile(player.getUniqueId(), player.getName());
        data.markDirty();
    }

    public void addBalanceListener(@NotNull Consumer<UUID> listener) {
        balanceListeners.add(listener);
    }

    private @Nullable CosmeticProfile cosmetics(@NotNull UUID player) {
        PlayerProfile profile = data.find(player);
        return profile == null ? null : parse(profile);
    }

    private static @NotNull Comparator<Map.Entry<UUID, PlayerProfile>> boardOrder(@NotNull LeaderboardMetric metric) {
        return Comparator.<Map.Entry<UUID, PlayerProfile>>comparingInt(entry -> metric.read(entry.getValue())).reversed()
                .thenComparing(Comparator.<Map.Entry<UUID, PlayerProfile>>comparingInt(e -> metric.tieBreak(e.getValue())).reversed())
                .thenComparing(CosmeticStore::displayName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Map.Entry::getKey);
    }

    private static @NotNull String displayName(@NotNull Map.Entry<UUID, PlayerProfile> entry) {
        String name = entry.getValue().name();
        return name == null || name.isBlank() ? entry.getKey().toString().substring(0, SHORT_ID_LENGTH) : name;
    }

    private void changed(@NotNull Player player, @NotNull CosmeticProfile profile, int pointsBefore) {
        data.profile(player.getUniqueId(), player.getName());
        data.markDirty();
        if (profile.getPoints() != pointsBefore) {
            notifyBalance(player.getUniqueId());
        }
    }

    private void notifyBalance(@NotNull UUID player) {
        for (Consumer<UUID> listener : List.copyOf(balanceListeners)) {
            try {
                listener.accept(player);
            } catch (RuntimeException e) {
                logger.error("A cosmetic balance listener failed", e);
            }
        }
    }
}
