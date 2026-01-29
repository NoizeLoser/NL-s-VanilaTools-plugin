package me.NoizeLoser.nl_VanilaTools;

import me.NoizeLoser.nl_VanilaTools.commands.*;
import me.NoizeLoser.nl_VanilaTools.enchantments.*;
import me.NoizeLoser.nl_VanilaTools.features.*;
import me.NoizeLoser.nl_VanilaTools.features.trade.*;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;

public final class NLs_VanilaTools extends JavaPlugin {

    public NamespacedKey BEHEADING_KEY;
    public Enchantment BEHEADING_ENCHANTMENT;

    public ConfigurationManager configManager;
    private StatusManager statusManager;
    private BeaconWaypointsManager bwm;
    private TradeManager tradeManager;
    private AdminInvCommand adminInvCommand;
    private AdminMenuGUI adminMenuGUI;

    @Override
    public void onEnable() {
        configManager = new ConfigurationManager(this);
        registerCustomEnchantment();

        statusManager = new StatusManager(this);
        bwm = new BeaconWaypointsManager(this);
        tradeManager = new TradeManager();
        adminInvCommand = new AdminInvCommand();
        adminMenuGUI = new AdminMenuGUI(this, configManager);

        getServer().getPluginManager().registerEvents(statusManager, this);
        getServer().getPluginManager().registerEvents(adminInvCommand, this);
        getServer().getPluginManager().registerEvents(adminMenuGUI, this);
        getServer().getPluginManager().registerEvents(new FirstJoinListener(this, configManager), this);

        getCommand("status").setExecutor(new StatusCommand(statusManager));
        getCommand("inv").setExecutor(adminInvCommand);
        getCommand("setrole").setExecutor(new AdminChatToolsCommand(statusManager));
        getCommand("setnick").setExecutor(new AdminChatToolsCommand(statusManager));
        getCommand("waypoint").setExecutor(new WaypointCommand(bwm));
        getCommand("adminmenu").setExecutor(adminMenuGUI);
        getCommand("feature").setExecutor(new FeatureCommand(configManager, adminMenuGUI));

        new ItemCleanupTask(this).startScheduler();
        new PlayerTabUpdater(this, statusManager).startTask();

        reloadFeatures();
    }

    public void reloadFeatures() {
        HandlerList.unregisterAll(this);

        if (configManager.isFeatureEnabled("features.chair-everywhere")) {
            getServer().getPluginManager().registerEvents(new ChairEverywhere(configManager), this);
        }
        if (configManager.isFeatureEnabled("features.join-quit-actionbar")) {
            getServer().getPluginManager().registerEvents(new JoinQuitActionBar(configManager), this);
        }
        if (configManager.isFeatureEnabled("features.radius-chat")) {
            getServer().getPluginManager().registerEvents(new RadiusChat(configManager), this);
        }
        if (configManager.isFeatureEnabled("features.simple-heads")) {
            getServer().getPluginManager().registerEvents(new SimpleHeads(this, configManager), this);
        }
        if (configManager.isFeatureEnabled("features.auto-sapling")) {
            getServer().getPluginManager().registerEvents(new AutoSapling(this, configManager), this);
        }
        if (configManager.isFeatureEnabled("features.compass-target")) {
            CompassTarget ct = new CompassTarget(this, configManager);
            getServer().getPluginManager().registerEvents(ct, this);
            ct.startUpdatingCompass();
        }
        if (configManager.isFeatureEnabled("features.beacon-waypoints")) {
            getServer().getPluginManager().registerEvents(bwm, this);
        }
        if (configManager.isFeatureEnabled("features.safe-trade")) {
            getServer().getPluginManager().registerEvents(tradeManager, this);
            getServer().getPluginManager().registerEvents(new TradeListener(tradeManager), this);
        }
    }

    @Override
    public void onDisable() {
        if (bwm != null) bwm.saveBeaconsToConfig();
        getLogger().info("NL's VanilaTools выключен.");
    }
    private void registerCustomEnchantment() {
        try {
            BEHEADING_ENCHANTMENT = new BeheadingEnchantment(BEHEADING_KEY);
            Field f = Enchantment.class.getDeclaredField("acceptingNew");
            f.setAccessible(true);
            f.set(null, true);
            Enchantment.registerEnchantment(BEHEADING_ENCHANTMENT);
            getLogger().info("Зачарование Beheading зарегистрировано.");
        } catch (Exception e) {
            BEHEADING_ENCHANTMENT = Bukkit.getRegistry(Enchantment.class).get(BEHEADING_KEY);
        }
    }
}
