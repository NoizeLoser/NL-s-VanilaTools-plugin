package me.NoizeLoser.nl_VanilaTools.commands;

import me.NoizeLoser.nl_VanilaTools.features.StatusManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class StatusCommand implements CommandExecutor {

    private final StatusManager statusManager;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public StatusCommand(StatusManager statusManager) {
        this.statusManager = statusManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(mm.deserialize("<red>Использование: /status <stream|record|afk|play></red>"));
            return false;
        }

        String statusType = args[0].toLowerCase();
        String newStatus;

        switch (statusType) {
            case "stream":
                newStatus = StatusManager.STATUS_STREAM;
                break;
            case "record":
                newStatus = StatusManager.STATUS_RECORD;
                break;
            case "afk":
                newStatus = StatusManager.STATUS_AFK;
                break;
            case "play":
                newStatus = StatusManager.STATUS_DEFAULT;
                break;
            default:
                player.sendMessage(mm.deserialize("<red>Неизвестный тип статуса. Используйте stream|record|afk|play.</red>"));
                return false;
        }

        statusManager.savePlayerStatus(player.getUniqueId(), newStatus);
        player.sendMessage(mm.deserialize("<green>Ваш статус обновлен.</green>"));

        return true;
    }
}
