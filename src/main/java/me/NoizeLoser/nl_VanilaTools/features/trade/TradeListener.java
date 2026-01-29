package me.NoizeLoser.nl_VanilaTools.features.trade;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import net.kyori.adventure.text.Component;
import java.util.UUID;

public class TradeListener implements Listener {

    private final TradeManager manager;

    public TradeListener(TradeManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player p = (Player) event.getWhoClicked();
        TradeSession session = manager.getSession(p.getUniqueId());

        if (session == null || !event.getInventory().equals(session.getInventory())) {
            return; // Это не торговый инвентарь
        }

        int slot = event.getRawSlot();

        if (session.isDivider(slot)) {
            event.setCancelled(true);
            return;
        }

        if (slot == 48 || slot == 50) {
            event.setCancelled(true);
            boolean isP1 = p.equals(session.getP1());

            if ((isP1 && slot == 48) || (!isP1 && slot == 50)) {
                session.setAccepted(p, !session.isP1Accepted());
            }
            return;
        }

        UUID pId = p.getUniqueId();

        if (p.equals(session.getP1())) {
            if (slot >= 27 && slot < 54) {
                event.setCancelled(true);
                return;
            }
        }
        else if (p.equals(session.getP2())) {
            if (slot >= 0 && slot < 27) {
                event.setCancelled(true);
                return;
            }
        }

        if (event.getWhoClicked().getGameMode() == GameMode.CREATIVE || event.isShiftClick() || (slot < 54 && event.getCursor().getType() != Material.AIR)) {
            session.setAccepted(session.getP1(), false);
            session.setAccepted(session.getP2(), false);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player p = (Player) event.getPlayer();
        TradeSession session = manager.getSession(p.getUniqueId());

        if (session == null || !event.getInventory().equals(session.getInventory())) {
            return;
        }

        manager.cancelTrade(session, Component.text("Обмен отменен игроком " + p.getName(), NamedTextColor.RED));
        manager.removeSession(session);
    }
}
