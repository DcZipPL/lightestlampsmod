package dev.prefex.lightestlamp.lighting;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class LampLightSavedData extends SavedData {
    private static final String LEGACY_FILE = "lightestlamp_light_sources.dat";
    private record OwnerEntry(long owner, Set<Long> sources) {
        private static final Codec<Set<Long>> SOURCE_CODEC = Codec.LONG_STREAM.xmap(
                stream -> new HashSet<>(stream.boxed().toList()),
                sources -> sources.stream().mapToLong(Long::longValue));
        static final Codec<OwnerEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("Owner").forGetter(OwnerEntry::owner),
                SOURCE_CODEC.fieldOf("Sources").forGetter(OwnerEntry::sources)
        ).apply(instance, OwnerEntry::new));
    }

    // Exactly the same Owners/Owner/Sources NBT payload as the 1.21.1 release.
    static final Codec<LampLightSavedData> CODEC = OwnerEntry.CODEC.listOf().fieldOf("Owners").codec()
            .xmap(entries -> {
                LampLightSavedData data = new LampLightSavedData();
                entries.forEach(entry -> data.sourcesByOwner.put(entry.owner(), new HashSet<>(entry.sources())));
                return data;
            }, data -> data.sourcesByOwner.entrySet().stream()
                    .map(entry -> new OwnerEntry(entry.getKey(), entry.getValue())).toList());

    static final SavedDataType<LampLightSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("lightestlamp", "light_sources"),
            LampLightSavedData::new, CODEC, null);

    private final Map<Long, Set<Long>> sourcesByOwner = new HashMap<>();

    static LampLightSavedData get(ServerLevel level) {
        var storage = level.getDataStorage();
        LampLightSavedData existing = storage.get(TYPE);
        if (existing != null) return existing;

        // Vanilla's dimension file migration explicitly moves vanilla files, but
        // does not move arbitrary 1.21.1 mod data. Import our old file once.
        Path root = level.getServer().getWorldPath(LevelResource.ROOT);
        Identifier dimension = level.dimension().identifier();
        Path newDimension = dimension.resolveAgainst(root.resolve("dimensions"));
        Path current = TYPE.id().withSuffix(".dat").resolveAgainst(newDimension.resolve("data"));
        if (Files.exists(current)) {
            throw new IllegalStateException("Could not read existing Lightest Lamps ownership data: " + current);
        }
        Path oldDimension = level.dimension().equals(Level.OVERWORLD) ? root
                : level.dimension().equals(Level.NETHER) ? root.resolve("DIM-1")
                : level.dimension().equals(Level.END) ? root.resolve("DIM1") : newDimension;
        List<Path> candidates = List.of(oldDimension.resolve("data").resolve(LEGACY_FILE),
                newDimension.resolve("data").resolve(LEGACY_FILE),
                newDimension.resolve("data/minecraft").resolve(LEGACY_FILE));
        for (Path file : candidates) {
            if (!Files.isRegularFile(file)) continue;
            try {
                CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
                LampLightSavedData data = CODEC.parse(NbtOps.INSTANCE, tag.getCompoundOrEmpty("data")).getOrThrow();
                storage.set(TYPE, data);
                LogUtils.getLogger().info("Imported legacy Lightest Lamps ownership data for {}", dimension);
                // Keep the old file untouched for backup/recovery. The new data
                // takes precedence on every later load, including an empty map.
                return data;
            } catch (IOException | RuntimeException e) {
                throw new IllegalStateException("Could not migrate Lightest Lamps ownership data: " + file, e);
            }
        }
        return storage.computeIfAbsent(TYPE);
    }

    Map<Long, Set<Long>> owners() {
        return Collections.unmodifiableMap(sourcesByOwner);
    }

    Set<Long> sources(long owner) {
        return sourcesByOwner.getOrDefault(owner, Collections.emptySet());
    }

    void setSources(long owner, Set<Long> sources) {
        if (sources.isEmpty()) {
            sourcesByOwner.remove(owner);
        } else {
            sourcesByOwner.put(owner, new HashSet<>(sources));
        }
        setDirty();
    }
}
