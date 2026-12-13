//? if neoforge {
package org.bitwisemadness.pseudocore.curios.linkage;

import com.mojang.serialization.Codec;
import java.util.LinkedHashMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.bitwisemadness.pseudocore.curios.shared.ActiveCoreIndex;

/**
 * This addon's per-player attachments: the linkage map (#8) and the
 * active core index (#71).
 *
 * <p>The linkage attachment is registered like any NeoForge data attachment
 * - a codec for persistence plus {@code copyOnDeath()}, which is the
 * load-bearing decision: serializable entity attachments are <b>not</b>
 * copied to the new player on death by default, and every death-side
 * feature (the unreachable message's last-known position, and the
 * death-preserve target search) needs the records exactly while the player
 * is dead. That attachment is deliberately <b>unsynced</b>: the client
 * never reads it directly, it learns positions through the explicit
 * payloads the recall and waypoint flows send.</p>
 *
 * <p>The active core index is the mirror image: persisted and
 * {@code copyOnDeath} too, but <b>synced</b> - the curios bar
 * renders its frame from it, so NeoForge ships it to the owning client on
 * login and on every write ({@code setData} syncs automatically).</p>
 */
public final class ModAttachments {

    /**
     * Cap on tracked linkages per player (#18). Insertion-ordered map, oldest
     * evicted first on overflow - generous enough that no play session hits
     * it, tight enough that months of releases cannot grow the attachment
     * without bound.
     */
    public static final int MAX_LINKAGES = 128;

    /** The attachment's value: linkage UUID -> record, insertion-ordered. */
    public static class LinkageMap extends LinkedHashMap<String, LinkageRecord> {
        public LinkageMap() {
            super(8, 0.75F, false);
        }
    }

