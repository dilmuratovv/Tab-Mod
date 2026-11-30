package uz.abdu.tabmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * JSON configuration for TabMod stored at /config/tabmod.json.
 */
public class TabConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("tabmod.json");

    public int updateIntervalTicks = 40;
    public List<String> header = List.of(
            "&6&lXZSMP &7| &fCreate + VoiceChat",
            "&7-----------------------------"
    );
    public List<String> footer = List.of(
            "&7-----------------------------",
            "&7TPS: %tps_color%%tps% &8| &7MSPT: &f%mspt%ms &8| &7Online: &b%online%&7/&f%max%"
    );
    public String playerFormat = "%player% &7[%ping_color%%ping%ms&7]";

    public static TabConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                TabConfig loaded = GSON.fromJson(reader, TabConfig.class);
                if (loaded != null) {
                    loaded.validate();
                    return loaded;
                }
            } catch (Exception e) {
                System.err.println("[TabMod] Failed to read config, using defaults: " + e.getMessage());
            }
        }
        TabConfig defaults = new TabConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            System.err.println("[TabMod] Failed to save config: " + e.getMessage());
        }
    }

    private void validate() {
        if (updateIntervalTicks < 10) {
            updateIntervalTicks = 10;
        }
        if (header == null) {
            header = List.of();
        }
        if (footer == null) {
            footer = List.of();
        }
        if (playerFormat == null || playerFormat.isEmpty()) {
            playerFormat = "%player% &7[%ping_color%%ping%ms&7]";
        }
    }
}
