package me.NoizeLoser.nl_VanilaTools.features;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;

public class ChairEverywhere implements Listener {

    private final ConfigurationManager configManager;
    private final String configPath = "features.chair-everywhere";

    public ChairEverywhere(ConfigurationManager configManager) {
        this.configManager = configManager;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {

        if (!configManager.isFeatureEnabled(configPath)) return;

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();
        Player player = event.getPlayer();

        if (player.getInventory().getItemInMainHand().getType() != Material.AIR) {
            return;
        }

        if (clickedBlock != null && (clickedBlock.getBlockData() instanceof Stairs || clickedBlock.getBlockData() instanceof Slab)) {
            event.setCancelled(true);

            ArmorStand seat = clickedBlock.getWorld().spawn(clickedBlock.getLocation().add(0.5, 0.3, 0.5), ArmorStand.class, armorStand -> {
                armorStand.setVisible(false);
                armorStand.setMarker(true);
                armorStand.setGravity(false);
            });

            // Сажаем игрока на стойку!
            seat.addPassenger(player);
        }
    }
}
