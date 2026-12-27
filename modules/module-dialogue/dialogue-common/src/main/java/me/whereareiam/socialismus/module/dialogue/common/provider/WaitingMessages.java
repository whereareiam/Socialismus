package me.whereareiam.socialismus.module.dialogue.common.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Keeps messages for recipients who are away, within the limits of {@code messaging.offline}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class WaitingMessages {
	private final CurrentMessaging messaging;
	private final Provider<DialogueSettings> settings;
	private final DialogueMessages messages;

	/**
	 * Keeps a message until its recipient reads it.
	 *
	 * @param message the message
	 * @return {@link MessageOutcome.Waiting}, or why it is not kept: messages to those who are away are turned off, or
	 * too many wait already
	 */
	public @NotNull MessageOutcome keep(@NotNull Message message) {
		DialogueSettings.Messaging.Offline limits = settings.get().getMessaging().getOffline();
		String recipient = message.getRecipient().getName();
		if (!limits.isEnabled()) return new MessageOutcome.Refused(messages.messaging().offline(recipient));

		List<Message> waiting = messaging.stores().waiting().of(message.getRecipient().getUniqueId());
		long fromSender = waiting.stream().filter(other -> other.getSender().equals(message.getSender())).count();
		if (waiting.size() >= limits.getMaxMessages() || fromSender >= limits.getMaxPerSender())
			return new MessageOutcome.Refused(messages.messaging().full(recipient));

		messaging.stores().waiting().add(message, limits.getMaxAge());

		return new MessageOutcome.Waiting();
	}
}
