package dev.prefex.lightestlamp.util;

import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** The machine saves energy separately under its historical Power key. */
public class CustomEnergyStorage extends SimpleEnergyHandler {
    public CustomEnergyStorage(int capacity, int maxTransfer) {
        super(capacity, maxTransfer);
    }

    public void changeTransferRate(int tr) {
        // Overclock changes insertion only, not extraction.
        maxInsert = tr;
    }

    public int getEnergyStored() {
        return energy;
    }

    public void setEnergy(int amount) {
        set(Math.clamp(amount, 0, capacity));
    }

    public void addEnergy(int amount) {
        set((int) Math.clamp((long) energy + amount, 0L, (long) capacity));
    }

    public void consumeEnergy(int amount) {
        try (Transaction transaction = Transaction.openRoot()) {
            extract(amount, transaction);
            transaction.commit();
        }
    }
}
