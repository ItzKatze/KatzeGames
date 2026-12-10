package gg.itzkatze.katze.spectator;

import gg.itzkatze.katze.player.KatzePlayer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BackpackViewGuiTest {
    @Test void windowFitsASmallBackpackInsteadOfShowingFiveRows() {
        UUID id = UUID.randomUUID();
        try {
            assertEquals(27 + 9, guiSize(id, 27));
        } finally {
            KatzePlayer.remove(id);
        }
    }

    @Test void windowKeepsFiveContentRowsForAFullPage() {
        UUID id = UUID.randomUUID();
        try {
            assertEquals(45 + 9, guiSize(id, 45));
        } finally {
            KatzePlayer.remove(id);
        }
    }

    private static int guiSize(UUID id, int slots) {
        List<ItemStack> contents = new ArrayList<>();
        for (int slot = 0; slot < slots; slot++) contents.add(null);
        KatzePlayer target = new KatzePlayer(id, "Backpack") {
            @Override
            public @Nullable List<ItemStack> getBackpackContents() {
                return contents;
            }
        };
        return new BackpackViewGui(target).getSize();
    }
}