package me.NoizeLoser.nl_VanilaTools.features;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;

public class RadiusChat implements Listener {

    private final ConfigurationManager configManager;
    private final String configPath = "features.radius-chat";
    private final MiniMessage mm = MiniMessage.miniMessage();
    private static final double RADIUS = 100.0;

    public RadiusChat(ConfigurationManager configManager) {
        this.configManager = configManager;
    }

    @EventHandler
    public void onPlayerChat(AsyncChatEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        Player sender = event.getPlayer();

        String messageContent = mm.serialize(event.originalMessage());

        if (messageContent.startsWith("#")) {
            event.setCancelled(true);

            String localMessage = messageContent.substring(1).trim();

            Component formattedMessage = mm.deserialize("<gray>[Локально] <white>" + sender.getName() + ": " + localMessage);

            sender.getWorld().getPlayers().stream()
                    .filter(p -> p.getLocation().distanceSquared(sender.getLocation()) <= RADIUS * RADIUS)
                    .forEach(p -> p.sendMessage(formattedMessage));

        } else {
            event.renderer((source, sourceDisplayName, message, viewer) ->
                    Component.text().append(sourceDisplayName).append(Component.text(": ").append(message)).build());
        }
    }
}
