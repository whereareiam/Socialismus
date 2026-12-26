package me.whereareiam.socialismus.module.essentials.feature.slowmode;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Optional;

/**
 * Which chats are slow, and how slow. With SocialismusNetwork a chat is slow on every server, with SocialismusDatabase
 * it stays slow after a restart.
 */
@Singleton
public class SlowChats {
	/**
	 * How long players wait in each slow chat, by its id.
	 */
	public static final StoreKey<String, Duration> STORE = StoreKey.of("essentials:slow-chats", String.class, Duration.class)
			.replicated()
			.persistent();

	private final Store<String, Duration> durations;

	@Inject
	public SlowChats(@NotNull Stores stores) {
		this.durations = stores.of(STORE);
	}

	/**
	 * Slows a chat down.
	 *
	 * @param chat     the chat's id
	 * @param duration how long a player waits between two messages
	 */
	public void slow(@NotNull String chat, @NotNull Duration duration) {
		durations.put(chat, duration);
	}

	/**
	 * Ends the slow mode of a chat.
	 *
	 * @param chat the chat's id
	 */
	public void end(@NotNull String chat) {
		durations.remove(chat);
	}

	/**
	 * Returns how long players wait in a chat.
	 *
	 * @param chat the chat's id
	 * @return the time, empty when the chat is not slow
	 */
	public @NotNull Optional<Duration> of(@NotNull String chat) {
		return durations.get(chat);
	}
}
