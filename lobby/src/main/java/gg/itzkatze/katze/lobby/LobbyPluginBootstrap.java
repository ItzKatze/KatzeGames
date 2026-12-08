package gg.itzkatze.katze.lobby;

import gg.itzkatze.katze.KatzeGames;
import gg.itzkatze.katze.commands.framework.KatzeCommand;
import gg.itzkatze.katze.level.LevelStore;
import gg.itzkatze.katze.lobby.cosmetics.ClientModHint;
import gg.itzkatze.katze.lobby.cosmetics.CosmeticStore;
import gg.itzkatze.katze.lobby.cosmetics.MusicChannel;
import gg.itzkatze.katze.lobby.cosmetics.MusicManager;
import gg.itzkatze.katze.lobby.cosmetics.cases.CaseFireworkGuard;
import gg.itzkatze.katze.lobby.cosmetics.cases.CaseRollGui;
import gg.itzkatze.katze.lobby.jumpandrun.EventBlock;
import gg.itzkatze.katze.lobbyservice.LobbyBootstrap;
import gg.itzkatze.katze.lobbyservice.LobbyService;
import gg.itzkatze.katze.player.KatzePlayer;
import gg.itzkatze.katze.scoreboard.ScoreboardManager;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

public class LobbyPluginBootstrap implements LobbyBootstrap {

    @Override
    public void onPluginEnable() {
        Plugin plugin = KatzeGames.get();
        CosmeticStore.load();
        MusicChannel.register(plugin);
        PointsSidebar.install(CosmeticStore.get(), LevelStore.get());
        ScoreboardManager.setLobbyContent(new PointsSidebar());
        new LobbyExperienceBar(LevelStore.get()).start(plugin);
        plugin.getServer().getPluginManager().registerEvents(new LobbyManager(), plugin);
        plugin.getServer().getPluginManager().registerEvents(new CaseFireworkGuard(), plugin);
        plugin.getServer().getPluginManager().registerEvents(new ClientModHint(), plugin);
        LobbyManager.loadIslands();
        KatzeGames.loopThroughPackage("gg.itzkatze.katze.lobby.commands", KatzeCommand.class);
        LobbyService.install(new LobbyService.Handler() {
            @Override public void ensureLobby() { LobbyManager.createLobbyIfNeeded(); }
            @Override public @Nullable Location getSpawn() { return LobbyManager.getSpawn(); }
            @Override public boolean isActive() { return LobbyManager.isActive(); }
            @Override public void onPlayerJoin(KatzePlayer player) { LobbyManager.onPlayerJoin(player); }
            @Override public void onGameStart() { LobbyManager.destroyLobby(); }
        });
        LobbyManager.createLobbyIfNeeded();
    }

    @Override
    public void onPluginDisable() {
        MusicManager.releaseAll();
        CaseRollGui.finishAllSilently();
        EventBlock.finishAllSilently();
    }
}
