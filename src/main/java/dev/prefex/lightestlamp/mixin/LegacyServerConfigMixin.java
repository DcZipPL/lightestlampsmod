package dev.prefex.lightestlamp.mixin;

import dev.prefex.lightestlamp.util.LegacyServerConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

@Mixin(value = ServerLifecycleHooks.class, remap = false)
public abstract class LegacyServerConfigMixin {
    // NeoForge loads SYNCED configs before posting ServerAboutToStartEvent.
    @Inject(method = "handleServerAboutToStart", at = @At("HEAD"))
    private static void lightestlamp$migrateServerConfig(MinecraftServer server, CallbackInfo ci) {
        try {
            LegacyServerConfig.migrate(server.getWorldPath(LevelResource.ROOT));
        } catch (IOException e) {
            throw new IllegalStateException("Could not preserve existing Lightest Lamps world configuration", e);
        }
    }
}
