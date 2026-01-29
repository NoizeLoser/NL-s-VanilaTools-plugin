package me.NoizeLoser.nl_VanilaTools.features;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StatusManager implements Listener {
    private final JavaPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final File dataFile;
    private FileConfiguration dataConfig;

    public final Map<UUID, String> playerStatuses = new HashMap<>();
    public final Map<UUID, String> playerNicknames = new HashMap<>();

    public static final String STATUS_DEFAULT = "Играет";
    public static final String STATUS_STREAM = "<aqua>STREAM</aqua>";
    public static final String STATUS_RECORD = "<gold>REC</gold>";
    public static final String STATUS_AFK = "<gray>AFK</gray>";

    public StatusManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "players.yml");
        loadData();
    }

    private void loadData() {
        if (!dataFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        if (dataConfig.getConfigurationSection("players") != null) {
            for (String uuidStr : dataConfig.getConfigurationSection("players").getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);

                String status = dataConfig.getString("players." + uuidStr + ".status", STATUS_DEFAULT);
                playerStatuses.put(uuid, status);

                if (dataConfig.contains("players." + uuidStr + ".nick")) {
                    playerNicknames.put(uuid, dataConfig.getString("players." + uuidStr + ".nick"));
                }
            }
        }
    }

    public void saveNickname(UUID uuid, String nickMiniMessage) {
        playerNicknames.put(uuid, nickMiniMessage);
        dataConfig.set("players." + uuid.toString() + ".nick", nickMiniMessage);
        saveToFile();
    }

    public void savePlayerStatus(UUID uuid, String status) {
        playerStatuses.put(uuid, status);
        dataConfig.set("players." + uuid.toString() + ".status", status);
        saveToFile();
    }

    private void saveToFile() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        UUID uuid = p.getUniqueId();

        if (!playerStatuses.containsKey(uuid)) {
            savePlayerStatus(uuid, STATUS_DEFAULT);
        }

        if (playerNicknames.containsKey(uuid)) {
            Component nick = mm.deserialize(playerNicknames.get(uuid));
            p.displayName(nick);
            p.playerListName(nick);
        }
    }

    public String getWorldIcon(World world) {
        return switch (world.getEnvironment()) {
            case NORMAL -> "<green>●</green>";
            case NETHER -> "<red>▲</red>";
            case THE_END -> "<dark_purple>◆</dark_purple>";
            default -> "○";
        };
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player p = event.getPlayer();
        String status = playerStatuses.getOrDefault(p.getUniqueId(), STATUS_DEFAULT);
        String icon = getWorldIcon(p.getWorld());

        Component prefix = mm.deserialize(icon + " ")
                .append(p.displayName())
                .append(mm.deserialize(" <white>[" + status + "]</white>: "));

        event.renderer((source, sourceDisplayName, message, viewer) ->
                prefix.append(message));
    }
}
