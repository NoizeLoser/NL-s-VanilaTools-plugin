package me.NoizeLoser.nl_VanilaTools.features;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;

public class JoinQuitActionBar implements Listener {

    private final ConfigurationManager configManager;
    private final String configPath = "features.join-quit-actionbar";
    private final MiniMessage mm = MiniMessage.miniMessage();

    public JoinQuitActionBar(ConfigurationManager configManager) {
        this.configManager = configManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        String playerName = event.getPlayer().getName();

        Component joinMessage = mm.deserialize("<gradient:green:dark_green>" + playerName + " заглянул на сервер!</gradient>");

        event.joinMessage(null);

        Bukkit.getServer().sendActionBar(joinMessage);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        String playerName = event.getPlayer().getName();

        Component quitMessage = mm.deserialize("<gradient:red:dark_red>" + playerName + " покинул нас.</gradient>");

        event.quitMessage(null);

        Bukkit.getServer().sendActionBar(quitMessage);
    }
}
