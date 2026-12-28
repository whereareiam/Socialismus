package me.whereareiam.socialismus.module.network.common.replication;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/**
 * A replicated cache whose owner versions its entries, because they also live outside the network, such as in a
 * node's database: of two entries under one key the newer version stays, whichever node brings it and whenever.
 *
 * @param <T> value type
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class VersionedCache<T> {
	private final DefaultReplicatedCache<T> cache;
	private final Clock time;

	/**
	 * Returns this node's copy of every entry that has not expired.
	 *
	 * @return the entries by key
	 */
	public @NotNull Map<String, T> entries() {
		return cache.entries();
	}

	/**
	 * Sets an entry for every node unless a newer one is known.
	 *
	 * @param key       the entry's key
	 * @param value     the value
	 * @param version   the entry's version; the higher one wins
	 * @param origin    who made it, which decides between equal versions; a valid {@link NodeId}
	 * @param expiresAt when the entry expires, {@code null} never
	 * @return completion of the write, after this node's copy changed and the change went out
	 */
	public @NotNull CompletableFuture<Void> put(
			@NotNull String key,
			@NotNull T value,
			long version,
			@NotNull String origin,
			@Nullable Instant expiresAt
	) {
		Duration ttl = expiresAt == null ? null : Duration.between(time.instant(), expiresAt);
		if (ttl != null && ttl.toMillis() <= 0) return CompletableFuture.completedFuture(null);

		return cache.put(key, value, new Revision(version, NodeId.of(origin)), ttl);
	}

	/**
	 * Calls a listener whenever this node's copy takes an entry, from this node or another.
	 *
	 * @param listener the listener, with the key and the value
	 */
	public void onChange(@NotNull BiConsumer<String, T> listener) {
		cache.onChange((key, previous, current, origin) -> {
			if (current != null) listener.accept(key, current);
		});
	}
}
