package gg.itzkatze.katze.luckyjump.loot.legacy;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LegacyPotionPayloadTest {
    @Test
    void stampsRolledCustomEffectsIntoTheMetaContainer() {
        Map<NamespacedKey, Object> stored = new HashMap<>();
        LegacyPotionPayload payload = new LegacyPotionPayload(List.of(new LegacyPotionPayload.Entry("potioncore:revival", "24000", "4")), 1, 1);

        payload.apply(potionMeta(stored), new Random(7));

        assertEquals("potioncore:revival,24000,4", stored.get(LegacyItemEffects.STAMP_KEY));
    }

    @Test
    void skipsEffectsWithoutCustomHandling() {
        Map<NamespacedKey, Object> stored = new HashMap<>();

        new LegacyPotionPayload(List.of(new LegacyPotionPayload.Entry("somepack:mystery", "24000", "4")), 1, 1).apply(potionMeta(stored), new Random(7));

        assertNull(stored.get(LegacyItemEffects.STAMP_KEY));
    }

    private static PotionMeta potionMeta(Map<NamespacedKey, Object> stored) {
        PersistentDataContainer container = proxy(PersistentDataContainer.class, (instance, method, args) -> switch (method.getName()) {
            case "set" -> {stored.put((NamespacedKey) args[0], args[2]); yield null;}
            case "get" -> stored.get(args[0]);
            default -> throw new AssertionError(method.getName());
        });
        return proxy(PotionMeta.class, (instance, method, args) -> switch (method.getName()) {
            case "getPersistentDataContainer" -> container;
            default -> throw new AssertionError(method.getName());
        });
    }

    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
