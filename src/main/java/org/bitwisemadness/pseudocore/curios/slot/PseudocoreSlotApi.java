package org.bitwisemadness.pseudocore.curios.slot;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * The mod's slot abstraction: what it needs from a slot system (Curios,
 * Accessories, or any future carrier), stated in the mod's own terms.
 *
 * <p>Every caller goes through this interface — the Curios-specific code
 * lives in {@link CuriosSlotApi} and the Accessories-specific code in
 * {@link AccessoriesSlotApi} (Phase 2). The entrypoint wires whichever
 * adapter matches the loaded slot mod, and the rest of the mod is
 * slot-system-agnostic.</p>
 *
 * <p>The interface is intentionally small: the mod reads slot stacks (to
 * know what cores the player carries) and listens for slot changes (to
 * re-seed the ability-hotbar bridge and refresh the linkage). It does not
 * manage the slot inventory — the slot system does that.</p>
 */
public interface PseudocoreSlotApi {

    /**
     * The live stack at the given slot index for the given entity, or
     * {@code ItemStack.EMPTY} when the slot is empty (or the entity has no
     * such slot). Works on both sides: the slot system syncs slot contents
     * to the client, so the client-side read is a local lookup.
     *
     * @param entity the player (or other slot-bearing entity)
     * @param index  the zero-based slot index within this mod's slot
     * @return the stack in that slot, or {@code ItemStack.EMPTY}
     */
    ItemStack getSlotStack(LivingEntity entity, int index);

    /**
     * The number of slots this mod's slot type provides. A constant
     * (the party-of-six, #71) — the bar's cells, the death search and
     * the gametests all lay out exactly this many slots, and none of
     * them should read slot-system data to learn the number.
     */
    int slotCount();

    /**
     * The slot type identifier this mod registers (e.g. {@code "pseudocore"}).
     * Used by the equip/unequip listener to filter changes to this mod's
     * slots only.
     */
    String slotId();

    /**
     * Whether the entity actually has this mod's slot registered. When
     * {@code false}, the slot system has no entry for the slot id — the
     * caller should distinguish "no slot at all" (a send/sync anomaly)
     * from "slot exists but empty" (a normal unequipped state).
     */
    boolean hasSlot(LivingEntity entity);
}
