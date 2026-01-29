package me.NoizeLoser.nl_VanilaTools.features;

import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;
import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import java.util.Random;

public class SimpleHeads implements Listener {
    private final ConfigurationManager configManager;
    private final String configPath = "features.simple-heads";
    private final Random random = new Random();
    private static final double BASE_DROP_CHANCE = 0.01;
    private final NLs_VanilaTools plugin;

    public SimpleHeads(NLs_VanilaTools plugin, ConfigurationManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @EventHandler
    public void onPlayerDeath(EntityDeathEvent event) {
        if (!configManager.isFeatureEnabled(configPath)) return;

        if (!(event.getEntity() instanceof Player victim)) return;
        Player killer = victim.getKiller();
        if (killer == null) return;

        ItemStack weapon = killer.getInventory().getItemInMainHand();
        int beheadingLevel = weapon.getEnchantmentLevel(plugin.BEHEADING_ENCHANTMENT);

        double effectiveChance = BASE_DROP_CHANCE;

        if (beheadingLevel > 0) {
            effectiveChance = BASE_DROP_CHANCE + (beheadingLevel * 0.05);
        }

        if (random.nextDouble() <= effectiveChance) {
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(victim);
            head.setItemMeta(meta);
            victim.getWorld().dropItemNaturally(victim.getLocation(), head);
        }
    }
}
