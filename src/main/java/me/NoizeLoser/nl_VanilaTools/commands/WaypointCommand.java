package me.NoizeLoser.nl_VanilaTools.commands;

import me.NoizeLoser.nl_VanilaTools.features.BeaconWaypointsManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class WaypointCommand implements CommandExecutor {
    private final BeaconWaypointsManager manager;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public WaypointCommand(BeaconWaypointsManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(mm.deserialize("<red>Использование: /waypoint <add|remove> [название]</red>"));
            return false;
        }

        String action = args[0].toLowerCase();
        String name = args.length > 1 ? args[1] : "Мой маяк";


        if (action.equals("add")) {
            Block block = player.getLocation().getBlock();
            if (block.getType() != Material.BEACON) {
                player.sendMessage(mm.deserialize("<red>Вы должны стоять на маяке, чтобы добавить его.</red>"));
                return true;
            }

            manager.addPlayerBeacon(player.getUniqueId(), name, block.getLocation());
            manager.saveBeaconsToConfig();
            player.sendMessage(mm.deserialize("<green>Маяк '" + name + "' добавлен!</green>"));

        } else if (action.equals("remove")) {
            if (manager.getPlayerBeacons(player.getUniqueId()).containsKey(name)) {
                manager.removePlayerBeacon(player.getUniqueId(), name);
                manager.saveBeaconsToConfig();
                player.sendMessage(mm.deserialize("<green>Маяк '" + name + "' удален!</green>"));
            } else {
                player.sendMessage(mm.deserialize("<red>Маяк с таким именем не найден.</red>"));
            }
        } else {
            player.sendMessage(mm.deserialize("<red>Неизвестная подкоманда.</red>"));
        }

        return true;
    }
}
