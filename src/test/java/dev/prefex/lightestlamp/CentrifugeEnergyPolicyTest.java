package dev.prefex.lightestlamp;

import dev.prefex.lightestlamp.Config.EnergyModes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CentrifugeEnergyPolicyTest {
    @Test
    void enforcesAllPublishedPoliciesForSavedModes() {
        check(EnergyModes.passive_only, 0, 0, 0);
        check(EnergyModes.both, 0, 1, 2);
        check(EnergyModes.energy_only, 1, 1, 2);
        check(EnergyModes.no_overclocking, 1, 1, 1);
        check(EnergyModes.no_overclocking_with_passive, 0, 1, 1);
    }

    @Test
    void cyclesThroughOnlyAllowedModes() {
        assertEquals(0, EnergyModes.passive_only.next(0));
        assertEquals(1, EnergyModes.both.next(0));
        assertEquals(2, EnergyModes.both.next(1));
        assertEquals(0, EnergyModes.both.next(2));
        assertEquals(2, EnergyModes.energy_only.next(1));
        assertEquals(1, EnergyModes.energy_only.next(2));
        assertEquals(1, EnergyModes.no_overclocking.next(1));
        assertEquals(1, EnergyModes.no_overclocking_with_passive.next(0));
        assertEquals(0, EnergyModes.no_overclocking_with_passive.next(1));
    }

    private static void check(EnergyModes policy, int... normalized) {
        for (int mode = 0; mode < normalized.length; mode++) {
            assertEquals(normalized[mode], policy.normalize(mode), policy.name());
            assertEquals(normalized[mode] == mode, policy.allows(mode), policy.name());
        }
        assertFalse(policy.allows(-1));
        assertFalse(policy.allows(3));
        assertTrue(policy.allows(policy.normalize(Integer.MAX_VALUE)));
        assertTrue(policy.allows(policy.normalize(Integer.MIN_VALUE)));
    }
}
