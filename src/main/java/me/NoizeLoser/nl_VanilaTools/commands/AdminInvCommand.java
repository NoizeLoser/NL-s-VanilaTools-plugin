package me.NoizeLoser.nl_VanilaTools.commands;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AdminInvCommand implements CommandExecutor, Listener {

    private final MiniMessage mm = MiniMessage.miniMessage();
    private final Set<UUID> viewers = new HashSet<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player admin)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        if (!admin.hasPermission("vanilatools.admin.invsee")) {
            admin.sendMessage(mm.deserialize("<red>У вас нет прав на использование этой команды.</red>"));
            return true;
        }

        if (args.length != 1) {
            admin.sendMessage(mm.deserialize("<red>Использование: /inv <ник_игрока></red>"));
            return false;
        }

        Player target = Bukkit.getPlayer(args[0]);

        if (target == null || !target.isOnline()) {
            admin.sendMessage(mm.deserialize("<red>Игрок не найден или не в сети.</red>"));
            return true;
        }

        admin.openInventory(target.getInventory());
        viewers.add(admin.getUniqueId());
        admin.sendMessage(mm.deserialize("<green>Вы просматриваете инвентарь " + target.getName() + ".</green>"));

        return true;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (viewers.contains(event.getWhoClicked().getUniqueId())) {
            // Отменяем любое действие с инвентарем, если админ в режиме просмотра
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        viewers.remove(event.getPlayer().getUniqueId());
    }
}
