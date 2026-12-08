package gg.itzkatze.katze.mobarmy.gui;

import gg.itzkatze.katze.mobarmy.MobArmyGame;
import gg.itzkatze.katze.mobarmy.MobArmyMatch;
import gg.itzkatze.katze.player.KatzePlayer;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WaveConfigureGUI extends MobArmyMenu {

    final int wave;
    final int page;

    public WaveConfigureGUI(MobArmyGame game, MobArmyMatch.Side side, int wave, int page) {
        super(game, side, wave < 0 ? "details" : "configure", 54);
        this.wave = wave;
        this.page = page;
    }

    @Override
    public void setItems(KatzePlayer viewer) {
        clear();
        boolean details = wave < 0;
        set(MobArmyItems.button(
                0, MobArmyItems.item(Material.RED_WOOL, Component.translatable("katze.gui.back"), List.of()), (event, player) -> {
                    if (details) player.getPlayer().closeInventory();
                    else if (editing(player)) new WavesGUI(game, side).open(player);
                }
        ));
        ArrayList<Map.Entry<String, List<MobArmyMatch.CapturedMob>>> types = new ArrayList<>(side.mobsByType().entrySet());
        int start = page * 36;
        for (int i = start; i < Math.min(types.size(), start + 36); i++) {
            Map.Entry<String, List<MobArmyMatch.CapturedMob>> type = types.get(i);
            int cap = game.mobCap(EntityType.valueOf(type.getKey()));
            set(MobArmyItems.button(
                    9 + i - start, MobArmyItems.mobItem(type.getValue(), wave, details, cap), (event, player) -> {
                        if (!details && editing(player) && (event.isLeftClick() || event.isRightClick())) {
                            game.allocate(side, type.getKey(), wave, event.isLeftClick(), event.isShiftClick() ? 10 : 1);
                        }
                    }
            ));
        }
        if (page > 0) navigation(45, page - 1);
        if (start + 36 < types.size()) navigation(53, page + 1);
    }

    private void navigation(int slot, int next) {
        set(MobArmyItems.button(
                slot, MobArmyItems.item(Material.ARROW, Component.translatable(slot == 45 ? "spectatorMenu.previous_page" : "spectatorMenu.next_page"), List.of()),
                (event, player) -> {
                    if (game.phase() == MobArmyMatch.Phase.RESULTS || editing(player)) {
                        new WaveConfigureGUI(game, side, wave, next).open(player);
                    }
                }
        ));
    }

}
