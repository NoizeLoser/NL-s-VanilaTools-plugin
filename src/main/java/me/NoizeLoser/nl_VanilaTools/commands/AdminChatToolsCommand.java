package me.NoizeLoser.nl_VanilaTools.commands;

import me.NoizeLoser.nl_VanilaTools.features.StatusManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AdminChatToolsCommand implements CommandExecutor {

    private final StatusManager statusManager;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public AdminChatToolsCommand(StatusManager statusManager) {
        this.statusManager = statusManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("vanilatools.admin.chattools")) {
            sender.sendMessage(mm.deserialize("<red>У вас нет прав на использование этих команд.</red>"));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(mm.deserialize("<red>Использование:</red>"));
            sender.sendMessage(mm.deserialize("<yellow>/setrole <ник> <роль> (поддерживает HEX)</yellow>"));
            sender.sendMessage(mm.deserialize("<yellow>/setnick <ник> <новый_ник> (поддерживает HEX)</yellow>"));
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            sender.sendMessage(mm.deserialize("<red>Игрок не найден или не в сети.</red>"));
            return true;
        }

        String subcommand = label.toLowerCase();
        String value = args[1];

        switch (subcommand) {
            case "setrole":
                sender.sendMessage(mm.deserialize("<gold>Эта функция требует интеграции с плагином на права (например, LuckPerms).</gold>"));
                break;

            case "setnick":
                statusManager.saveNickname(target.getUniqueId(), value);

                // 2. Применяем визуально прямо сейчас
                Component newNick = mm.deserialize(value);
                target.displayName(newNick);
                target.playerListName(newNick);

                sender.sendMessage(mm.deserialize("<green>Ник игрока " + target.getName() + " сохранен навсегда!</green>"));
                break;

            default:
                sender.sendMessage(mm.deserialize("<red>Неизвестная подкоманда.</red>"));
                break;
        }

        return true;
    }
}
