//? if neoforge {
package org.bitwisemadness.pseudocore.curios.linkage;

import java.util.Iterator;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/**
 * The linkage API (#8): three sides of one identity - a stamp on the core, a
 * tag on the mob, a record in the player's attachment - plus the record
 * lifecycle (#18).
 *
 * <p>The tag rides the mob's persistent data, so it survives chunk unloads
 * and travels with the entity's saved NBT; the attachment rides the player
 * and survives death ({@code copyOnDeath}); the stamp rides the core and
 * survives inventory moves and, pending verification, Gear Evolution.</p>
 */
public final class LinkageManager {

    private static final String TAG_KEY = "pseudocore_curios_linkage";
    private static final String TAG_LINKAGE = "linkage";
    private static final String TAG_OWNER = "owner";

    private LinkageManager() {
    }

    /**
     * Called from the release listener: stamps the core, tags the mob, and
     * records the sighting in the releasing player's attachment. Returns the
     * linkage UUID shared by all three sides.
     *
     * <p>Releases without a player context (a dispenser firing a core) have
     * no attachment to record into and are deliberately not tracked - recall
     * and death-preserve are player features.</p>
     */
    public static UUID remember(Player releaser, ItemStack core, Entity mob) {
        UUID linkage = UUID.randomUUID();
        core.set(ModLinkageComponents.LINKAGE.get(), linkage);

        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_LINKAGE, linkage.toString());
        tag.putString(TAG_OWNER, releaser.getUUID().toString());
        mob.getPersistentData().put(TAG_KEY, tag);

        record(releaser, mob, linkage);

