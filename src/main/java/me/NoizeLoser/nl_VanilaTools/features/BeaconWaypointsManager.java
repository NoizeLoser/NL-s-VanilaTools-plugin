package me.NoizeLoser.nl_VanilaTools.features;

import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Beacon;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class BeaconWaypointsManager implements Listener {
    private final NLs_VanilaTools plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final Map<UUID, Map<String, Location>> playerBeacons = new HashMap<>();
    private final NamespacedKey beaconNameKey;

    public BeaconWaypointsManager(NLs_VanilaTools plugin) {
        this.plugin = plugin;
        this.beaconNameKey = new NamespacedKey(plugin, "waypoint_name");
        loadBeaconsFromConfig();
    }

    public Map<String, Location> getPlayerBeacons(UUID playerUUID) {
        validatePlayerBeacons(playerUUID);
        return playerBeacons.getOrDefault(playerUUID, new HashMap<>());
    }

    public void addPlayerBeacon(UUID playerUUID, String name, Location location) {
        playerBeacons.computeIfAbsent(playerUUID, k -> new HashMap<>()).put(name, location);
    }

    public void removePlayerBeacon(UUID playerUUID, String name) {
        Map<String, Location> beacons = playerBeacons.get(playerUUID);
        if (beacons != null) {
            beacons.remove(name);
        }
    }

    private void validatePlayerBeacons(UUID playerUUID) {
        Map<String, Location> beacons = playerBeacons.get(playerUUID);
        if (beacons == null) return;

        Iterator<Map.Entry<String, Location>> iterator = beacons.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Location> entry = iterator.next();
            Location loc = entry.getValue();
            // Если в мире нет блока маяка, удаляем запись из памяти
            if (loc.getBlock().getType() != Material.BEACON) {
                iterator.remove();
            }
        }
        saveBeaconsToConfig();
    }

    private void loadBeaconsFromConfig() {
        // ... (код загрузки из config.yml) ...
    }

    public void saveBeaconsToConfig() {
        // ... (код сохранения в config.yml) ...
        plugin.saveConfig();
    }


    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null || clicked.getType() != Material.BEACON) return;

        Beacon beacon = (Beacon) clicked.getState();
        if (beacon.getPrimaryEffect() == null && beacon.getSecondaryEffect() == null) {
            event.getPlayer().sendMessage(mm.deserialize("<red>Маяк не активен. Для телепортации нужна полная пирамида.</red>"));
            return;
        }

        if (event.getPlayer().getLocation().getBlock().equals(clicked.getLocation())) {
            openWaypointMenu(event.getPlayer());
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() == Material.BEACON) {
            Location brokenLoc = event.getBlock().getLocation();
            playerBeacons.forEach((uuid, beacons) -> {
                beacons.entrySet().removeIf(entry -> entry.getValue().equals(brokenLoc));
            });
            saveBeaconsToConfig();
        }
    }


    private void openWaypointMenu(Player player) {
        validatePlayerBeacons(player.getUniqueId());
        Map<String, Location> beacons = getPlayerBeacons(player.getUniqueId());

        if (beacons.isEmpty()) {
            player.sendMessage(mm.deserialize("<red>У вас пока нет зарегистрированных маяков.</red>"));
            return;
        }
        // ... (логика открытия GUI и создания предметов) ...
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().title().equals(Component.text("Ваши маяки"))) return;
        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() != Material.ENDER_PEARL) return;

        Player player = (Player) event.getWhoClicked();
        ItemMeta meta = clickedItem.getItemMeta();
        String waypointName = meta.getPersistentDataContainer().get(beaconNameKey, PersistentDataType.STRING);

        if (waypointName == null) return;

        validatePlayerBeacons(player.getUniqueId());

        Location destination = getPlayerBeacons(player.getUniqueId()).get(waypointName);
        if (destination != null && destination.getBlock().getType() == Material.BEACON) {
            player.teleport(destination.add(0.5, 0.5, 0.5)); // Телепорт в центр блока
            player.sendMessage(mm.deserialize("<green>Вы телепортированы к маяку: " + waypointName + "</green>"));
            player.closeInventory();
        } else {
            player.sendMessage(mm.deserialize("<red>Целевой маяк был разрушен и удален из списка!</red>"));
            player.closeInventory();
        }
    }
}
