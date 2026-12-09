package org.bitwisemadness.pseudocore.curios.shared;

import net.minecraft.world.entity.player.Player;

/**
 * The active-core slot index accessor, extracted from ModAttachments into
 * a slot-neutral interface. The neoforge implementation reads from the
 * synced player attachment; the fabric implementation reads from NBT or
 * a holding map.
 */
public final class ActiveCoreIndex {

    private ActiveCoreIndex() {
    }

    /**
     * The stored active-core selection for this player. Server-authoritative
     * (synced by the slot system's own sync). Pure read — never rewritten
     * by looking at it.
     */
    public static int get(Player player) {
        // Delegates to the slot adapter's implementation.
        // On neoforge: ModAttachments.activeCoreIndex(player)
        // On fabric: the NBT/holding-map implementation
        return ModAttachmentsDelegate.activeCoreIndex(player);
    }

    /**
     * The delegate: set by the entrypoint at construction (the neoforge
     * entrypoint wires the attachment-based read, the fabric entrypoint
     * wires the NBT-based read).
     */
    public static class ModAttachmentsDelegate {
        private static java.util.function.ToIntFunction<Player> delegate;

        public static void set(java.util.function.ToIntFunction<Player> d) {
            delegate = d;
        }

        public static int activeCoreIndex(Player player) {
            if (delegate == null) {
                return 0;
            }
            return delegate.applyAsInt(player);
        }
    }
}
