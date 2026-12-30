package dev.prefex.lightestlamp.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class LegacyServerConfigTest {
    @TempDir Path world;

    @Test
    void preservesLegacySettingsAndDoesNotOverwriteNewOverride() throws Exception {
        Path old = world.resolve("serverconfig/lightestlamp-server.toml");
        Path current = world.resolve("syncedconfig/lightestlamp-server.toml");
        assertFalse(LegacyServerConfig.migrate(world));
        Files.createDirectories(old.getParent());
        Files.writeString(old, "[tweaks]\nenergy_mode = \"passive_only\"\n");
        assertTrue(LegacyServerConfig.migrate(world));
        assertArrayEquals(Files.readAllBytes(old), Files.readAllBytes(current));
        Files.writeString(current, "[tweaks]\nenergy_mode = \"energy_only\"\n");
        assertFalse(LegacyServerConfig.migrate(world));
        assertTrue(Files.readString(current).contains("energy_only"));
        assertTrue(Files.readString(old).contains("passive_only"));
    }
}
