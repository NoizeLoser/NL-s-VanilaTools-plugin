package me.NoizeLoser.nl_VanilaTools.features;

import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;

public class AutoSapling implements Listener {
    private final NLs_VanilaTools plugin;
    private final ConfigurationManager configManager;
    private final String configPath = "features.auto-sapling";

    public AutoSapling(NLs_VanilaTools plugin, ConfigurationManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @EventHandler
    public void onItemSpawn(ItemSpawnEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        Item item = event.getEntity();
        ItemStack stack = item.getItemStack();

        if (Tag.SAPLINGS.isTagged(stack.getType())) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (item.isDead() || !item.isValid()) {
                        return;
                    }

                    Block block = item.getLocation().getBlock();
                    Block blockBelow = block.getRelative(0, -1, 0);

                    if (block.getType() == Material.AIR && isSoil(blockBelow)) {
                        block.setType(stack.getType());
                        item.remove();
                    }
                }
            }.runTaskLater(plugin, 600L);
        }
    }

    private boolean isSoil(Block block) {
        Material m = block.getType();
        return m == Material.GRASS_BLOCK || m == Material.DIRT || m == Material.PODZOL || m == Material.FARMLAND;
    }
}
