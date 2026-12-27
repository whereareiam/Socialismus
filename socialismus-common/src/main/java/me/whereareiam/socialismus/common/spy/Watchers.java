package me.whereareiam.socialismus.common.spy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * What each member of staff watches, in a store that every server shares and that outlives restarts.
 */
@Singleton
public class Watchers {
	static final StoreKey<UUID, Watched> STORE = StoreKey.of("socialismus:spying", UUID.class, Watched.class)
			.replicated()
			.persistent();

	private final Store<UUID, Watched> watched;

	@Inject
	public Watchers(@NotNull Stores stores) {
		this.watched = stores.of(STORE);
	}

	@NotNull Watched of(@NotNull UUID player) {
		return watched.get(player).orElse(Watched.NOTHING);
	}

	void set(@NotNull UUID player, @NotNull Watched now) {
		if (now.subjects().isEmpty()) watched.remove(player);
		else watched.put(player, now);
	}
}