    public static final Codec<LinkageMap> LINKAGE_CODEC =
            Codec.unboundedMap(Codec.STRING, LinkageRecord.CODEC).xmap(map -> {
                LinkageMap linkage = new LinkageMap();
                linkage.putAll(map);
                return linkage;
            }, map -> map);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "pseudocore_curios");

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<LinkageMap>> LINKAGE =
            ATTACHMENT_TYPES.register("linkage", () -> AttachmentType.builder(LinkageMap::new)
                    .serialize(LINKAGE_CODEC)
                    .copyOnDeath()
                    .build());

    /**
     * Which of the six Curios slots the press acts on and the selector
     * strip frames (#71): a raw index, clamped and resolved at read time
     * so removing the active core can never strand the selection. Synced
     * to the owning client (the strip renders from it) and copied on
     * death like the linkage map.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ACTIVE_CORE_INDEX =
            ATTACHMENT_TYPES.register("active_core_index",
                    () -> AttachmentType.builder(() -> 0)
                            .serialize(Codec.INT)
                            .copyOnDeath()
                            .sync(ByteBufCodecs.VAR_INT)
                            .build());

    static {
        // The shared read seam (ActiveCoreIndex.get) delegates to the
        // attachment-backed value here; the fabric node wires its own
        // implementation when its target lands (Phase 2c).
        ActiveCoreIndex.ModAttachmentsDelegate.set(ModAttachments::activeCoreIndex);
    }

    private ModAttachments() {
    }

    /** The player's linkage map, creating the attachment on first use. */
    @SuppressWarnings("unchecked")
    public static LinkageMap of(Player player) {
        return (LinkageMap) player.getData(LINKAGE.get());
    }

    /** The stored selection before clamping (#71); see {@code ActiveCore}. */
    public static int activeCoreIndex(Player player) {
        return player.getData(ACTIVE_CORE_INDEX.get());
    }

    /** Stores the selection; NeoForge's attachment sync pushes it to the client (#71). */
    public static void setActiveCoreIndex(ServerPlayer player, int index) {
        player.setData(ACTIVE_CORE_INDEX.get(), index);
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios.linkage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import org.bitwisemadness.pseudocore.curios.shared.ActiveCoreIndex;

/^*
 * The fabric twin of the neoforge attachment pair: the same statics, the
 * same shapes, persisted in one world-level {@code SavedData} store keyed
 * by player UUID. World-level is what buys the neoforge attachment's
 * {@code copyOnDeath} for free - the store never dies with the player
 * entity, so every death-side feature finds its records exactly while the
 * player is dead.
 *
 * <p>The store is deliberately <b>unsynced</b>, matching the attachment's
 * choice: the client never reads it directly, it learns what it needs
 * through the explicit payloads the flows send. The active-core index
 * sync lands with the flow that renders from it.</p>
 ^/
public final class ModAttachments {

    /**
     * Cap on tracked linkages per player (#18). Insertion-ordered map, oldest
     * evicted first on overflow - generous enough that no play session hits
     * it, tight enough that months of releases cannot grow the store
     * without bound.
     ^/
    public static final int MAX_LINKAGES = 128;

    /** The stored value's shape: linkage UUID -> record, insertion-ordered. ^/
    public static class LinkageMap extends LinkedHashMap<String, LinkageRecord> {
        public LinkageMap() {
            super(8, 0.75F, false);
        }
    }

    public static final Codec<LinkageMap> LINKAGE_CODEC =
            Codec.unboundedMap(Codec.STRING, LinkageRecord.CODEC).xmap(map -> {
                LinkageMap linkage = new LinkageMap();
                linkage.putAll(map);
                return linkage;
            }, map -> map);

    static {
        // The shared read seam (ActiveCoreIndex.get) delegates to the
        // store-backed value here, mirroring the neoforge attachment's wiring.
        ActiveCoreIndex.ModAttachmentsDelegate.set(ModAttachments::activeCoreIndex);
    }

    private ModAttachments() {
    }

    /** The player's linkage map, creating their entry on first use. ^/
    public static LinkageMap of(Player player) {
        if (player.getServer() == null) {
            // A client-side player: the store is server-side only (the
            // client learns positions through the flows' payloads), so the
            // view is ephemeral and empty. Nothing on this side writes.
            return new LinkageMap();
        }
        return Store.get(player.getServer()).linkages(player.getUUID());
    }

    /** The stored selection before clamping (#71); see {@code ActiveCore}. ^/
    public static int activeCoreIndex(Player player) {
        if (player.getServer() == null) {
            return 0;
        }
        return Store.get(player.getServer()).activeIndex(player.getUUID());
    }

    /** Stores the selection; the S2C sync lands with the flow that renders it. ^/
    public static void setActiveCoreIndex(ServerPlayer player, int index) {
        Store.get(player.getServer()).setActiveIndex(player.getUUID(), index);
    }

    /** The entrypoint's class-init touch: wires the ActiveCoreIndex delegate. ^/
    public static void register() {
    }

    /^*
     * The world-level store: one save file under {@code data/}, holding every
     * player's linkage map and active-core selection. The
     * {@code SAVED_DATA_MAP_DATA} fixer constant is inert for this file - the
     * store is always written at the current data version, so the version
     * walk applies zero fixes - but the factory requires a non-null type for
     * the reload path.
     ^/
    public static final class Store extends SavedData {
        private static final String FILE_ID = "pseudocore_curios";

        private final Map<String, LinkageMap> linkages = new HashMap<>();
        private final Map<String, Integer> activeIndexes = new HashMap<>();

        public Store() {
        }

        public static Store get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(
                    new SavedData.Factory<>(Store::new, Store::load, DataFixTypes.SAVED_DATA_MAP_DATA),
                    FILE_ID);
        }

        public static Store load(CompoundTag root, HolderLookup.Provider provider) {
            Store store = new Store();
            ListTag players = root.getList("players", Tag.TAG_COMPOUND);
            for (int i = 0; i < players.size(); i++) {
                CompoundTag entry = players.getCompound(i);
                String uuid = entry.getString("uuid");
                store.linkages.put(uuid, ModAttachments.LINKAGE_CODEC.parse(
                        provider.createSerializationContext(NbtOps.INSTANCE),
                        entry.get("linkages")).getOrThrow());
                if (entry.contains("activeIndex")) {
                    store.activeIndexes.put(uuid, entry.getInt("activeIndex"));
                }
            }
            return store;
        }

        @Override
        public CompoundTag save(CompoundTag root, HolderLookup.Provider provider) {
            ListTag players = new ListTag();
            for (Map.Entry<String, LinkageMap> entry : linkages.entrySet()) {
                CompoundTag playerTag = new CompoundTag();
                playerTag.putString("uuid", entry.getKey());
                playerTag.put("linkages", LINKAGE_CODEC.encodeStart(
                        provider.createSerializationContext(NbtOps.INSTANCE),
                        entry.getValue()).getOrThrow());
                Integer index = activeIndexes.get(entry.getKey());
                if (index != null) {
                    playerTag.putInt("activeIndex", index);
                }
                players.add(playerTag);
            }
            root.put("players", players);
            return root;
        }

        public LinkageMap linkages(java.util.UUID player) {
            return linkages.computeIfAbsent(player.toString(), id -> new LinkageMap());
        }

        public int activeIndex(java.util.UUID player) {
            Integer index = activeIndexes.get(player.toString());
            return index == null ? 0 : index;
        }

        public void setActiveIndex(java.util.UUID player, int index) {
            activeIndexes.put(player.toString(), index);
            setDirty();
        }
    }
}
*///?}
