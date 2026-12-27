package me.whereareiam.socialismus.common.spy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.service.spy.SpySettings;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers which players were told that staff can read something: those told once for good, in a store that every
 * server shares and that outlives restarts, and those told since they joined.
 */
@Singleton
public class SpyNotices implements EventListener {
	static final StoreKey<String, Boolean> STORE = StoreKey.of("socialismus:spy-notices", String.class, Boolean.class)
			.replicated()
			.persistent();

	private final Store<String, Boolean> once;
	private final Set<String> sinceJoin = ConcurrentHashMap.newKeySet();

	@Inject
	public SpyNotices(@NotNull Stores stores, @NotNull EventManager eventManager) {
		this.once = stores.of(STORE);
		eventManager.register(this);
	}

	/**
	 * Returns whether a player is to be told now, and remembers that they were.
	 */
	boolean isDue(@NotNull UUID player, @NotNull String subject, @NotNull SpySettings.Repeat repeat) {
		String key = player + "/" + subject;

		return switch (repeat) {
			case ALWAYS -> true;
			case JOIN -> sinceJoin.add(key);
			case ONCE -> {
				if (once.get(key).isPresent()) yield false;

				once.put(key, true);
				yield true;
			}
		};
	}

	@SocialisticEvent
	public void onPlayerRemoved(SocialismusPlayerRemovedEvent event) {
		String player = event.getPlayer().getUniqueId() + "/";
		sinceJoin.removeIf(key -> key.startsWith(player));
	}
}
