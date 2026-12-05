package gg.itzkatze.katze.mobarmy.gui;

import gg.itzkatze.katze.mobarmy.MobArmyGame;
import gg.itzkatze.katze.mobarmy.MobArmyMatch;
import gg.itzkatze.katze.mobarmy.MobArmySettings;
import gg.itzkatze.katze.player.KatzePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;

public final class BackpackGUI extends MobArmyMenu {

    public BackpackGUI(MobArmyGame game, MobArmyMatch.Side side) {super(game, side, "backpack", 27);}

    @Override
    public void setItems(KatzePlayer player) {}

    @Override
    public boolean allowItemMoving() {return true;}

    @Override
    public void onClose(InventoryCloseEvent event, CloseReason reason) {game.dirty();}

    public boolean accessible(Player player) {
        return owns(player) && game.running() && !game.preparing(player)
                && game.settingEnabled(MobArmySettings.BACKPACK)
                && (game.phase() == MobArmyMatch.Phase.COLLECTION || game.phase() == MobArmyMatch.Phase.CONFIGURATION || game.combat());
    }

}
