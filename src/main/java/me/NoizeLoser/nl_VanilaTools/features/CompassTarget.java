package me.NoizeLoser.nl_VanilaTools.features;

import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.scheduler.BukkitTask;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;

public class CompassTarget implements Listener, Runnable {

    private final NLs_VanilaTools plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final Map<UUID, UUID> trackingMap = new HashMap<>();
    private BukkitTask updateTask;
    private final ConfigurationManager configManager;
    private final String configPath = "features.compass-target";

    public CompassTarget(NLs_VanilaTools plugin, ConfigurationManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public void startUpdatingCompass() {
        if (!configManager.isFeatureEnabled(configPath)) return;

        this.updateTask = Bukkit.getScheduler().runTaskTimer(plugin, this, 0L, 5L);
    }

    @Override
    public void run() {
        if (!configManager.isFeatureEnabled(configPath)) return;

        trackingMap.forEach((trackerId, targetId) -> {
            Player tracker = Bukkit.getPlayer(trackerId);
            Player target = Bukkit.getPlayer(targetId);

            if (tracker != null && target != null && tracker.isOnline() && target.isOnline()) {
                if (tracker.getWorld().equals(target.getWorld())) {
                    tracker.setCompassTarget(target.getLocation());
                } else {
                    tracker.setCompassTarget(tracker.getWorld().getSpawnLocation());
                    tracker.sendMessage(mm.deserialize("<gold>Компас указывает на спавн мира, так как цель в другом измерении.</gold>"));
                }
            }
        });
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractAtEntityEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        Player tracker = event.getPlayer();
        Entity clicked = event.getRightClicked();

        if (event.getHand() == EquipmentSlot.HAND &&
                tracker.getInventory().getItemInMainHand().getType() == Material.COMPASS &&
                clicked instanceof Player target) {

            trackingMap.put(tracker.getUniqueId(), target.getUniqueId());
            tracker.sendMessage(mm.deserialize("<green>Компас теперь отслеживает: " + target.getName() + "</green>"));
        }
    }

    @EventHandler
    public void onPlayerChangeWorld(PlayerChangedWorldEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        Player p = event.getPlayer();
        trackingMap.entrySet().removeIf(entry -> entry.getValue().equals(p.getUniqueId()));
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        trackingMap.remove(event.getPlayer().getUniqueId());
        trackingMap.entrySet().removeIf(entry -> entry.getValue().equals(event.getPlayer().getUniqueId()));
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        trackingMap.entrySet().removeIf(entry -> entry.getValue().equals(event.getEntity().getUniqueId()));
    }
}
