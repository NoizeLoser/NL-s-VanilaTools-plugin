package me.NoizeLoser.nl_VanilaTools.features;

import me.NoizeLoser.nl_VanilaTools.ConfigurationManager;
import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class FirstJoinListener implements Listener {

    private final ConfigurationManager configManager;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final NLs_VanilaTools plugin;

    private static final List<String> BROKEN_OR_TODO_FEATURES = Arrays.asList(
            "Функция SafeTrade (Честный обмен) не протестированна",
            "adminpanel пока что не работает",
            "Система телепортации через маяки находится в разработке",
            "Функция CompassTarget не протестированна"
    );

    public FirstJoinListener(NLs_VanilaTools plugin, ConfigurationManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @EventHandler
    public void onPlayerFirstJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (player.hasPlayedBefore()) {
            return;
        }

        player.sendMessage(mm.deserialize("<gold>====================================</gold>"));
        player.sendMessage(mm.deserialize("<yellow>Приветствуем на сервере!</yellow>"));
        player.sendMessage(mm.deserialize("<gold>NL's VanilaTools</gold> был сделан игроком <aqua>NoizeLoser</aqua>."));

        sendBrokenFeaturesInfo(player);
        sendDisabledFeaturesInfo(player);

        player.sendMessage(mm.deserialize("<gold>====================================</gold>"));
    }

    private void sendBrokenFeaturesInfo(Player player) {
        if (!BROKEN_OR_TODO_FEATURES.isEmpty()) {
            player.sendMessage(mm.deserialize("<red>Обратите внимание! Следующие функции находятся в разработке или временно не работают:</red>"));
            for (String featureInfo : BROKEN_OR_TODO_FEATURES) {
                player.sendMessage(mm.deserialize("<gray>- " + featureInfo + "</gray>"));
            }
        }
    }


    private void sendDisabledFeaturesInfo(Player player) {
        Map<String, Boolean> features = configManager.getFeatureStatus();
        boolean allEnabled = true;

        for (Boolean enabled : features.values()) {
            if (!enabled) {
                allEnabled = false;
                break;
            }
        }

        if (!allEnabled) {
            player.sendMessage(mm.deserialize("<red>Обратите внимание: следующие функции сервера пока что не работают или отключены:</red>"));
            for (Map.Entry<String, Boolean> entry : features.entrySet()) {
                if (!entry.getValue()) {
                    String featureName = entry.getKey().replace("features.", "").replace("-", " ");
                    player.sendMessage(mm.deserialize("<gray>- " + featureName + "</gray>"));
                }
            }
        } else {
            player.sendMessage(mm.deserialize("<gray>Все основные функции плагина включены и работают.</gray>"));
        }
    }
}
