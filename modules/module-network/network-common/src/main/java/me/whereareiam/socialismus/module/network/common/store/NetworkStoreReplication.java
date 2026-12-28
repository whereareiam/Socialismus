package me.whereareiam.socialismus.module.network.common.store;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.network.common.replication.DefaultReplicationSystem;
import me.whereareiam.socialismus.module.network.common.replication.VersionedCache;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreReplication;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Shares Socialismus's replicated stores between the nodes, each in a replicated cache of its own named after the
 * store, such as {@code store-changes/mentionator:modes}, so no store meets a cache a module asked for by name. The
 * cache holds the newest change of every key under the change's own version, a removal like a value.
 */
@RequiredArgsConstructor
public final class NetworkStoreReplication implements StoreReplication {
	static final String PREFIX = "store-changes/";

	private final DefaultReplicationSystem replication;

	@Override
	public @NotNull Shared share(@NotNull String store, @NotNull Consumer<StoreChange> receiver) {
		VersionedCache<StoreChangeRecord> cache = replication.versioned(PREFIX + store, StoreChangeRecord.class);
		cache.onChange((key, change) -> receiver.accept(change.change(key)));
		cache.entries().forEach((key, change) -> receiver.accept(change.change(key)));

		return change -> cache.put(change.key(), StoreChangeRecord.of(change), change.version().time(), change.version().origin(), change.forgetAt())
				.exceptionally(failure -> failed(store, failure));
	}

	private static Void failed(String store, Throwable failure) {
		Logger.severe("Could not share a value of the store %s over the network: %s", store, failure.getMessage());
		return null;
	}
}
