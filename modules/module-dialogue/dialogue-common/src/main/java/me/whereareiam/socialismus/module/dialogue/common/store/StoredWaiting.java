package me.whereareiam.socialismus.module.dialogue.common.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.store.WaitingStore;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Waiting messages, each an entry of its own under {@code recipient/message}, so messages from two servers at the same
 * moment do not undo each other.
 */
@Singleton
public class StoredWaiting implements WaitingStore {
	static final StoreKey<String, Message> STORE = StoreKey.of("dialogue:waiting", String.class, Message.class)
			.replicated()
			.persistent();

	private final Store<String, Message> store;

	@Inject
	public StoredWaiting(@NotNull Stores stores) {
		store = stores.of(STORE);
	}

	@Override
	public void add(@NotNull Message message, @NotNull Duration lifetime) {
		store.put(key(message), message, lifetime);
	}

	@Override
	public @NotNull List<Message> of(@NotNull UUID recipient) {
		String prefix = recipient + "/";

		return store.entries().entrySet().stream()
				.filter(entry -> entry.getKey().startsWith(prefix))
				.map(Map.Entry::getValue)
				.sorted(Comparator.comparing(Message::getTimestamp))
				.toList();
	}

	@Override
	public void remove(@NotNull Message message) {
		store.remove(key(message));
	}

	private static String key(Message message) {
		return message.getRecipient().getUniqueId() + "/" + message.getId();
	}
}
