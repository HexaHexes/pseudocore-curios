//? if neoforge {
package org.bitwisemadness.pseudocore.curios.slot;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * The Curios implementation of {@link PseudocoreSlotApi}: reads the slot
 * stacks from the Curios inventory handler. The only class in the mod that
 * imports the Curios API (besides the CurioChangeEvent subscriber in
 * {@code CuriosBarEvents}, which also routes through this adapter).
 *
 * <p>On fabric, this class conditions out (Curios doesn't ship there) and
 * {@link AccessoriesSlotApi} takes its place (Phase 2).</p>
 */
public final class CuriosSlotApi implements PseudocoreSlotApi {

    private final String slotId;
    private final int slotCount;

    /**
     * @param slotId    the Curios slot identifier (e.g. {@code "pseudocore"})
     * @param slotCount the slot capacity (e.g. {@code 6})
     */
    public CuriosSlotApi(String slotId, int slotCount) {
        this.slotId = slotId;
        this.slotCount = slotCount;
    }

    @Override
    public ItemStack getSlotStack(LivingEntity entity, int index) {
        var handler = CuriosApi.getCuriosInventory(entity)
                .map(inventory -> inventory.getCurios().get(slotId))
                .orElse(null);
        if (handler == null) {
            return ItemStack.EMPTY;
        }
        var stacks = handler.getStacks();
        if (index < 0 || index >= stacks.getSlots()) {
            return ItemStack.EMPTY;
        }
        return stacks.getStackInSlot(index);
    }

    @Override
    public int slotCount() {
        return slotCount;
    }

    @Override
    public String slotId() {
        return slotId;
    }

    @Override
    public boolean hasSlot(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .map(inventory -> inventory.getCurios().containsKey(slotId))
                .orElse(false);
    }
}
//?}
