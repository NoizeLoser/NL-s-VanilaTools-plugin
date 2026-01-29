package me.NoizeLoser.nl_VanilaTools.features.trade;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

public class TradeSession {
    private final Player p1, p2;
    private final Inventory inventory;
    private boolean p1Accepted = false;
    private boolean p2Accepted = false;
    private final Map<Integer, ItemStack> dividerItems = new HashMap<>();

    public TradeSession(Player p1, Player p2) {
        this.p1 = p1;
        this.p2 = p2;
        this.inventory = Bukkit.createInventory(null, 54, Component.text("Безопасный обмен"));
        setupGUI();
        p1.openInventory(inventory);
        p2.openInventory(inventory);
    }

    private void setupGUI() {
        ItemStack divider = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = divider.getItemMeta();
        meta.displayName(Component.text(" "));
        divider.setItemMeta(meta);

        for (int i = 0; i < 54; i++) {
            if (i % 9 == 4 || (i >= 36 && i <= 44)) {
                inventory.setItem(i, divider);
                dividerItems.put(i, divider);
            }
        }
        updateAcceptButtons();
    }

    public boolean isP1Accepted() {
        return p1Accepted;
    }

    public boolean isP2Accepted() {
        return p2Accepted;
    }

    public void updateAcceptButtons() {
        ItemStack p1Btn = createButton(p1Accepted ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE,
                p1Accepted ? "Принято!" : "Принять обмен");
        ItemStack p2Btn = createButton(p2Accepted ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE,
                p2Accepted ? "Принято!" : "Принять обмен");

        inventory.setItem(48, p1Btn);
        inventory.setItem(50, p2Btn);
    }

    private ItemStack createButton(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name));
        item.setItemMeta(meta);
        return item;
    }

    public void setAccepted(Player p, boolean accepted) {
        if (p.equals(p1)) p1Accepted = accepted;
        if (p.equals(p2)) p2Accepted = accepted;
        updateAcceptButtons();
        checkCompletion();
    }

    private void checkCompletion() {
        if (p1Accepted && p2Accepted) {
            completeTrade();
        }
    }

    private void completeTrade() {
        p1.sendMessage(Component.text("Обмен успешно завершен!", NamedTextColor.GREEN));
        p2.sendMessage(Component.text("Обмен успешно завершен!", NamedTextColor.GREEN));

        for (int i = 0; i < 27; i++) {
            if (inventory.getItem(i) != null && !dividerItems.containsKey(i)) {
                p2.getInventory().addItem(inventory.getItem(i));
            }
        }

        for (int i = 27; i < 54; i++) {
            if (inventory.getItem(i) != null && !dividerItems.containsKey(i)) {
                p1.getInventory().addItem(inventory.getItem(i));
            }
        }

        closeInventories();
    }

    public void cancelTrade(Component reason) {
        p1.sendMessage(reason);
        p2.sendMessage(reason);

        for (int i = 0; i < 27; i++) {
            if (inventory.getItem(i) != null && !dividerItems.containsKey(i)) {
                p1.getInventory().addItem(inventory.getItem(i));
            }
        }
        for (int i = 27; i < 54; i++) {
            if (inventory.getItem(i) != null && !dividerItems.containsKey(i)) {
                p2.getInventory().addItem(inventory.getItem(i));
            }
        }

        closeInventories();
    }

    private void closeInventories() {
        Bukkit.getScheduler().runTask(Bukkit.getPluginManager().getPlugin("NLsVanilaTools"), () -> {
            p1.closeInventory();
            p2.closeInventory();
        });
    }

    public Player getP1() { return p1; }
    public Player getP2() { return p2; }
    public Inventory getInventory() { return inventory; }
    public boolean isDivider(int slot) { return dividerItems.containsKey(slot); }
}
