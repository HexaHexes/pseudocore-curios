//? if neoforge {
package org.bitwisemadness.pseudocore.curios.compat;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/**
 * The ability-hotbar seam's event half (#72): registration at common
 * setup, and re-seeding whenever the bar's content truth changes -
 * player login and every Curios content change for <b>our</b> slot.
 * Signatures are vanilla/NeoForge/curios types only (curios is a hard
 * dependency of this addon), and every body starts with the bridge's
 * {@code isLoaded()} gate - the {@code IafHornAccess} rule for
 * subscriber classes, so ability-hotbar stays optional.
 *
 * <p>Routing is not spelled out: {@code AutomaticEventSubscriber}
 * places each listener from its event type - {@code FMLCommonSetupEvent}
 * on the mod bus, the rest on the game bus.</p>
 */
@EventBusSubscriber(modid = PseudocoreCuriosConstants.MOD_ID)
public final class CuriosBarEvents {

    private CuriosBarEvents() {
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (CuriosBarBridge.isLoaded()) {
            CuriosBarBridge.register();
        }
    }

    /** Login seeds the bar before the player can wheel to it (#72). */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (CuriosBarBridge.isLoaded() && event.getEntity() instanceof ServerPlayer player) {
            CuriosBarBridge.seed(player);
        }
    }

    /**
     * Curios is the source of truth (#72): equip/unequip re-derives the
     * whole bar (a cheap idempotent overwrite). Filtered to our slot's
     * identifier - every other curios slot in the game also fires this
     * event, and we must never seed from someone else's changes.
     */
    @SubscribeEvent
    public static void onCurioChange(CurioChangeEvent event) {
        if (!CuriosBarBridge.isLoaded()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (PseudocoreCuriosConstants.SLOT_ID.equals(event.getIdentifier())) {
            CuriosBarBridge.seed(player);
        }
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios.compat;

import io.wispforest.accessories.api.events.AccessoryChangeCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/^*
 * The ability-hotbar seam's event half (#72) on fabric: the login and the
 * content-change seeds. Accessories has no mod bus - the listeners
 * register explicitly from the entrypoint ({@code register()}), and the
 * content-change event is Accessories' diff-based
 * {@link AccessoryChangeCallback} (fired from a {@code LivingEntity.tick}
 * mixin, server-side only, up to one tick behind Curios' immediate push -
 * the seed is an idempotent overwrite, so the latency is invisible).
 * Every body starts with the bridge's {@code isLoaded()} gate - the
 * {@code IafHornAccess} rule, so ability-hotbar stays optional.
 ^/
public final class CuriosBarEvents {

    private CuriosBarEvents() {
    }

    /^* Called from the fabric entrypoint at init, after the bridge's register. ^/
    public static void register() {
        // The login seed (the PlayerLoggedInEvent analogue): the bar is
        // seeded before the player can wheel to it (#72).
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (CuriosBarBridge.isLoaded()) {
                CuriosBarBridge.seed(handler.getPlayer());
            }
        });
        // The content-change seed (the CurioChangeEvent analogue):
        // equip/unequip re-derives the whole bar. Filtered to our slot
        // group's name - never seed from someone else's changes.
        AccessoryChangeCallback.EVENT.register((previous, current, reference, stateChange) -> {
            if (!CuriosBarBridge.isLoaded()) {
                return;
            }
            if (!PseudocoreCuriosConstants.SLOT_ID.equals(reference.slotName())) {
                return;
            }
            if (reference.entity() instanceof net.minecraft.server.level.ServerPlayer player) {
                CuriosBarBridge.seed(player);
            }
        });
    }
}
*/
//?}
