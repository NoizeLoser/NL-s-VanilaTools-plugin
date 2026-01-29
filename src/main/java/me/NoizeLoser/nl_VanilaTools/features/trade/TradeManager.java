package me.NoizeLoser.nl_VanilaTools.features.trade;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TradeManager implements Listener {

    private final Map<UUID, UUID> tradeRequests = new HashMap<>();
    private final Map<UUID, TradeSession> activeSessions = new HashMap<>();

    @EventHandler
    public void onPlayerInteract(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player target)) return;

        Player sender = event.getPlayer();

        if (!sender.isSneaking() || event.getHand() != EquipmentSlot.HAND) return;

        UUID senderId = sender.getUniqueId();
        UUID targetId = target.getUniqueId();

        if (activeSessions.containsKey(senderId) || activeSessions.containsKey(targetId)) {
            sender.sendMessage(Component.text("Вы или ваш собеседник уже участвуете в обмене!", NamedTextColor.RED));
            return;
        }

        if (tradeRequests.get(targetId) != null && tradeRequests.get(targetId).equals(senderId)) {
            startTrade(sender, target);
            tradeRequests.remove(targetId);
        } else {
            tradeRequests.put(senderId, targetId);
            sender.sendMessage(Component.text("Запрос на обмен отправлен " + target.getName(), NamedTextColor.GREEN));
            target.sendMessage(Component.text(sender.getName() + " хочет с вами обменяться (Shift+ПКМ на нем в ответ)!", NamedTextColor.GOLD));

            Bukkit.getScheduler().runTaskLater(Bukkit.getPluginManager().getPlugin("NLsVanilaTools"),
                    () -> tradeRequests.remove(senderId), 600L);
        }
    }

    public void startTrade(Player p1, Player p2) {
        TradeSession session = new TradeSession(p1, p2);
        activeSessions.put(p1.getUniqueId(), session);
        activeSessions.put(p2.getUniqueId(), session);
    }

    public void cancelTrade(TradeSession session, Component reason) {
        session.cancelTrade(reason);
        removeSession(session);
    }

    public void removeSession(TradeSession session) {
        activeSessions.remove(session.getP1().getUniqueId());
        activeSessions.remove(session.getP2().getUniqueId());
    }

    public TradeSession getSession(UUID playerId) {
        return activeSessions.get(playerId);
    }

    // Убираем запросы при выходе игрока
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        tradeRequests.remove(event.getPlayer().getUniqueId());
        activeSessions.remove(event.getPlayer().getUniqueId());
    }
}
