package me.whereareiam.socialismus.module.dialogue.common.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.ConversationKey;
import me.whereareiam.socialismus.module.dialogue.api.store.ConversationStore;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Keeps who writes with whom, within the limits of {@code messaging.conversations}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Conversations {
	private final CurrentMessaging messaging;
	private final Provider<DialogueSettings> settings;

	/**
	 * Notes a message as the latest of its conversation, dropping the least recently active conversations of its
	 * participants beyond the limit.
	 *
	 * @param message the message
	 */
	public void add(@NotNull Message message) {
		save(of(message).active(message.getTimestamp()));

		int limit = Math.max(limits().getMaxConversations(), 0);
		for (Participant participant : List.of(message.getSender(), message.getRecipient()))
			of(participant.getUniqueId()).stream()
					.skip(limit)
					.forEach(old -> store().delete(old.key()));
	}

	/**
	 * Notes that a recipient read a message that waited, so {@code /reply} answers its sender.
	 *
	 * @param message the latest message they read
	 */
	public void opened(@NotNull Message message) {
		save(of(message).openedBy(message.getRecipient().getUniqueId(), Instant.now()));
	}

	/**
	 * Returns a player's conversations, the one they last had to do with first.
	 *
	 * @param player the player's unique id
	 * @return the conversations
	 */
	public @NotNull List<Conversation> of(@NotNull UUID player) {
		return store().of(player).stream()
				.sorted(Comparator.comparing((Conversation conversation) -> conversation.activeFor(player)).reversed())
				.toList();
	}

	private Conversation of(Message message) {
		Participant sender = message.getSender();
		Participant recipient = message.getRecipient();

		return store().find(ConversationKey.of(sender.getUniqueId(), recipient.getUniqueId()))
				.orElseGet(() -> new Conversation(sender, recipient, message.getTimestamp()));
	}

	private void save(Conversation conversation) {
		store().save(conversation, limits().getTtl());
	}

	private ConversationStore store() {
		return messaging.stores().conversations();
	}

	private DialogueSettings.Messaging.Conversations limits() {
		return settings.get().getMessaging().getConversations();
	}
}
