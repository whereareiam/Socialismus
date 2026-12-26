package me.whereareiam.socialismus.module.essentials.feature.lock;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Which chats are locked, and by whom. With SocialismusNetwork a chat is locked on every server, with
 * SocialismusDatabase it stays locked after a restart.
 */
@Singleton
public class ChatLocks {
	/**
	 * Who locked each chat, by its id.
	 */
	public static final StoreKey<String, String> STORE = StoreKey.of("essentials:locks", String.class, String.class)
			.replicated()
			.persistent();

	private final Store<String, String> locks;

	@Inject
	public ChatLocks(@NotNull Stores stores) {
		this.locks = stores.of(STORE);
	}

	/**
	 * Locks a chat.
	 *
	 * @param chat the chat's id
	 * @param by   the name of who locks it
	 * @return who had locked it before, which stays; empty when it was open
	 */
	public @NotNull Optional<String> lock(@NotNull String chat, @NotNull String by) {
		Optional<String> before = locks.get(chat);
		if (before.isEmpty()) locks.put(chat, by);

		return before;
	}

	/**
	 * Opens a chat again.
	 *
	 * @param chat the chat's id
	 * @return whether it was locked
	 */
	public boolean unlock(@NotNull String chat) {
		if (!isLocked(chat)) return false;

		locks.remove(chat);
		return true;
	}

	/**
	 * Returns whether a chat is locked.
	 *
	 * @param chat the chat's id
	 * @return whether it is locked
	 */
	public boolean isLocked(@NotNull String chat) {
		return locks.get(chat).isPresent();
	}
}
