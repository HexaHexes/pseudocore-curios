//? if fabric {
/*package org.bitwisemadness.pseudocore.curios.fabric;

import net.fabricmc.api.ModInitializer;
import org.bitwisemadness.pseudocore.curios.linkage.ModAttachments;
import org.bitwisemadness.pseudocore.curios.linkage.ModLinkageComponents;
import org.bitwisemadness.pseudocore.curios.slot.AccessoriesSlotApi;
import org.bitwisemadness.pseudocore.curios.slot.PseudocoreSlotApiHolder;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/^*
 * The fabric entrypoint: wires the Accessories slot adapter (Curios doesn't
 * ship for fabric), the linkage components, the per-player store, the
 * server-side listeners (the release stamp, the unload refresh, the air
 * click) and the mod identity constants.
 ^/
public final class PseudocoreCuriosFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        ModLinkageComponents.register();
        ModAttachments.register();
        PseudocoreSlotApiHolder.set(new AccessoriesSlotApi(
                PseudocoreCuriosConstants.SLOT_ID, PseudocoreCuriosConstants.SLOT_COUNT));
        org.bitwisemadness.pseudocore.curios.PseudocoreCuriosEvents.register();
        org.bitwisemadness.pseudocore.curios.death.DeathPreserveEvents.register();
        PseudocoreCuriosConstants.LOGGER.info("Pseudocore Curios (fabric) initialized - slot system: Accessories");
    }
}
*///?}
