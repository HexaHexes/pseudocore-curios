package org.bitwisemadness.pseudocore.curios;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.bitwisemadness.pseudocore.curios.linkage.ModAttachments;
import org.bitwisemadness.pseudocore.curios.slot.PseudocoreSlotApiHolder;
import org.bitwisemadness.pseudocore.curios.slot.PseudocoreSlotApi;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;
import org.bitwisemadness.pseudocore.curios.shared.ActiveCoreIndex;

/**
 * The active core (#71): which of the six slots the press acts
 * on and the bar frames. The selection is server-authoritative
 * (a synced player attachment, see {@link ModAttachments}), but resolution
 * is a pure read - raw index clamped to the live slot count, falling back
 * to the first non-empty slot, so removing the active core can never
 * strand the selection on an empty one.
 *
 * <p>Resolution lives here rather than in the press so every consumer -
 * the hotkey, the ability bridge, the death search, the client strip -
 * derives the <b>same</b> slot from the same state, and the pure
 * {@link #resolveIndex(List, int)} core needs no player, no slot
 * lookup and no side.</p>
 *
 * <p>Slot-system-agnostic: the slot stacks come from
 * {@link PseudocoreSlotApi#getSlotStack}, which delegates to whichever
 * slot adapter the entrypoint wired (Curios on neoforge/forge,
 * Accessories on fabric).</p>
 */
public final class ActiveCore {

    private ActiveCore() {
    }

    /**
     * The live slot stacks for this addon's slot as a plain list, or an
     * empty list when the player has no such slot. Works on both sides:
     * the slot system syncs the slot contents to the owning client.
     */
    public static List<ItemStack> stacks(Player player) {
        var api = PseudocoreSlotApiHolder.get();
        // Null when the slot doesn't exist at all (the old IDynamicStackHandler
        // returned null here too) â€” the callers' null checks distinguish
        // "no slot" from "slot exists but empty".
        if (!api.hasSlot(player)) {
            return null;
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < api.slotCount(); i++) {
            stacks.add(api.getSlotStack(player, i));
        }
        return stacks;
    }

    /**
     * The slot a press acts on (#71): the stored selection clamped to the
     * live slot count, falling back to the first non-empty slot when that
     * selection points at an emptied slot, and -1 only when every slot is
     * empty. Read-time resolution - the stored selection is never rewritten
     * by looking at it.
     *
     * @param stacks   the live slot stacks
     * @param rawIndex the stored selection, before clamping
     */
    public static int resolveIndex(List<ItemStack> stacks, int rawIndex) {
        int slots = stacks.size();
        if (slots <= 0) {
            return -1;
        }
        int active = Math.min(Math.max(rawIndex, 0), slots - 1);
        if (!stacks.get(active).isEmpty()) {
            return active;
        }
        for (int i = 0; i < slots; i++) {
            if (!stacks.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    /** {@link #resolveIndex(List, int)} for a player: live stacks + stored selection. */
    public static int resolveIndex(Player player) {
        List<ItemStack> stacks = stacks(player);
        return stacks.isEmpty() ? -1 : resolveIndex(stacks, ActiveCoreIndex.get(player));
    }

    /** The stack the press acts on, or EMPTY when no slot holds anything (#71). */
    public static ItemStack resolveStack(Player player) {
        List<ItemStack> stacks = stacks(player);
        if (stacks.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int index = resolveIndex(stacks, ActiveCoreIndex.get(player));
        return index < 0 ? ItemStack.EMPTY : stacks.get(index);
    }

    /** One slot's stack, EMPTY when out of range or the slot is missing (#71). */
    public static ItemStack slotStack(Player player, int slot) {
        List<ItemStack> stacks = stacks(player);
        if (slot < 0 || slot >= stacks.size()) {
            return ItemStack.EMPTY;
        }
        return stacks.get(slot);
    }
}