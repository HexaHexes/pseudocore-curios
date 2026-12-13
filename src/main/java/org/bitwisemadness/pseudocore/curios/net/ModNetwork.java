//? if neoforge {
package org.bitwisemadness.pseudocore.curios.net;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers this addon's payloads on the mod event bus (#11).
 *
 * <p>One registrar, version {@value #PROTOCOL_VERSION} - bump it alongside any
 * payload shape change so mismatched clients fail loudly instead of decoding
 * garbage. More payloads join here as the queue lands: the recall flow shares
 * {@link ReleaseRecallC2S} (the same press), and the waypoint issue adds the
 * serverbound/clientbound pair of its own.</p>
 */
public final class ModNetwork {

    /** Protocol version; bump alongside any payload shape change. */
    private static final String PROTOCOL_VERSION = "1";

    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(
                ReleaseRecallC2S.TYPE,
                ReleaseRecallC2S.STREAM_CODEC,
                ReleaseRecallC2S::handle);
        registrar.playToClient(
                UnreachableRecallS2C.TYPE,
                UnreachableRecallS2C.STREAM_CODEC,
                UnreachableRecallS2C::handle);
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios.net;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/^*
 * The fabric registrar: the same two payloads, the same protocol version.
 *
 * <p>The C2S receiver runs on the server thread (fabric executes play
 * channel receivers there), so the press can touch the world directly - the
 * neoforge handler's enqueueWork hop is that loader's equivalent. The
 * mastery award does not ride this side yet: ability-core's fabric build
 * carries no API surface in its Phase 1, so the fabric press skips the
 * funnel until core's fabric API lands. The S2C codec registers so the
 * unreachable branch's send is legal; its client receiver lands with the
 * fabric waypoint hop.</p>
 ^/
public final class ModNetwork {

    private ModNetwork() {
    }

    /** Called from the fabric entrypoint. ^/
    public static void register() {
        PayloadTypeRegistry.playC2S().register(ReleaseRecallC2S.TYPE, ReleaseRecallC2S.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(UnreachableRecallS2C.TYPE, UnreachableRecallS2C.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ReleaseRecallC2S.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            org.bitwisemadness.pseudocore.curios.hotkey.ReleaseRecallAction.handle(player);
        });
    }
}
*///?}
