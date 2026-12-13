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
    }
}
*///?}
