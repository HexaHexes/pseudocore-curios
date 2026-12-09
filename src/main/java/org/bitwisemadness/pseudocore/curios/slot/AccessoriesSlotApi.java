package org.bitwisemadness.pseudocore.curios.slot;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * The Accessories implementation of {@link PseudocoreSlotApi} (fabric node).
 * The method bodies are stubs pending the Accessories API integration
 * (the Loom build resolves the Accessories jar, and the API surface is
 * available for the real implementation).
 */
public final class AccessoriesSlotApi implements PseudocoreSlotApi {

    private final String slotId;
    private final int slotCount;

    public AccessoriesSlotApi(String slotId, int slotCount) {
        this.slotId = slotId;
        this.slotCount = slotCount;
    }

    @Override
    public ItemStack getSlotStack(LivingEntity entity, int index) {
        // Phase 2b: implement with the Accessories API
        return ItemStack.EMPTY;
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
        // Phase 2b: implement with the Accessories API
        return false;
    }
}
