package me.whereareiam.socialismus.module.dialogue.common.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.ConversationKey;
import me.whereareiam.socialismus.module.dialogue.api.store.ConversationStore;
import me.whereareiam.socialismus.module.dialogue.common.provider.Conversations;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Conversations by their key.
 */
@Singleton
public class StoredConversations implements ConversationStore {
	static final StoreKey<String, Conversation> STORE = StoreKey.of("dialogue:conversations", String.class, Conversation.class)
			.replicated()
			.persistent();

	private final Store<String, Conversation> store;

	@Inject
	public StoredConversations(@NotNull Stores stores) {
		store = stores.of(STORE);
	}

	@Override
	public @NotNull Optional<Conversation> find(@NotNull ConversationKey key) {
		return store.get(key.toString());
	}

	@Override
	public @NotNull List<Conversation> of(@NotNull UUID participant) {
		String id = participant.toString();

		return store.entries().entrySet().stream()
				.filter(entry -> entry.getKey().contains(id))
				.map(Map.Entry::getValue)
				.toList();
	}

	@Override
	public void save(@NotNull Conversation conversation, @NotNull Duration ttl) {
		store.put(conversation.key().toString(), conversation, ttl);
	}

	@Override
	public void delete(@NotNull ConversationKey key) {
		store.remove(key.toString());
	}
}
