package io.github.wbaob.hotbarvariety;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Inventory;
import org.slf4j.Logger;

final class Options {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hotbar-variety.properties");

    final boolean[] locked = new boolean[Inventory.getSelectionSize()];
    boolean weighted;
    boolean sound = true;

    static Options load() {
        Options options = new Options();
        if (!Files.isRegularFile(FILE)) {
            return options;
        }
        Properties values = new Properties();
        try (var input = Files.newInputStream(FILE)) {
            values.load(input);
            options.weighted = Boolean.parseBoolean(values.getProperty("weighted", "false"));
            options.sound = Boolean.parseBoolean(values.getProperty("sound", "true"));
            for (int slot = 0; slot < options.locked.length; slot++) {
                options.locked[slot] = Boolean.parseBoolean(values.getProperty("locked." + (slot + 1), "false"));
            }
        } catch (IOException | IllegalArgumentException error) {
            LOGGER.warn("Could not read Hotbar Variety settings", error);
        }
        return options;
    }

    void save() {
        Properties values = new Properties();
        values.setProperty("weighted", Boolean.toString(weighted));
        values.setProperty("sound", Boolean.toString(sound));
        for (int slot = 0; slot < locked.length; slot++) {
            values.setProperty("locked." + (slot + 1), Boolean.toString(locked[slot]));
        }
        Path staging = FILE.resolveSibling("hotbar-variety.properties.tmp");
        try {
            Files.createDirectories(FILE.getParent());
            try (var output = Files.newOutputStream(staging)) {
                values.store(output, "Hotbar Variety");
            }
            Files.move(staging, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException error) {
            LOGGER.warn("Could not save Hotbar Variety settings", error);
        }
    }
}
