package me.whereareiam.socialismus.common.store;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.service.SerializationService;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.StorePersistence;
import me.whereareiam.socialismus.store.StoreReplication;
import me.whereareiam.socialismus.store.StoreVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A store: its working copy in memory, the replication that shares its changes and the persistence that saves them. A
 * change made here, on another server or loaded from the database goes through the working copy, which takes it only
 * when it is newer; what it took goes on to wherever it did not come from.
 *
 * @param <K> key type
 * @param <V> value type
 */
final class DefaultStore<K, V> implements Store<K, V> {
	/**
	 * How long a removal is remembered by a store that is not persistent, whose older values can only still be on
	 * their way from another server.
	 */
	private static final Duration REMOVAL_ON_ITS_WAY = Duration.ofMinutes(10);

	private final StoreKey<K, V> key;
	private final KeyText<K> keys;
	private final SerializationService serialization;
	private final Clock clock;
	private final VersionClock versions;
	private final WorkingCopy<V> copy;

	private volatile @Nullable StoreReplication replication;
	private volatile @Nullable StoreReplication.Shared shared;
	private volatile @Nullable StorePersistence persistence;

	DefaultStore(StoreKey<K, V> key, SerializationService serialization, Clock clock, VersionClock versions) {
		this.key = key;
		this.keys = new KeyText<>(key.getKeyType(), serialization);
		this.serialization = serialization;
		this.clock = clock;
		this.versions = versions;
		this.copy = new WorkingCopy<>(clock);
	}

	@Override
	public @NotNull StoreKey<K, V> key() {
		return key;
	}

	@Override
	public @NotNull Optional<V> get(@NotNull K key) {
		return copy.get(keys.text(key));
	}

	@Override
	public @NotNull Map<K, V> entries() {
		Map<K, V> values = new LinkedHashMap<>();
		copy.values().forEach((text, value) -> values.put(keys.parse(text), value));

		return Map.copyOf(values);
	}

	@Override
	public void put(@NotNull K key, @NotNull V value, @Nullable Duration expiry) {
		Instant now = clock.instant();
		Instant expiresAt = expiry == null ? null : now.plus(expiry);

		change(new StoreChange(keys.text(key), json(value), versions.next(), expiresAt, forgetAt(now, expiresAt)), value);
	}

	@Override
	public void remove(@NotNull K key) {
		Instant now = clock.instant();

		change(new StoreChange(keys.text(key), null, versions.next(), null, now.plus(removalMemory())), null);
	}

	@Override
	public void onChange(@NotNull ChangeListener<K, V> listener) {
		copy.onChange((text, previous, current) -> listener.changed(keys.parse(text), previous, current));
	}

	/**
	 * Shares the values through a replication, or keeps them on this server again; a store that is not replicated
	 * stays as it is.
	 *
	 * @param replication the replication, {@code null} for none
	 */
	synchronized void replicateWith(@Nullable StoreReplication replication) {
		if (!key.isReplicated()) return;

		this.shared = null;
		this.replication = replication;
		if (replication == null) return;

		StoreReplication.Shared sharing = replication.share(key.getName(), change -> {
			// A replication that was withdrawn may still deliver.
			if (this.replication == replication && take(change)) save(change);
		});
		this.shared = sharing;
		copy.changes().forEach(sharing::send);
	}

	/**
	 * Saves the values through a persistence, after loading what it holds; a store that is not persistent stays as
	 * it is.
	 *
	 * @param persistence the persistence, {@code null} for none
	 */
	synchronized void persistWith(@Nullable StorePersistence persistence) {
		if (!key.isPersistent()) return;

		this.persistence = persistence;
		if (persistence == null) return;

		persistence.load(key.getName())
				.thenAccept(loaded -> exchange(loaded, persistence))
				.exceptionally(failure -> failed("load", failure));
	}

	/**
	 * Lets go of what expired and forgets what nothing has to know of anymore.
	 */
	void tidy() {
		copy.tidy();
	}

	private void change(StoreChange change, @Nullable V value) {
		if (!copy.apply(change, value)) return;

		send(change);
		save(change);
	}

	// Takes what the database has newer, and saves what it lacks or has older.
	private void exchange(List<StoreChange> loaded, StorePersistence persistence) {
		if (this.persistence != persistence) return;

		Map<String, StoreVersion> saved = new HashMap<>();
		loaded.forEach(change -> {
			saved.put(change.key(), change.version());
			if (take(change)) send(change);
		});
		copy.changes().stream()
				.filter(change -> !change.version().equals(saved.get(change.key())))
				.forEach(this::save);
	}

	/**
	 * Takes a change made elsewhere into the working copy.
	 *
	 * @return whether it was newer than what the copy had
	 */
	private boolean take(StoreChange change) {
		versions.observe(change.version());
		V value;
		try {
			value = change.value() == null ? null : value(change.value());
		} catch (RuntimeException unreadable) {
			Logger.warn("Ignoring a value of the store %s that cannot be read: %s", key.getName(), unreadable.getMessage());
			return false;
		}

		return copy.apply(change, value);
	}

	private void send(StoreChange change) {
		StoreReplication.Shared sharing = shared;
		if (sharing != null) sharing.send(change);
	}

	private void save(StoreChange change) {
		StorePersistence saving = persistence;
		if (saving != null) saving.save(key.getName(), change).exceptionally(failure -> failed("save", failure));
	}

	// An expired value is remembered as long as a removal: an older one without an expiry must not take its place.
	private @Nullable Instant forgetAt(Instant now, @Nullable Instant expiresAt) {
		if (expiresAt == null || !key.isPersistent()) return expiresAt;

		Instant remembered = now.plus(removalMemory());

		return expiresAt.isAfter(remembered) ? expiresAt : remembered;
	}

	private Duration removalMemory() {
		return key.isPersistent() ? StoreKey.REMOVAL_MEMORY : REMOVAL_ON_ITS_WAY;
	}

	private String json(V value) {
		return new String(serialization.serialize(value), StandardCharsets.UTF_8);
	}

	private V value(String json) {
		return serialization.deserialize(json.getBytes(StandardCharsets.UTF_8), key.getValueType());
	}

	private <T> T failed(String action, Throwable failure) {
		Logger.severe("Could not %s the store %s: %s", action, key.getName(), failure.getMessage());
		return null;
	}
}
