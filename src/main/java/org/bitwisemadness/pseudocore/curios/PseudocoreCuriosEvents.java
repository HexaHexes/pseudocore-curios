//? if neoforge {
package org.bitwisemadness.pseudocore.curios;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.bitwisemadness.abilitycore.api.MasteryAwards;
import org.bitwisemadness.abilitycore.api.MasteryTrigger;
import org.bitwisemadness.pseudocore.curios.compat.AbilityCoreBridge;
import org.bitwisemadness.pseudocore.curios.hotkey.ReleaseRecallAction;
import org.bitwisemadness.pseudocore.curios.linkage.LinkageManager;
import org.bitwisemadness.pseudocore.event.PseudocoreReleaseEvent;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/**
 * Server-side wiring for linkage tracking and the press triggers (#8, #34).
 *
 * <p>Three listeners, all thin: the release listener stamps/tags/records
 * through {@link LinkageManager}, the entity-leave listener refreshes a
 * tagged mob's record - the chunk-unload hook that keeps the last-known
 * position exact - and the right-click listener runs the air press (#34).
 * All are game-bus listeners, routed automatically by
 * {@code AutomaticEventSubscriber} as in the base repo.</p>
 */
@EventBusSubscriber(modid = PseudocoreCuriosConstants.MOD_ID)
public final class PseudocoreCuriosEvents {

    private PseudocoreCuriosEvents() {
    }

    /** One integration point (pseudocore #106): stamp, tag, record. */
    @SubscribeEvent
    public static void onRelease(PseudocoreReleaseEvent event) {
        if (event.releaser() == null) {
            // Dispenser-style releases have no attachment home; not tracked.
            return;
        }
        LinkageManager.remember(event.releaser(), event.stack(), event.released());
    }

    /**
     * A tagged mob leaving the level: at chunk unload this is the last moment
     * it is reachable, so its final position is recorded - which is what makes
     * the loaded-chunks-only recall's unreachable message accurate (#8, #12).
     * Plain removals (deaths) re-record the same position harmlessly; the
     * death-side features handle those separately.
     */
    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        Entity mob = event.getEntity();
        java.util.UUID linkage = LinkageManager.taggedLinkage(mob);
        if (linkage == null || !(event.getLevel() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }
        java.util.UUID owner = LinkageManager.taggedOwner(mob);
        if (owner == null) {
            return;
        }
        ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(owner);
        if (player != null) {
            LinkageManager.record(player, mob, linkage);
        }
    }

