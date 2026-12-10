//? if fabric {
/*package org.bitwisemadness.pseudocore.curios.slot;

import io.wispforest.accessories.api.AccessoriesCapability;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/^*
 * The Accessories implementation of {@link PseudocoreSlotApi} (the fabric
 * node): reads the pseudocore slot group's stacks through the entity's
 * Accessories capability. Curios does not ship a 1.21.1-fabric build, so
 * Accessories is the slot system here.
 *
 * <p>Read-only by design, exactly like the Curios adapter: the mod reads
 * what the player equipped and never writes the slot inventory.</p>
 ^/
public final class AccessoriesSlotApi implements PseudocoreSlotApi {

    private final String slotId;
    private final int slotCount;

    public AccessoriesSlotApi(String slotId, int slotCount) {
        this.slotId = slotId;
        this.slotCount = slotCount;
    }

    @Override
    public ItemStack getSlotStack(LivingEntity entity, int index) {
        var capability = AccessoriesCapability.get(entity);
        if (capability == null) {
            return ItemStack.EMPTY;
        }
        var container = capability.getContainers().get(slotId);
        if (container == null) {
            return ItemStack.EMPTY;
        }
        Container accessories = container.getAccessories();
        if (index < 0 || index >= accessories.getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return accessories.getItem(index);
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
        var capability = AccessoriesCapability.get(entity);
        return capability != null && capability.getContainers().containsKey(slotId);
    }
}

*///?}
