package me.NoizeLoser.nl_VanilaTools.commands;

import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class FeatureCommand implements CommandExecutor {
    private final ConfigurationManager configManager;
    private final AdminMenuGUI adminMenuGUI;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public FeatureCommand(ConfigurationManager configManager, AdminMenuGUI adminMenuGUI) {
        this.configManager = configManager;
        this.adminMenuGUI = adminMenuGUI;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("vanilatools.admin.featurecommand")) {
            sender.sendMessage(mm.deserialize("<red>У вас нет прав.</red>")); return true;
        }
        if (args.length != 2) {
            sender.sendMessage(mm.deserialize("<red>Использование: /feature <название> <on|off></red>"));
            return false;
        }

        String featureNameRaw = args[0].toLowerCase();
        String action = args[1].toLowerCase();
        boolean enable = action.equals("on");
        String configPath = "features." + featureNameRaw;


        if (configManager.getFeatureStatus().containsKey(configPath)) {
            configManager.setFeatureEnabled(configPath, enable);
            sender.sendMessage(mm.deserialize("<green>Функция " + featureNameRaw + " обновлена до " + action + ".</green>"));
            if (sender instanceof Player) adminMenuGUI.openGUI((Player) sender);
        } else {
            sender.sendMessage(mm.deserialize("<red>Функция не найдена.</red>"));
        }
        return true;
    }
}
