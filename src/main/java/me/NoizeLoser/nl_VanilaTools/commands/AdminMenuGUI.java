package me.NoizeLoser.nl_VanilaTools.commands;

import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;
import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class AdminMenuGUI implements CommandExecutor, Listener {

    private final ConfigurationManager configManager;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final NamespacedKey featureKey;

    public AdminMenuGUI(NLs_VanilaTools plugin, ConfigurationManager configManager) {
        this.configManager = configManager;
        this.featureKey = new NamespacedKey(plugin, "feature_name");
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) { return true; }
        if (!player.hasPermission("vanilatools.admin.menu")) {
            player.sendMessage(mm.deserialize("<red>У вас нет прав для доступа к меню администратора.</red>"));
            return true;
        }
        openGUI(player);
        return true;
    }

    public void openGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 9, Component.text("Меню NL's VanilaTools"));

        gui.setItem(0, createFeatureItem("features.chair-everywhere", "Сидячие места", Material.OAK_STAIRS));
        gui.setItem(1, createFeatureItem("features.join-quit-actionbar", "Action Bar Join/Quit", Material.IRON_DOOR));
        gui.setItem(2, createFeatureItem("features.radius-chat", "Радиусный чат", Material.PAPER));
        gui.setItem(3, createFeatureItem("features.simple-heads", "Головы игроков", Material.ZOMBIE_HEAD));
        gui.setItem(4, createFeatureItem("features.auto-sapling", "Авто-саженцы", Material.OAK_SAPLING));
        gui.setItem(5, createFeatureItem("features.compass-target", "Продвинутый компас", Material.COMPASS));
        gui.setItem(6, createFeatureItem("features.safe-trade", "Честный обмен", Material.DIAMOND));
        gui.setItem(7, createFeatureItem("features.beacon-waypoints", "Маяки ТП", Material.BEACON));

        player.openInventory(gui);
    }

    private ItemStack createFeatureItem(String configPath, String name, Material material) {
        boolean enabled = configManager.isFeatureEnabled(configPath);
        Material iconMaterial = enabled ? Material.LIME_DYE : Material.GRAY_DYE;
        String statusText = enabled ? "<green>ВКЛЮЧЕНО</green>" : "<red>ОТКЛЮЧЕНО</red>";

        ItemStack item = new ItemStack(iconMaterial);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(mm.deserialize("<gold>" + name + "</gold>"));
        List<Component> lore = Collections.singletonList(mm.deserialize(statusText + " <gray>(Нажмите для смены)</gray>"));
        meta.lore(lore);
        meta.getPersistentDataContainer().set(featureKey, PersistentDataType.STRING, configPath);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!PlainTextComponentSerializer.plainText().serialize(event.getView().title()).equals("Меню NL's VanilaTools")) {
            return;
        }

        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        ItemMeta meta = clickedItem.getItemMeta();
        String configPath = meta.getPersistentDataContainer().get(featureKey, PersistentDataType.STRING);

        if (configPath == null) return;

        boolean currentlyEnabled = configManager.isFeatureEnabled(configPath);
        boolean newStatus = !currentlyEnabled;

        configManager.setFeatureEnabled(configPath, newStatus);

        openGUI((Player) event.getWhoClicked());
    }
}
