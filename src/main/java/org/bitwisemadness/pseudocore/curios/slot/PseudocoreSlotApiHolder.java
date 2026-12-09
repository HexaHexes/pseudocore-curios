package org.bitwisemadness.pseudocore.curios.slot;

/**
 * The slot adapter holder: the entrypoint wires the right adapter at
 * construction (CuriosSlotApi when Curios is loaded, AccessoriesSlotApi
 * when Accessories is loaded), and every caller reads through
 * {@link #get()} without knowing which slot system is underneath.
 *
 * <p>Held in a static field because the adapter is set once at mod
 * construction and never changes - there is no reason to pass it through
 * every constructor.</p>
 */
public final class PseudocoreSlotApiHolder {

    private static PseudocoreSlotApi api;

    private PseudocoreSlotApiHolder() {
    }

    /** The wired adapter. Callers must not invoke before the entrypoint runs. */
    public static PseudocoreSlotApi get() {
        if (api == null) {
            throw new IllegalStateException("PseudocoreSlotApi not wired - the entrypoint must call set() first");
        }
        return api;
    }

    /** Called by the entrypoint at construction to wire the adapter. */
    public static void set(PseudocoreSlotApi adapter) {
        api = adapter;
    }
}
