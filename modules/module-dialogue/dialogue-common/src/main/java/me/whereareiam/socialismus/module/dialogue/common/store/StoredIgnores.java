package me.whereareiam.socialismus.module.dialogue.common.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.store.IgnoreStore;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Whom each player ignores, each an entry of its own under {@code player/ignored}.
 */
@Singleton
public class StoredIgnores implements IgnoreStore {
	static final StoreKey<String, IgnoredEntry> STORE = StoreKey.of("dialogue:ignores", String.class, IgnoredEntry.class)
			.replicated()
			.persistent();

	private final Store<String, IgnoredEntry> store;

	@Inject
	public StoredIgnores(@NotNull Stores stores) {
		store = stores.of(STORE);
	}

	@Override
	public boolean ignores(@NotNull UUID player, @NotNull UUID other) {
		return store.get(key(player, other)).isPresent();
	}

	@Override
	public @NotNull List<Participant> ignored(@NotNull UUID player) {
		String prefix = player + "/";

		return store.entries().entrySet().stream()
				.filter(entry -> entry.getKey().startsWith(prefix))
				.map(Map.Entry::getValue)
				.sorted(Comparator.comparing(IgnoredEntry::getSince))
				.map(IgnoredEntry::getIgnored)
				.toList();
	}

	@Override
	public boolean ignore(@NotNull UUID player, @NotNull Participant other) {
		if (ignores(player, other.getUniqueId())) return false;

		store.put(key(player, other.getUniqueId()), new IgnoredEntry(other, Instant.now()));
		return true;
	}

	@Override
	public boolean unignore(@NotNull UUID player, @NotNull UUID other) {
		if (!ignores(player, other)) return false;

		store.remove(key(player, other));
		return true;
	}

	private static String key(UUID player, UUID other) {
		return player + "/" + other;
	}
}
