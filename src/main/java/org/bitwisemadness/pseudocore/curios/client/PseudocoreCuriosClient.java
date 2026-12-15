//? if fabric {
/*package org.bitwisemadness.pseudocore.curios.client;

import net.fabricmc.api.ClientModInitializer;

/^*
 * The fabric client entrypoint: the release/recall hotkey. Kept to one
 * call so the client surface stays behind a distribution boundary a
 * dedicated server never crosses.
 ^/
public final class PseudocoreCuriosClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientHotkey.register();
        DeathCoreClient.register();
        // The waypoint hop's client half: the unreachable-recall payload.
        // Fabric executes play receivers on the client thread, so the
        // Xaero storage access needs no hop.
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
                .registerGlobalReceiver(org.bitwisemadness.pseudocore.curios.net.UnreachableRecallS2C.TYPE,
                        (payload, context) -> ClientWaypoint.mark(payload));
    }
}
*///?}