    /**
     * Right-click with a core in hand (#34): the air-click equivalent of the
     * hotkey, for a core that is <b>not</b> (or not only) in the Curios slot.
     * The same event-driven shape as the base's own capture listener - no
     * mixin, and no inheritance problem (the hotkey path could inject where
     * {@code Item.use} is <i>declared</i>; this cannot target the subclass
     * for a method it does not override).
     *
     * <p>Scope: both lines (#48). The gate is
     * {@link ReleaseRecallAction#isCore}, the namespace-based predicate the
     * hotkey path uses - this listener originally gated on
     * {@code instanceof PseudocoreItem}, which silently excluded the entire
     * dragon line ({@code DragonPseudocoreItem} extends IaF's horn item, not
     * {@code PseudocoreItem}), and #34's "dragon cores need a
     * pseudocore-side hook" note turned out to need nothing more than the
     * check the hotkey already had.</p>
     *
     * <p>Both sides cancel with SUCCESS (the click is consumed, the arm
     * swings); only the server runs the press, which carries the shared
     * cooldown with the hotkey - one player, one throttle, whichever
     * trigger they use. Either hand works (#51): the main-hand event, when
     * claimed, stops vanilla from attempting the offhand use at all, so one
     * click is at most one press. Right-clicking a block face that the
     * base's {@code useOn} consumes never reaches this event (the client
     * sends only the block interaction), so the two release paths cannot
     * both run on one click.</p>
     */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        // Both hands (#51): the event's stack IS the clicked hand's stack, so nothing else
        // distinguishes them. No double press with cores in both hands - the main-hand event
        // cancels with SUCCESS first and vanilla never attempts the offhand use.
        if (!ReleaseRecallAction.isCore(event.getItemStack().getItem())) {
            return;
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.isShiftKeyDown()) {
                // The clear gesture (#15) outranks the press while sneaking:
                // same stack, different verb.
                org.bitwisemadness.pseudocore.curios.hotkey.ClearCoreAction
                        .handle(player, event.getItemStack());
                return;
            }
            var refusal = ReleaseRecallAction.press(player, event.getItemStack());
            if (refusal == null) {
                // the air press never enters core's pipeline - award here;
                // a null refusal is the press having happened (REQ-CORE-12)
                MasteryAwards.award(player, AbilityCoreBridge.PRESS_ID,
                        MasteryTrigger.ACTIVATION);
            }
        }
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.bitwisemadness.pseudocore.curios.hotkey.ClearCoreAction;
import org.bitwisemadness.pseudocore.curios.hotkey.ReleaseRecallAction;
import org.bitwisemadness.pseudocore.curios.linkage.LinkageManager;
import org.bitwisemadness.pseudocore.event.PseudocoreReleaseEvent;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/^*
 * Server-side wiring for linkage tracking and the press triggers (#8, #34)
 * on fabric: the same three listeners through this loader's seams.
 *
 * <p>The release listener registers on the parent's fabric release event
 * (the same three-sided stamp/tag/record sequence); the unload listener is
 * fabric's entity-unload event, which fires exactly at the chunk-unload
 * moment the refresh needs; and the air click rides {@code UseItemCallback},
 * which - like the hotkey's entity hook - fires before the vanilla flow
 * consumes the click.</p>
 *
 * <p>The air click is server-side only: a consumed client result would stop
 * the use packet from ever reaching the server, the same packet discipline
 * the entity hook already applies. The mastery award does not ride this side
 * yet (ability-core's fabric build has no API surface in its Phase 1).</p>
 ^/
public final class PseudocoreCuriosEvents {

    private PseudocoreCuriosEvents() {
    }

    /** Called from the fabric entrypoint. ^/
    public static void register() {
        PseudocoreReleaseEvent.EVENT.register(PseudocoreCuriosEvents::onRelease);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_UNLOAD
                .register(PseudocoreCuriosEvents::onEntityUnload);
        net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT
                .register(PseudocoreCuriosEvents::onRightClickItem);
    }

    /** One integration point (pseudocore #106): stamp, tag, record. ^/
    private static void onRelease(PseudocoreReleaseEvent event) {
        if (event.releaser() == null) {
            // Dispenser-style releases have no store to record into; not tracked.
            return;
        }
        LinkageManager.remember(event.releaser(), event.stack(), event.released());
    }

    /**
     * A tagged mob unloading: the same last-moment refresh as the neoforge
     * entity-leave listener - this is what keeps the loaded-chunks-only
     * recall's unreachable message accurate (#8, #12).
     ^/
    private static void onEntityUnload(Entity mob, net.minecraft.server.level.ServerLevel serverLevel) {
        UUID linkage = LinkageManager.taggedLinkage(mob);
        if (linkage == null) {
            return;
        }
        UUID owner = LinkageManager.taggedOwner(mob);
        if (owner == null) {
            return;
        }
        ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(owner);
        if (player != null) {
            LinkageManager.record(player, mob, linkage);
        }
    }

    /**
     * Right-click with a core in hand (#34): the air-click equivalent of the
     * hotkey. The same gates as the neoforge listener - the namespace-based
     * {@code isCore} predicate (#48), the sneak-priority clear gesture (#15),
     * the shared cooldown - minus the mastery funnel (2e-2's note).
     ^/
    private static net.minecraft.world.InteractionResultHolder<ItemStack> onRightClickItem(
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.level.Level world,
            net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!ReleaseRecallAction.isCore(stack.getItem())) {
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        }
        if (world.isClientSide()) {
            // The packet discipline: a consumed client result would stop the
            // use packet from reaching the server.
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (serverPlayer.isShiftKeyDown()) {
            // The clear gesture (#15) outranks the press while sneaking.
            ClearCoreAction.handle(serverPlayer, stack);
            return net.minecraft.world.InteractionResultHolder.success(stack);
        }
        var refusal = ReleaseRecallAction.press(serverPlayer, stack);
        return refusal == null
                ? net.minecraft.world.InteractionResultHolder.success(stack)
                : net.minecraft.world.InteractionResultHolder.pass(stack);
    }
}
*///?}
