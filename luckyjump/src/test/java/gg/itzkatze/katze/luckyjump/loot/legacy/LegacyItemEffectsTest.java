package gg.itzkatze.katze.luckyjump.loot.legacy;

import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyItemEffectsTest {
    @TempDir Path data;

    @Test
    void importsVanillaAndSupportedPotionCoreEffectsAndReportsUnknownOnes() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Path inventory = folder.resolve("in_inventory.txt");
        Files.writeString(inventory, """
                loorplusplus:blue_orb_____-1_____{}_____1_____2_____0_____1.0_____none
                lootplusplus:rainbow_orb_____-1_____{}_____potioncore:flight_____10_____5_____5.0_____none
                lootplusplus:unknown_orb_____-1_____{}_____potioncore:unknown_____10_____1_____1.0_____none
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        var owned = definitions.inventory();
        assertEquals("minecraft:speed", owned.get("lootplusplus:blue_orb").getFirst().id());
        assertEquals("potioncore:flight", owned.get("lootplusplus:rainbow_orb").getFirst().id());
        assertEquals(1d, owned.get("lootplusplus:rainbow_orb").getFirst().chance());
        assertEquals(List.of("Unsupported legacy item effect potioncore:unknown"), definitions.diagnostics());

        Files.writeString(inventory, "");
        var changed = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertNotEquals(definitions.fingerprint(), changed.fingerprint());
        assertTrue(changed.inventory().isEmpty());
    }

    @Test
    void acceptsExtendedPotionCoreEffectVocabulary() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("in_inventory.txt"), """
                lootplusplus:climb_orb_____-1_____{}_____potioncore:climb_____10_____1_____1.0_____none
                lootplusplus:climbing_orb_____-1_____{}_____potioncore:climbing_____10_____1_____1.0_____none
                lootplusplus:soildcore_orb_____-1_____{}_____potioncore:soildcore_____10_____1_____1.0_____none
                lootplusplus:ironskin_orb_____-1_____{}_____potioncore:ironskin_____10_____1_____1.0_____none
                lootplusplus:diamondskin_orb_____-1_____{}_____potioncore:diamondskin_____10_____1_____1.0_____none
                lootplusplus:repair_orb_____-1_____{}_____potioncore:repair_____10_____1_____1.0_____none
                lootplusplus:repairing_orb_____-1_____{}_____potioncore:repairing_____10_____1_____1.0_____none
                lootplusplus:magicshield_orb_____-1_____{}_____potioncore:magicshield_____10_____1_____1.0_____none
                lootplusplus:teleportsurface_orb_____-1_____{}_____potioncore:teleportsurface_____10_____1_____1.0_____none
                lootplusplus:teleportspawn_orb_____-1_____{}_____potioncore:teleportspawn_____10_____1_____1.0_____none
                lootplusplus:dispel_orb_____-1_____{}_____potioncore:dispel_____10_____1_____1.0_____none
                lootplusplus:lightning_orb_____-1_____{}_____potioncore:lightning_____10_____1_____1.0_____none
                lootplusplus:trueshot_orb_____-1_____{}_____potioncore:trueshot_____10_____1_____1.0_____none
                lootplusplus:archery_orb_____-1_____{}_____potioncore:archery_____10_____1_____1.0_____none
                lootplusplus:klutz_orb_____-1_____{}_____potioncore:klutz_____10_____1_____1.0_____none
                lootplusplus:bless_orb_____-1_____{}_____potioncore:bless_____10_____1_____1.0_____none
                lootplusplus:curse_orb_____-1_____{}_____potioncore:curse_____10_____1_____1.0_____none
                lootplusplus:chance_orb_____-1_____{}_____potioncore:chance_____10_____1_____1.0_____none
                lootplusplus:invert_orb_____-1_____{}_____potioncore:invert_____10_____1_____1.0_____none
                lootplusplus:explode_orb_____-1_____{}_____potioncore:explode_____10_____1_____1.0_____none
                lootplusplus:weight_orb_____-1_____{}_____potioncore:weight_____10_____1_____1.0_____none
                lootplusplus:levitate_orb_____-1_____{}_____potioncore:levitate_____10_____1_____1.0_____none
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertTrue(definitions.diagnostics().isEmpty());
        assertEquals(22, definitions.inventory().size());
    }

    @Test
    void importsSelectorRadiusVariantsAndTrailingFlags() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("command_wearing_armour.txt"), """
                lootplusplus:plural_dream_boots_____-1_____{}_____1.0_____effect @e[rm=2,r=10] potioncore:levitate 120 5
                lootplusplus:archer_helm_____-1_____{}_____1.0_____effect @p[r=0] potioncore:archery 1 1 true
                lootplusplus:blaster_____-1_____{}_____1.0_____effect @e[r=3] potioncore:explode 10 10 10
                lootplusplus:trap_____-1_____{}_____1.0_____kill @e[rm=1,r=4]
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertTrue(definitions.diagnostics().isEmpty());
        var worn = definitions.worn();
        assertEquals(4, worn.size());
        var levitate = worn.get("lootplusplus:plural_dream_boots").getFirst();
        assertEquals("potioncore:levitate", levitate.effect().id());
        assertEquals(10, levitate.radius());
        assertEquals(2, levitate.minimum());
        assertEquals(0, worn.get("lootplusplus:archer_helm").getFirst().radius());
        assertEquals(3, worn.get("lootplusplus:blaster").getFirst().radius());
        var trap = worn.get("lootplusplus:trap").getFirst();
        assertTrue(trap.kill());
        assertEquals(4, trap.radius());
        assertEquals(1, trap.minimum());
    }

    @Test
    void onlyAcceptsRecognizedProjectileActions() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_additions"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("thrown.txt"), """
                lightning_____Lightning_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-summon LightningBolt%%%%%c-1-summon LightningBolt
                kick_____Kick_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-kick @p[r=5]
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertEquals(1, definitions.projectiles().get("lootplusplus:lightning").size());
        assertEquals(List.of("Unsupported legacy projectile action for lootplusplus:kick"), definitions.diagnostics());
    }

    @Test
    void importsParameterizedKillAndSummonProjectileActions() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_additions"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("thrown.txt"), """
                mars_gaz_____Mars Gaz_____true_____0.0_____1.0_____0.05_____0.0_____1.0_____c-1-kill @e[r=1]
                galaxy.dynamite_____dynamite_____false_____0.0_____1.0_____0.05_____0.0_____1.0_____c-1-summon PrimedTnt
                galaxy.galaxy_gaz_____galaxy gaz_____true_____0.0_____1.0_____0.05_____0.0_____1.0_____c-1-kill @e[r=10]%%%%%c-1-summon Silverfish
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertEquals(List.of(), definitions.diagnostics());

        var gas = definitions.projectiles().get("lootplusplus:mars_gaz").getFirst();
        assertEquals(LegacyItemEffects.Kind.DEATH, gas.kind());
        assertEquals(1, gas.power());
        assertEquals(10, definitions.projectiles().get("lootplusplus:galaxy.galaxy_gaz").getFirst().power());

        var dynamite = definitions.projectiles().get("lootplusplus:galaxy.dynamite").getFirst();
        assertEquals(LegacyItemEffects.Kind.SUMMON, dynamite.kind());
        assertNotNull(EntityType.valueOf(dynamite.entity()));
        assertEquals(List.of(EntityType.SILVERFISH.name()), definitions.projectiles().get("lootplusplus:galaxy.galaxy_gaz").stream()
                .filter(impact -> impact.kind() == LegacyItemEffects.Kind.SUMMON)
                .map(LegacyItemEffects.Impact::entity).toList());
    }

    @Test
    void importsPlainHeldAndRightClickEffectTables() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("held.txt"), """
                lootplusplus:ultimate_plural_sword_____-1_____{}_____5_____10_____1_____1.0_____none
                lootplusplus:ultimate_plural_sword_____-1_____{}_____1_____8_____1_____1.0_____none
                """);
        Files.writeString(folder.resolve("right_click.txt"), """
                lootplusplus:ultimate_plural_sword_____-1_____{}_____22_____10_____1_____1.0_____none
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertTrue(definitions.diagnostics().isEmpty());
        assertEquals(2, definitions.pulses().get("lootplusplus:ultimate_plural_sword").size());
        assertEquals(1, definitions.taps().get("lootplusplus:ultimate_plural_sword").size());
    }

    @Test
    void resolvesBareAndNumericEffectIdsThroughTheVanillaVocabulary() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("in_inventory.txt"), """
                lootplusplus:speed_orb_____-1_____{}_____speed_____10_____1_____1.0_____none
                lootplusplus:poison_orb_____-1_____{}_____19_____10_____1_____1.0_____none
                lootplusplus:health_orb_____-1_____{}_____health_____10_____1_____1.0_____none
                lootplusplus:unknown_number_orb_____-1_____{}_____99_____10_____1_____1.0_____none
                lootplusplus:namespaced_health_orb_____-1_____{}_____minecraft:health_____10_____1_____1.0_____none
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertEquals("minecraft:speed", definitions.inventory().get("lootplusplus:speed_orb").getFirst().id());
        assertEquals("minecraft:poison", definitions.inventory().get("lootplusplus:poison_orb").getFirst().id());
        assertEquals(2, definitions.inventory().size());
        assertEquals(List.of("Unsupported legacy item effect health", "Unsupported legacy item effect 99",
                "Unsupported legacy item effect minecraft:health"), definitions.diagnostics());
    }

    @Test
    void clampsFractionalAndOversizedEffectMagnitudes() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("in_inventory.txt"), """
                lootplusplus:fraction_orb_____-1_____{}_____minecraft:speed_____2.9_____0.5_____1.0_____none
                lootplusplus:overflow_orb_____-1_____{}_____minecraft:slowness_____999999_____300_____1.0_____none
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertTrue(definitions.diagnostics().isEmpty());
        var fraction = definitions.inventory().get("lootplusplus:fraction_orb").getFirst();
        assertEquals(2, fraction.duration());
        assertEquals(0, fraction.amplifier());
        var overflow = definitions.inventory().get("lootplusplus:overflow_orb").getFirst();
        assertEquals(120_000, overflow.duration());
        assertEquals(255, overflow.amplifier());
    }

    @Test
    void acceptsBracketlessAndAllPlayerSelectorsInAreaCommands() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("command_wearing_armour.txt"), """
                lootplusplus:bracketless_____-1_____{}_____1.0_____effect @e potioncore:dispel 1 1
                lootplusplus:all_players_____-1_____{}_____1.0_____effect @a[r=5] potioncore:flight 2 3
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertTrue(definitions.diagnostics().isEmpty());
        var worn = definitions.worn();
        var bracketless = worn.get("lootplusplus:bracketless").getFirst();
        assertEquals("potioncore:dispel", bracketless.effect().id());
        assertEquals(20, bracketless.effect().duration());
        assertEquals(1, bracketless.effect().amplifier());
        assertEquals(0, bracketless.radius());
        var allPlayers = worn.get("lootplusplus:all_players").getFirst();
        assertEquals("potioncore:flight", allPlayers.effect().id());
        assertEquals(40, allPlayers.effect().duration());
        assertEquals(3, allPlayers.effect().amplifier());
        assertEquals(5, allPlayers.radius());
    }

    @Test
    void importsLegacyEntitySpawnsAndFireballImpacts() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_additions"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("thrown.txt"), """
                magic_bomb_____Magic Bomb_____true_____1.0_____2_____0_____0.0_____1.0_____e-Fireball-0-{ExplosionPower:100,direction:[0.0,-1.0,0.0]}
                small_ball_____Small Ball_____true_____1.0_____2_____0_____0.0_____1.0_____e-Fireball-1-{ExplosionPower:3}
                throwing_star_____Throwing Star_____true_____1.0_____2_____0_____0.0_____1.0_____e-Chicken-1-{Age:-24000}
                sky_rocket_____Sky Rocket_____true_____1.0_____2_____0_____0.0_____1.0_____e-FireworksRocketEntity-1-{FireworksItem:{id:401}}
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertTrue(definitions.diagnostics().isEmpty(), definitions.diagnostics().toString());
        var bomb = definitions.projectiles().get("lootplusplus:magic_bomb").getFirst();
        assertEquals(LegacyItemEffects.Kind.FIREBALL, bomb.kind());
        assertEquals(8, bomb.power());
        assertEquals(3, definitions.projectiles().get("lootplusplus:small_ball").getFirst().power());
        var star = definitions.projectiles().get("lootplusplus:throwing_star").getFirst();
        assertEquals(LegacyItemEffects.Kind.SUMMON, star.kind());
        assertEquals("CHICKEN", star.entity());
        assertEquals("FIREWORK_ROCKET", definitions.projectiles().get("lootplusplus:sky_rocket").getFirst().entity());
    }

    @Test
    void importsEnchantCommandsFromHeldTables() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_effects"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("command_held.txt"), """
                lootplusplus:plural.cannon_____-1_____{}_____1.0_____enchant @p 51 1
                lootplusplus:cannon_two_____-1_____{}_____1.0_____enchant @a 51 2
                lootplusplus:cannon_broken_____-1_____{}_____1.0_____enchant @p 999 1
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        var cannon = definitions.held().get("lootplusplus:plural.cannon").getFirst();
        assertEquals("enchantment:infinity", cannon.effect().id());
        assertEquals(0, cannon.effect().duration());
        assertEquals(0, cannon.effect().amplifier());
        assertEquals(1d, cannon.effect().chance());
        assertEquals(0, cannon.radius());
        assertFalse(cannon.kill());
        assertEquals(1, definitions.held().get("lootplusplus:cannon_two").getFirst().effect().amplifier());
        assertEquals(List.of("Invalid legacy item command for lootplusplus:cannon_broken"), definitions.diagnostics());
    }

    @Test
    void importsThrownAreaEffectActionsWithSelectorRadii() throws IOException {
        Path folder = Files.createDirectories(data.resolve(LegacyPackSource.DIRECTORY).resolve("config/item_additions"));
        Files.writeString(data.resolve(LegacyPackSource.DIRECTORY).resolve("drops.txt"), "ID=apple\n");
        Files.writeString(folder.resolve("thrown.txt"), """
                milky_ball_____Milky Ball_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] clear
                strong_ball_____Strong Ball_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] instant_damage 99999 5 10
                explode_ball_____Explode Ball_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] potioncore:explode 10 10 10
                fire_star_____Fire Star_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] potioncore:fire 1
                nausea_star_____Nausea Star_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] nausea 5
                dream_nuke_____Dream Nuke_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] potioncore:levitate10 10 10
                lightning_nuke_____Lightning Nuke_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] potioncore:lightning 10 10 10
                perplexity_nuke_____Perplexity Nuke_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e[r=3] potioncore:perplexity 333 3
                mars_gaz_____Mars Gaz_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @e 19 100 4
                teleport_star_____Teleport Star_____true_____1.0_____2_____0_____0.0_____1.0_____c-1-effect @p 7
                """);
        var definitions = LegacyItemEffects.read(LegacyPackSource.read(data, ""));
        assertEquals(List.of("Unsupported legacy projectile action for lootplusplus:dream_nuke",
                "Unsupported legacy projectile action for lootplusplus:perplexity_nuke"), definitions.diagnostics());

        var milky = definitions.projectiles().get("lootplusplus:milky_ball").getFirst();
        assertEquals(LegacyItemEffects.Kind.AREA, milky.kind());
        assertEquals(3, milky.power());
        assertEquals("clear", milky.effect().id());
        assertEquals(20, milky.effect().duration());
        assertEquals(0, milky.effect().amplifier());

        var strong = definitions.projectiles().get("lootplusplus:strong_ball").getFirst();
        assertEquals("minecraft:instant_damage", strong.effect().id());
        assertEquals(120_000, strong.effect().duration());
        assertEquals(5, strong.effect().amplifier());

        var explode = definitions.projectiles().get("lootplusplus:explode_ball").getFirst();
        assertEquals("potioncore:explode", explode.effect().id());
        assertEquals(200, explode.effect().duration());
        assertEquals(10, explode.effect().amplifier());

        var fire = definitions.projectiles().get("lootplusplus:fire_star").getFirst();
        assertEquals("potioncore:fire", fire.effect().id());
        assertEquals(20, fire.effect().duration());
        assertEquals(0, fire.effect().amplifier());

        var nausea = definitions.projectiles().get("lootplusplus:nausea_star").getFirst();
        assertEquals("minecraft:nausea", nausea.effect().id());
        assertEquals(100, nausea.effect().duration());
        assertEquals(0, nausea.effect().amplifier());

        var lightning = definitions.projectiles().get("lootplusplus:lightning_nuke").getFirst();
        assertEquals("potioncore:lightning", lightning.effect().id());
        assertEquals(200, lightning.effect().duration());
        assertEquals(10, lightning.effect().amplifier());

        var mars = definitions.projectiles().get("lootplusplus:mars_gaz").getFirst();
        assertEquals(64, mars.power());
        assertEquals("minecraft:poison", mars.effect().id());
        assertEquals(2000, mars.effect().duration());
        assertEquals(4, mars.effect().amplifier());

        var teleport = definitions.projectiles().get("lootplusplus:teleport_star").getFirst();
        assertEquals(0, teleport.power());
        assertEquals("minecraft:instant_damage", teleport.effect().id());
        assertEquals(20, teleport.effect().duration());
        assertEquals(0, teleport.effect().amplifier());

        assertFalse(definitions.projectiles().containsKey("lootplusplus:dream_nuke"));
        assertFalse(definitions.projectiles().containsKey("lootplusplus:perplexity_nuke"));
    }

    @Test
    void projectileImpactsUseTheHitEntitiesFeetAsOrigin() {
        World world = proxy(World.class, (instance, method, args) -> null);
        Location feet = new Location(world, 3, 2, 7);
        Location chest = new Location(world, 3, 5, 7);
        Player player = proxy(Player.class, (instance, method, args) -> null);
        Snowball snowball = proxy(Snowball.class, (instance, method, args) -> switch (method.getName()) {
            case "getItem" -> gas();
            case "getShooter" -> player;
            case "getLocation" -> chest;
            default -> throw new AssertionError(method.getName());
        });
        LivingEntity victim = proxy(LivingEntity.class, (instance, method, args) -> switch (method.getName()) {
            case "getLocation" -> feet;
            default -> throw new AssertionError(method.getName());
        });
        ProjectileHitEvent event = new ProjectileHitEvent(snowball) {
            @Override public org.bukkit.block.Block getHitBlock() {return null;}
            @Override public org.bukkit.block.BlockFace getHitBlockFace() {return null;}
            @Override public org.bukkit.entity.Entity getHitEntity() {return victim;}
        };
        AtomicReference<Location> origin = new AtomicReference<>();
        LegacyItemEffects effects = new LegacyItemEffects(() -> LegacyItemEffects.Definitions.EMPTY, p -> true,
                (attacker, target) -> true, (attacker, location) -> {origin.set(location); return true;}, () -> null);

        effects.projectile(event);

        assertEquals(feet, origin.get());
    }

    private static ItemStack gas() {
        return new ItemStack() {
            @Override public boolean isEmpty() {return false;}
            @Override public PersistentDataContainerView getPersistentDataContainer() {
                return proxy(PersistentDataContainerView.class, (instance, method, args) -> "lootplusplus:mars_gaz");
            }
        };
    }

    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
