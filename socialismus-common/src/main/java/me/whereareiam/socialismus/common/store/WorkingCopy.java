package me.whereareiam.socialismus.common.store;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreChange;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * This server's copy of a store: the newest change of every key, removals included until they may be forgotten. A
 * value that expired is let go when it is next read or {@linkplain #tidy() tidied up}.
 *
 * @param <V> value type
 */
@RequiredArgsConstructor
final class WorkingCopy<V> {
	private final Clock clock;
	private final Map<String, Held<V>> held = new ConcurrentHashMap<>();
	private final List<Store.ChangeListener<String, V>> listeners = new CopyOnWriteArrayList<>();

	@NotNull Optional<V> get(@NotNull String key) {
		Held<V> current = held.get(key);
		if (current == null || current.value() == null) return Optional.empty();
		if (current.change().isLiveAt(clock.instant())) return Optional.of(current.value());

		letGo(key, current);

		return Optional.empty();
	}

	@NotNull Map<String, V> values() {
		tidy();

		return held.entrySet().stream()
				.filter(entry -> entry.getValue().value() != null)
				.collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> entry.getValue().value()));
	}

	/**
	 * Returns the newest change of every key that may not be forgotten yet.
	 */
	@NotNull List<StoreChange> changes() {
		tidy();

		return held.values().stream().map(Held::change).toList();
	}

	/**
	 * Takes a change unless the copy holds a newer one, and tells the listeners.
	 *
	 * @param change the change
	 * @param value  its value, {@code null} for a removal
	 * @return whether the copy took it
	 */
	boolean apply(@NotNull StoreChange change, @Nullable V value) {
		V current = change.isLiveAt(clock.instant()) ? value : null;
		V previous;
		synchronized (this) {
			Held<V> before = held.get(change.key());
			if (before != null && !change.isNewerThan(before.change())) return false;

			held.put(change.key(), new Held<>(change, current));
			previous = before == null ? null : before.value();
		}

		if (previous != null || current != null) notify(change.key(), previous, current);

		return true;
	}

	/**
	 * Lets go of the values that expired, telling the listeners, and forgets the changes nothing has to know of anymore.
	 */
	void tidy() {
		Instant now = clock.instant();
		held.forEach((key, current) -> {
			boolean expired = current.value() != null && !current.change().isLiveAt(now);
			if (expired || current.change().isForgottenAt(now)) letGo(key, current);
		});
	}

	void onChange(@NotNull Store.ChangeListener<String, V> listener) {
		listeners.add(listener);
	}

	// The change stays without its value until it may be forgotten, so an older one cannot take its place.
	private void letGo(String key, Held<V> expired) {
		synchronized (this) {
			if (held.get(key) != expired) return;

			if (expired.change().isForgottenAt(clock.instant())) held.remove(key);
			else held.put(key, new Held<>(expired.change(), null));
		}

		if (expired.value() != null) notify(key, expired.value(), null);
	}

	private void notify(String key, @Nullable V previous, @Nullable V current) {
		listeners.forEach(listener -> listener.changed(key, previous, current));
	}

	private record Held<V>(@NotNull StoreChange change, @Nullable V value) {
	}
}
