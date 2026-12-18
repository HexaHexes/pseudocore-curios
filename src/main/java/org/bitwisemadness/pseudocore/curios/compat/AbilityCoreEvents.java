//? if neoforge {
package org.bitwisemadness.pseudocore.curios.compat;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/**
 * The mod-bus half of the ability-core seam (#69): definition
 * registration on core's abilities registry, and handler + availability
 * registration at common setup. Every method's signature is
 * vanilla/NeoForge-only and every body starts with the bridge's
 * {@code isLoaded()} gate, so the optional dependency stays optional -
 * the {@code IafHornAccess} rule for subscriber classes.
 *
 * <p>The bus is not spelled out: {@code AutomaticEventSubscriber} routes
 * each listener from its event type, and both events here are mod-bus
 * events.</p>
 */
@EventBusSubscriber(modid = PseudocoreCuriosConstants.MOD_ID)
public final class AbilityCoreEvents {

    private AbilityCoreEvents() {
    }

    @SubscribeEvent
    public static void onRegisterAbilityRegistry(RegisterEvent event) {
        if (!AbilityCoreBridge.isLoaded()) {
            return;
        }
        // exactly one registry: press's definition and mastery declaration
        // ride core's abilities key - cross-key dispatch is a silent no-op
        // for registration, but a duplicate declaration for mastery
        if (!event.getRegistryKey().equals(
                org.bitwisemadness.abilitycore.registry.AbilityRegistries.ABILITY_REGISTRY_KEY)) {
            return;
        }
        AbilityCoreBridge.registerDefinitions(event);
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (AbilityCoreBridge.isLoaded()) {
            AbilityCoreBridge.registerHandlers();
        }
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios.compat;

/^*
 * The ability-core seam's registration half (#69) on fabric: the
 * definition registration through core's registry carrier's provider
 * seam, and the handler + availability registration - both explicit,
 * both called from the fabric entrypoint. Fabric has no mod bus, so
 * the neoforge listeners' two timings (core's registry-registration
 * moment, then common setup) collapse into one init call: the carrier
 * seam self-installs on first use (core's no-arg {@code register()}
 * is idempotent against an installed carrier), so the registration is
 * safe whenever the entrypoint runs. Every body starts with the
 * bridge's {@code isLoaded()} gate, so the optional dependency stays
 * optional - the {@code IafHornAccess} rule.
 ^/
public final class AbilityCoreEvents {

    private AbilityCoreEvents() {
    }

    /^* Called from the fabric entrypoint at init, after the slot wiring. ^/
    public static void register() {
        if (!AbilityCoreBridge.isLoaded()) {
            return;
        }
        // One registry: press's definition and mastery declaration ride
        // the carrier seam - the entrypoint timing stands in for the
        // neoforge RegisterEvent listener's registry-key filter.
        AbilityCoreBridge.registerDefinitions();
        // The handlers, availability, cooldown, unlock and visibility
        // declarations - the neoforge common-setup listener's body.
        AbilityCoreBridge.registerHandlers();
    }
}

*/
//?}