package dev.prefex.lightestlamp.lighting;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LampLightSavedDataTest {
    @Test
    void readsAndWritesLegacyOwnerAndSourceLongs() {
        var old = new CompoundTag();
        var list = new ListTag();
        var owner = new CompoundTag();
        owner.putLong("Owner", 55L);
        owner.putLongArray("Sources", new long[]{-17L, 23L});
        list.add(owner);
        old.put("Owners", list);
        var data = LampLightSavedData.CODEC.parse(NbtOps.INSTANCE, old).getOrThrow();
        assertEquals(Set.of(-17L, 23L), data.sources(55));
        var roundTrip = LampLightSavedData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
        assertEquals(data.owners(), LampLightSavedData.CODEC.parse(NbtOps.INSTANCE, roundTrip).getOrThrow().owners());
    }
}
