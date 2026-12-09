package org.bitwisemadness.pseudocore.curios.fabric;

import net.fabricmc.api.ModInitializer;
import org.bitwisemadness.pseudocore.curios.PseudocoreCurios;
import org.bitwisemadness.pseudocore.curios.slot.AccessoriesSlotApi;
import org.bitwisemadness.pseudocore.curios.slot.PseudocoreSlotApiHolder;

/**
 * The fabric entrypoint: wires the Accessories slot adapter (Curios doesn't
 * ship for fabric) and the mod identity constants.
 */
public final class PseudocoreCuriosFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        PseudocoreSlotApiHolder.set(new AccessoriesSlotApi(
                PseudocoreCurios.SLOT_ID, PseudocoreCurios.SLOT_COUNT));
        PseudocoreCurios.LOGGER.info("Pseudocore Curios (fabric) initialized - slot system: Accessories");
    }
}
