/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package fuzs.multiloaderdataextensions.fabric.api.v2;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.Connection;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Callback fired when the data maps of a registry have either been
 * {@linkplain UpdateCause#CLIENT_SYNC synced to the client},
 * {@linkplain UpdateCause#CLIENT_DEFAULT reset to their client-side defaults} or
 * {@linkplain UpdateCause#SERVER_RELOAD reloaded on the server}. This is the Fabric equivalent of NeoForge's
 * {@code DataMapsUpdatedEvent}.
 * <p>
 * This event can be used to build caches (like weighed lists) or for post-processing the data map values. <br> Remember
 * however that the data map values should <strong>not</strong> end up referencing their owner, as they're not copied
 * when attached to tags.
 */
@FunctionalInterface
public interface DataMapsUpdatedCallback {
    Event<DataMapsUpdatedCallback> EVENT = EventFactory.create(DataMapsUpdatedCallback.class);

    /**
     * @param registryAccess {@return a registry access}
     * @param registry       {@return the registry that had its data maps updated}
     * @param cause          {@return the reason for the update}
     */
    void onDataMapsUpdated(HolderLookup.Provider registryAccess, Registry<?> registry, UpdateCause cause);

    enum UpdateCause {
        /**
         * The data maps have been synced to the client.
         *
         * @implNote An event with this cause is <i>not</i> fired for the host of a single-player world, or for
         *         any {@linkplain Connection#isMemoryConnection() in-memory} connections.
         */
        CLIENT_SYNC,
        /**
         * The data maps have been reset to their client-side defaults because the server does not support syncing
         * them.
         */
        CLIENT_DEFAULT,
        /**
         * The data maps have been reloaded on the server.
         *
         * @implNote Events with this cause are fired during the
         *         {@linkplain SimplePreparableReloadListener#apply(Object, ResourceManager, ProfilerFiller) apply
         *         phase} of a reload listener, and <strong>not</strong> after the reload is complete.
         */
        SERVER_RELOAD
    }
}
