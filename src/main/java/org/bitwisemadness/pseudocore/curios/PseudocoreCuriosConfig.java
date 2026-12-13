//? if neoforge {
package org.bitwisemadness.pseudocore.curios;

import java.util.List;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * This addon's server config (#14): the death-preserve switches.
 *
 * <p>SERVER type deliberately: these gate what happens to dying mobs and
 * which inventories may be touched - gameplay rules a server owner sets,
 * never client preferences. The client-only tint preference lives in
 * pseudocore's own client config, not here.</p>
 *
 * <p>The widening rule the issue locks: {@code deathSaveAllowNonSlotCores}
 * and {@code deathSaveSearchCorpses} widen <b>where the search looks</b>,
 * never what may be written - the linkage identity stays absolute, only
 * the core that released the mob can receive it.</p>
 */
public final class PseudocoreCuriosConfig {

    public static final Common COMMON;
    public static final ModConfigSpec COMMON_SPEC;

    static {
        final var pair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON = pair.getLeft();
        COMMON_SPEC = pair.getRight();
    }

    private PseudocoreCuriosConfig() {
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, COMMON_SPEC);
    }

    /** The damage types that trigger preservation; empty = save from nothing. */
    public static boolean damageSourceAllowed(String typeId) {
        try {
            return COMMON.deathSaveDamageSources.get().contains(typeId);
        } catch (RuntimeException notLoadedYet) {
            return false;
        }
    }

    /** May the search widen beyond the Curios slot into the inventory? */
    public static boolean allowNonSlotCores() {
        try {
            return COMMON.deathSaveAllowNonSlotCores.get();
        } catch (RuntimeException notLoadedYet) {
            return false;
        }
    }

    /** May the search also look inside the owner's corpse (Corpse mod)? */
    public static boolean searchCorpses() {
        try {
            return COMMON.deathSaveSearchCorpses.get();
        } catch (RuntimeException notLoadedYet) {
            return false;
        }
    }

    /**
     * What the clear gesture does to a filled core (#15); fail-open to
     * {@link ClearActionMode#RELEASE} - the destructive path is only ever
     * reached by an explicit, valid config value.
     */
    public static org.bitwisemadness.pseudocore.curios.hotkey.ClearActionMode clearAction() {
        try {
            return org.bitwisemadness.pseudocore.curios.hotkey.ClearActionMode
                    .parse(COMMON.filledCoreClearAction.get());
        } catch (RuntimeException notLoadedYet) {
            return org.bitwisemadness.pseudocore.curios.hotkey.ClearActionMode.RELEASE;
        }
    }

    public static final class Common {
        public final ModConfigSpec.ConfigValue<List<? extends String>> deathSaveDamageSources;
        public final ModConfigSpec.BooleanValue deathSaveAllowNonSlotCores;
        public final ModConfigSpec.BooleanValue deathSaveSearchCorpses;
        public final ModConfigSpec.ConfigValue<String> filledCoreClearAction;

        public Common(ModConfigSpec.Builder builder) {
            builder.push("deathSave");
            deathSaveDamageSources = builder
                    .comment(
                            "The damage types that may trigger preservation, as registry ids.",
                            "Only these sources are ever intercepted; everything else kills",
                            "normally by omission - void stays lethal unless listed here.",
                            "Empty list = preserve from nothing even when enabled.")
                    .defineList("damageSources",
                            List.of("minecraft:mob_attack", "minecraft:player_attack"),
                            entry -> entry instanceof String s && s.contains(":"));
            deathSaveAllowNonSlotCores = builder
                    .comment(
                            "Widen the core SEARCH beyond the Curios slot to the player's",
                            "inventory (hotbar included; offhand and armor excluded). This",
                            "widens where the search looks, never what may be written:",
                            "only the linkage-matching core ever receives the mob.")
                    .define("allowNonSlotCores", false);
            deathSaveSearchCorpses = builder
                    .comment(
                            "Also search the origin player's corpse inventory (the Corpse",
                            "mod). Dead config without Corpse installed - gated by mod",
                            "presence at runtime too.")
                    .define("searchCorpses", true);
            filledCoreClearAction = builder
                    .comment(
                            "What sneak + right-click on air does to a FILLED core (#15):",
                            "'release' (default): the mob spawns at your feet - the same",
                            "result as the hotkey release. 'destroy': the stored NBT is",
                            "deleted after a second sneak-click within 5 seconds, so a",
                            "stray gesture can never eat a dragon. Any other value",
                            "behaves as 'release'. A core holding only preserved death",
                            "data is wiped instantly regardless of this setting - that",
                            "is the record's explicit exit.")
                    .define("filledCoreClearAction", "release");
            builder.pop();
        }
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios;

import org.bitwisemadness.pseudocore.curios.hotkey.ClearActionMode;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/^*
 * The fabric twin of the neoforge config: the same accessor surface,
 * backed by the shipped defaults and overridable through
 * {@code config/pseudocore_curios.json} - a flat, primitive-only file read
 * once at init (the entrypoint's register call), whose every key is
 * optional and whose every malformed or absent answer falls back to the
 * same default the neoforge read produces. Fail-open parity: the neoforge
 * read answers with the defaults whenever the config has not loaded, and
 * this side does the same whenever the file is absent, unreadable or
 * wrong.
 *
 * <p>The defaults are not arbitrary: {@code clearAction} fail-opens to
 * RELEASE (the destructive path is only ever reached by an explicit, valid
 * value), and the death-save block mirrors the neoforge TOML's shipped
 * defaults.</p>
 ^/
public final class PseudocoreCuriosConfig {

    private static com.google.gson.JsonObject overrides;

    /^*
     * Reads {@code config/pseudocore_curios.json} when present. Every key
     * is optional; an unreadable or malformed file logs and leaves the
     * defaults standing - the config never blocks startup.
     ^/
    public static void register() {
        try {
            var path = net.fabricmc.loader.api.FabricLoader.getInstance()
                    .getConfigDir().resolve("pseudocore_curios.json");
            if (!java.nio.file.Files.exists(path)) {
                return;
            }
            try (var reader = java.nio.file.Files.newBufferedReader(path)) {
                overrides = com.google.gson.JsonParser.parseReader(reader)
                        .getAsJsonObject();
            }
            PseudocoreCuriosConstants.LOGGER.info(
                    "Loaded the fabric config overrides from {}", path);
        } catch (Exception configNoise) {
            PseudocoreCuriosConstants.LOGGER.warn(
                    "Could not read the fabric config overrides; the defaults stand: {}",
                    configNoise.toString());
        }
    }

    private static String stringKey(String key) {
        var value = overrides == null ? null : overrides.get(key);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    private static boolean booleanKey(String key, boolean fallback) {
        var value = overrides == null ? null : overrides.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsBoolean();
    }

    /^* What the clear gesture does to a filled core (#15): the default. ^/
    public static ClearActionMode clearAction() {
        String raw = stringKey("clearAction");
        return raw == null ? ClearActionMode.RELEASE : ClearActionMode.parse(raw);
    }

    /^* The damage types that trigger preservation; empty = save from nothing. ^/
    public static boolean damageSourceAllowed(String typeId) {
        var value = overrides == null ? null : overrides.get("deathSaveDamageSources");
        if (value != null && value.isJsonArray()) {
            for (var entry : value.getAsJsonArray()) {
                if (entry.getAsString().equals(typeId)) {
                    return true;
                }
            }
            return false;
        }
        // The neoforge config's shipped defaults, mirrored: mob and player
        // melee attacks only - void and friends stay lethal by omission.
        return java.util.List.of("minecraft:mob_attack", "minecraft:player_attack")
                .contains(typeId);
    }

    /^* May the search widen beyond the addon's slot into the inventory? ^/
    public static boolean allowNonSlotCores() {
        // The neoforge default: slot-only - the widening is opt-in there too.
        return booleanKey("deathSaveAllowNonSlotCores", false);
    }

    /^*
     * May the search also look inside the owner's corpse? The Corpse mod
     * ships no fabric build at all (its CurseForge file list carries neoforge
     * and forge jars only), so this leg is absent on this loader: always
     * false, and the caller drops the leg entirely.
     ^/
    public static boolean searchCorpses() {
        return false;
    }

    private PseudocoreCuriosConfig() {
    }
}

*///?}
