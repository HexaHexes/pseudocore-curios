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
        // The ability-hotbar seam (#72): the bar registers when the mod is
        // installed, then the login and content-change seeds. Optional
        // dependency - both calls no-op without it.
        if (org.bitwisemadness.pseudocore.curios.compat.CuriosBarBridge.isLoaded()) {
            org.bitwisemadness.pseudocore.curios.compat.CuriosBarBridge.register();
        }
        org.bitwisemadness.pseudocore.curios.compat.CuriosBarEvents.register();
        // The ability-core seam (#69): the press definition registers
        // through core's registry carrier and the handlers through the
        // shared constants. Optional dependency - no-ops without it.
        if (org.bitwisemadness.pseudocore.curios.compat.AbilityCoreBridge.isLoaded()) {
            org.bitwisemadness.pseudocore.curios.compat.AbilityCoreEvents.register();
        }
        org.bitwisemadness.pseudocore.curios.PseudocoreCuriosEvents.register();
        org.bitwisemadness.pseudocore.curios.death.DeathPreserveEvents.register();
        PseudocoreCuriosConstants.LOGGER.info("Pseudocore Curios (fabric) initialized - slot system: Accessories");
    }
}
*///?}