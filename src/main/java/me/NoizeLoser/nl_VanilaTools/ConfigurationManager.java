package me.NoizeLoser.nl_VanilaTools;

import org.bukkit.configuration.file.FileConfiguration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ConfigurationManager {
    private final NLs_VanilaTools plugin;
    private final Map<String, Boolean> featureStatus = new HashMap<>();

    public ConfigurationManager(NLs_VanilaTools plugin) {
        this.plugin = plugin;
        loadConfiguration();
    }

    public void loadConfiguration() {
        plugin.saveDefaultConfig();
        FileConfiguration config = plugin.getConfig();
        Set<String> featurePaths = Set.of(
                "features.chair-everywhere",
                "features.join-quit-actionbar",
                "features.radius-chat",
                "features.simple-heads",
                "features.auto-sapling",
                "features.compass-target",
                "features.safe-trade",
                "features.beacon-waypoints"
        );

        for (String path : featurePaths) {
            boolean enabled = config.getBoolean(path, true);
            featureStatus.put(path, enabled);
            if (!config.contains(path)) {
                config.set(path, enabled);
            }
        }
        plugin.saveConfig();
    }

    public boolean isFeatureEnabled(String path) {
        return featureStatus.getOrDefault(path, false);
    }

    public void setFeatureEnabled(String path, boolean enabled) {
        featureStatus.put(path, enabled);
        plugin.getConfig().set(path, enabled);
        plugin.saveConfig();

        plugin.reloadFeatures();
    }

    public Map<String, Boolean> getFeatureStatus() {
        return featureStatus;
    }
}
