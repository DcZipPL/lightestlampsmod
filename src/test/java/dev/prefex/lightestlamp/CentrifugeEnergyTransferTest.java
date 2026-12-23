package dev.prefex.lightestlamp;

import dev.prefex.lightestlamp.util.CustomEnergyStorage;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CentrifugeEnergyTransferTest {
    @Test
    void preservesRatesAndRollback() {
        var storage = new CustomEnergyStorage(19200, 164);
        storage.setEnergy(1000);
        try (var tx = Transaction.openRoot()) {
            assertEquals(164, storage.insert(1000, tx));
            assertEquals(1164, storage.getEnergyStored());
        }
        assertEquals(1000, storage.getEnergyStored());
        storage.changeTransferRate(286);
        try (var tx = Transaction.openRoot()) {
            assertEquals(286, storage.insert(1000, tx));
            assertEquals(164, storage.extract(1000, tx));
            tx.commit();
        }
        assertEquals(1122, storage.getEnergyStored());
        storage.consumeEnergy(128);
        assertEquals(994, storage.getEnergyStored());
        storage.setEnergy(-1);
        assertEquals(0, storage.getEnergyStored());
        storage.setEnergy(Integer.MAX_VALUE);
        assertEquals(19200, storage.getEnergyStored());
    }
}
