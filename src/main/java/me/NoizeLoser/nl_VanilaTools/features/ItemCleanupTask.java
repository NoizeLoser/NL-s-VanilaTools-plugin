package me.NoizeLoser.nl_VanilaTools.features;

import me.NoizeLoser.nl_VanilaTools.NLs_VanilaTools;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.scheduler.BukkitTask;

public class ItemCleanupTask {

    private final NLs_VanilaTools plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private static final long INTERVAL_TICKS = 12000L;

    public ItemCleanupTask(NLs_VanilaTools plugin) {
        this.plugin = plugin;
    }

    public void startScheduler() {
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, this::runCleanupCycle, 0L, INTERVAL_TICKS);
    }

    private void runCleanupCycle() {
        Bukkit.getScheduler().runTaskLater(plugin, () ->
                        broadcast(mm.deserialize("<yellow>Внимание: Очистка предметов через 5 минут!")),
                INTERVAL_TICKS / 2);

        Bukkit.getScheduler().runTaskLater(plugin, () ->
                        broadcast(mm.deserialize("<gold>Внимание: Очистка предметов через 2 минуты!")),
                INTERVAL_TICKS - 2400L);

        Bukkit.getScheduler().runTaskLater(plugin, () -> broadcast(mm.deserialize("<red>3...</red>")), INTERVAL_TICKS - 60L);
        Bukkit.getScheduler().runTaskLater(plugin, () -> broadcast(mm.deserialize("<red>2...</red>")), INTERVAL_TICKS - 40L);
        Bukkit.getScheduler().runTaskLater(plugin, () -> broadcast(mm.deserialize("<red>1...</red>")), INTERVAL_TICKS - 20L);


        Bukkit.getScheduler().runTaskLater(plugin, this::performCleanup, INTERVAL_TICKS);
    }

    private void performCleanup() {
        int count = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Item item : world.getEntitiesByClass(Item.class)) {
                item.remove();
                count++;
            }
        }
        broadcast(mm.deserialize("<green>Очищено предметов: " + count + ".</green>"));
    }

    private void broadcast(Component message) {
        // Отправляем сообщение всему серверу с префиксом
        Component prefix = mm.deserialize("<dark_gray>[<gold>Очистка</gold>] ");
        Bukkit.getServer().sendMessage(prefix.append(message));
    }
}