        // #18: the cap keeps insertion order, so the head is the oldest.
        var map = ModAttachments.of(releaser);
        while (map.size() > ModAttachments.MAX_LINKAGES) {
            Iterator<String> oldest = map.keySet().iterator();
            if (!oldest.hasNext()) {
                break;
            }
            String evicted = oldest.next();
            oldest.remove();
            PseudocoreCuriosConstants.LOGGER.debug("Evicted oldest linkage {} (cap {})",
                    evicted, ModAttachments.MAX_LINKAGES);
        }
        return linkage;
    }

    /**
     * Write or refresh the player's record for a tagged mob - the release
     * sighting and the chunk-unload refresh share this, so the record always
     * holds the entity's freshest reachable position.
     */
    public static void record(Player owner, Entity mob, UUID linkage) {
        var position = mob.position();
        ModAttachments.of(owner).put(linkage.toString(), LinkageRecord.of(
                mob.level().dimension().location(), mob.getUUID().toString(),
                position.x, position.y, position.z, mob.getName().getString()));
    }

    /** The mob's linkage UUID from its tag, or null when untagged. */
    public static UUID taggedLinkage(Entity mob) {
        CompoundTag tag = tagOf(mob);
        return tag == null ? null : UUID.fromString(tag.getString(TAG_LINKAGE));
    }

    /** The player who released the tagged mob, or null when untagged. */
    public static UUID taggedOwner(Entity mob) {
        CompoundTag tag = tagOf(mob);
        return tag == null ? null : UUID.fromString(tag.getString(TAG_OWNER));
    }

    /** The stored record for a linkage, or null when evicted/unknown. */
    public static LinkageRecord find(Player player, UUID linkage) {
        return linkage == null ? null : ModAttachments.of(player).get(linkage.toString());
    }

    /**
     * Drop a record (#18: recall success and death-preserve both consume
     * theirs). The core's stamp and - if the mob still exists - its tag are
     * deliberately untouched: only the player-facing record is forgotten.
     */
    public static void forget(Player player, UUID linkage) {
        if (linkage != null) {
            ModAttachments.of(player).remove(linkage.toString());
        }
    }

    private static CompoundTag tagOf(Entity mob) {
        CompoundTag tag = mob.getPersistentData();
        return tag.contains(TAG_KEY) ? tag.getCompound(TAG_KEY) : null;
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios.linkage;

import java.util.Iterator;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.bitwisemadness.pseudocore.curios.shared.PseudocoreCuriosConstants;

/^*
 * The linkage API (#8): three sides of one identity - a stamp on the core, a
 * tag on the mob, a record in the player's store - plus the record
 * lifecycle (#18).
 *
 * <p>The tag rides vanilla's entity scoreboard tags, so it survives chunk
 * unloads and travels with the entity's saved NBT - the same persistence
 * the neoforge persistent-data compound gets, through the one vanilla API
 * both loaders share. The store rides the player (by UUID), and survives
 * death for free (see ModAttachments); the stamp rides the core and
 * survives inventory moves.</p>
 ^/
public final class LinkageManager {

    private static final String TAG_LINKAGE_PREFIX = "pseudocore_curios_linkage:";
    private static final String TAG_OWNER_PREFIX = "pseudocore_curios_owner:";

    private LinkageManager() {
    }

    /**
     * Called from the release listener: stamps the core, tags the mob, and
     * records the sighting in the releasing player's store. Returns the
     * linkage UUID shared by all three sides.
     *
     * <p>Releases without a player context (a dispenser firing a core) have
     * no store to record into and are deliberately not tracked - recall
     * and death-preserve are player features.</p>
     ^/
    public static UUID remember(Player releaser, ItemStack core, Entity mob) {
        UUID linkage = UUID.randomUUID();
        core.set(ModLinkageComponents.LINKAGE.get(), linkage);

        mob.removeTag(tagged(mob, TAG_LINKAGE_PREFIX));
        mob.removeTag(tagged(mob, TAG_OWNER_PREFIX));
        mob.addTag(TAG_LINKAGE_PREFIX + linkage);
        mob.addTag(TAG_OWNER_PREFIX + releaser.getUUID());

        record(releaser, mob, linkage);

        // #18: the cap keeps insertion order, so the head is the oldest.
        var map = ModAttachments.of(releaser);
        while (map.size() > ModAttachments.MAX_LINKAGES) {
            Iterator<String> oldest = map.keySet().iterator();
            if (!oldest.hasNext()) {
                break;
            }
            String evicted = oldest.next();
            oldest.remove();
            PseudocoreCuriosConstants.LOGGER.debug("Evicted oldest linkage {} (cap {})",
                    evicted, ModAttachments.MAX_LINKAGES);
        }
        return linkage;
    }

    /**
     * Write or refresh the player's record for a tagged mob - the release
     * sighting and the chunk-unload refresh share this, so the record always
     * holds the entity's freshest reachable position.
     ^/
    public static void record(Player owner, Entity mob, UUID linkage) {
        var position = mob.position();
        ModAttachments.of(owner).put(linkage.toString(), LinkageRecord.of(
                mob.level().dimension().location(), mob.getUUID().toString(),
                position.x, position.y, position.z, mob.getName().getString()));
    }

    /** The mob's linkage UUID from its tag, or null when untagged. ^/
    public static UUID taggedLinkage(Entity mob) {
        return prefixedUuid(mob, TAG_LINKAGE_PREFIX);
    }

    /** The player who released the tagged mob, or null when untagged. ^/
    public static UUID taggedOwner(Entity mob) {
        return prefixedUuid(mob, TAG_OWNER_PREFIX);
    }

    /** The stored record for a linkage, or null when evicted/unknown. ^/
    public static LinkageRecord find(Player player, UUID linkage) {
        return linkage == null ? null : ModAttachments.of(player).get(linkage.toString());
    }

    /**
     * Drop a record (#18: recall success and death-preserve both consume
     * theirs). The core's stamp and - if the mob still exists - its tag are
     * deliberately untouched: only the player-facing record is forgotten.
     ^/
    public static void forget(Player player, UUID linkage) {
        if (linkage != null) {
            ModAttachments.of(player).remove(linkage.toString());
        }
    }

    /** The mob's first tag with this prefix's payload, or null when absent. ^/
    private static UUID prefixedUuid(Entity mob, String prefix) {
        for (String tag : mob.getTags()) {
            if (tag.startsWith(prefix)) {
                try {
                    return UUID.fromString(tag.substring(prefix.length()));
                } catch (IllegalArgumentException malformed) {
                    return null;
                }
            }
        }
        return null;
    }

    /** The mob's existing tag with this prefix, or the prefix itself. ^/
    private static String tagged(Entity mob, String prefix) {
        for (String tag : mob.getTags()) {
            if (tag.startsWith(prefix)) {
                return tag;
            }
        }
        return prefix;
    }
}
*///?}
