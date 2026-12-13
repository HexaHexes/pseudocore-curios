//? if neoforge {
package org.bitwisemadness.pseudocore.curios.linkage;

import com.mojang.serialization.Codec;
import java.util.UUID;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The linkage stamp a core receives when it releases its mob (#8): the UUID
 * tying this exact core to that exact mob, matching the tag on the mob and
 * the record in the player's attachment - three sides of one identity.
 *
 * <p>Deliberately this mod's own component rather than anything pseudocore
 * declares: base release paths never look at it (an unstamped core behaves
 * exactly as before), and only this addon reads it, so the base contract
 * stays one question - "filled or empty".</p>
 */
public final class ModLinkageComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "pseudocore_curios");

    /**
     * String-encoded UUID: the vanilla UUID codec writes an int-array tag,
     * which is opaque in every inspection tool a player or mod author will
     * ever open; a string reads as itself.
     */
    private static final Codec<UUID> STRING_UUID = Codec.STRING.xmap(
            UUID::fromString, UUID::toString);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> LINKAGE =
            DATA_COMPONENTS.registerComponentType("linkage", builder -> builder
                    .persistent(STRING_UUID)
                    .networkSynchronized(StreamCodec.composite(
                            ByteBufCodecs.STRING_UTF8, UUID::toString, UUID::fromString)));

    /**
     * The death-preserve record (#14): same registration channel as the
     * linkage stamp - this addon's own component, invisible to base
     * pseudocore's filled/empty contract.
     */
    public static final DeferredHolder<DataComponentType<?>,
            DataComponentType<org.bitwisemadness.pseudocore.curios.death.DeadMobComponent>> DEAD_MOB =
            DATA_COMPONENTS.registerComponentType("dead_mob", builder -> builder
                    .persistent(org.bitwisemadness.pseudocore.curios.death.DeadMobComponent.CODEC)
                    .networkSynchronized(
                            org.bitwisemadness.pseudocore.curios.death.DeadMobComponent.STREAM_CODEC));

    public static void register() {
    }

    private ModLinkageComponents() {
    }
}
//?} else {
/*
package org.bitwisemadness.pseudocore.curios.linkage;

import com.mojang.serialization.Codec;
import java.util.UUID;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/^*
 * The fabric twin of the neoforge component pair: the same two types, the
 * same string-encoding choices, registered straight into the vanilla
 * registry by the Holder's static init (the entrypoint's register() call
 * reaches it before any use). The holder shape mirrors the neoforge
 * DeferredHolder's get(), so the consumers' calls read the same.
 ^/
public final class ModLinkageComponents {

    /^*
     * String-encoded UUID: the vanilla UUID codec writes an int-array tag,
     * which is opaque in every inspection tool a player or mod author will
     * ever open; a string reads as itself.
     ^/
    private static final Codec<UUID> STRING_UUID = Codec.STRING.xmap(
            UUID::fromString, UUID::toString);

    private static final ResourceLocation LINKAGE_ID =
            ResourceLocation.fromNamespaceAndPath("pseudocore_curios", "linkage");
    private static final ResourceLocation DEAD_MOB_ID =
            ResourceLocation.fromNamespaceAndPath("pseudocore_curios", "dead_mob");

    public static final Holder<UUID> LINKAGE = new Holder<>(LINKAGE_ID,
            DataComponentType.<UUID>builder()
                    .persistent(STRING_UUID)
                    .networkSynchronized(StreamCodec.composite(
                            ByteBufCodecs.STRING_UTF8, UUID::toString, UUID::fromString))
                    .build());

    public static final Holder<org.bitwisemadness.pseudocore.curios.death.DeadMobComponent> DEAD_MOB =
            new Holder<>(DEAD_MOB_ID,
                    DataComponentType.<org.bitwisemadness.pseudocore.curios.death.DeadMobComponent>builder()
                            .persistent(org.bitwisemadness.pseudocore.curios.death.DeadMobComponent.CODEC)
                            .networkSynchronized(
                                    org.bitwisemadness.pseudocore.curios.death.DeadMobComponent.STREAM_CODEC)
                            .build());

    public static void register() {
        // Forces the Holders' static init, which registers the types into the
        // vanilla registry before it freezes.
        if (LINKAGE.get() == null || DEAD_MOB.get() == null) {
            throw new IllegalStateException("pseudocore_curios components did not register");
        }
    }

    /^* The holder shape mirrors the neoforge DeferredHolder's get(). ^/
    public static final class Holder<T> {
        private final DataComponentType<T> type;

        private Holder(ResourceLocation id, DataComponentType<T> type) {
            this.type = net.minecraft.core.Registry.register(
                    BuiltInRegistries.DATA_COMPONENT_TYPE, id, type);
        }

        public DataComponentType<T> get() {
            return type;
        }
    }

    private ModLinkageComponents() {
    }
}
*///?}
