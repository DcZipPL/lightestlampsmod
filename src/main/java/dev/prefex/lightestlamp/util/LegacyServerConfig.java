package dev.prefex.lightestlamp.util;

import dev.prefex.lightestlamp.Config;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.FileAlreadyExistsException;

/** Preserve an older world's configuration when FML changes SERVER to SYNCED. */
public final class LegacyServerConfig {
    private LegacyServerConfig() {}

    public static boolean migrate(Path world) throws IOException {
        Path previous = world.resolve("serverconfig").resolve(Config.SERVER_CONFIG_FILE);
        Path current = world.resolve("syncedconfig").resolve(Config.SERVER_CONFIG_FILE);
        if (!Files.isRegularFile(previous) || Files.exists(current)) {
            return false;
        }
        Files.createDirectories(current.getParent());
        Path temporary = Files.createTempFile(current.getParent(), "lightestlamp-config-", ".tmp");
        try {
            // Copy complete bytes before making the override visible.
            Files.copy(previous, temporary, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            // Do not overwrite any existing owner-created or previously migrated override.
            Files.move(temporary, current);
            return true;
        } catch (FileAlreadyExistsException ex) {
            return false;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
