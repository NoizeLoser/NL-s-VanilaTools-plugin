package me.NoizeLoser.nl_VanilaTools.features;

import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class PlayerTabUpdater implements Runnable {

    private final NLs_VanilaTools plugin;
    private final StatusManager statusManager;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public PlayerTabUpdater(NLs_VanilaTools plugin, StatusManager statusManager) {
        this.plugin = plugin;
        this.statusManager = statusManager;
    }

    public void startTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, this, 0L, 40L);
    }

    @Override
    public void run() {
        updateTabHeaderFooter();
        updatePlayerListNames();
    }

    private void updateTabHeaderFooter() {
        double tps = Bukkit.getTPS()[0];
        Component header = mm.deserialize("<gold>Provided by NL's VanilaTools</gold>");
        Component footer = mm.deserialize("<gray>TPS: " + (tps > 18.0 ? "<green>" : "<red>") + String.format("%.2f", tps) + "</gray>");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendPlayerListHeaderAndFooter(header, footer);
        }
    }

    private void updatePlayerListNames() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            String status = statusManager.playerStatuses.getOrDefault(p.getUniqueId(), StatusManager.STATUS_DEFAULT);

            String icon = statusManager.getWorldIcon(p.getWorld());

            Component nickComponent;
            if (statusManager.playerNicknames.containsKey(p.getUniqueId())) {
                nickComponent = mm.deserialize(statusManager.playerNicknames.get(p.getUniqueId()));
            } else {
                nickComponent = p.name();
            }

            Component tabName = mm.deserialize(icon + " ")
                    .append(nickComponent)
                    .append(mm.deserialize(" <white>[" + status + "]</white>"));

            p.playerListName(tabName);
        }
    }


}
