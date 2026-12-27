package me.whereareiam.socialismus.module.dialogue.common.control;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * Decides whether a recipient takes a private message: not from someone they ignore, not while they turned messages
 * off, and only where {@code messaging.reaches} lets them receive it. What only the sender's server can check, its
 * conditions, travels on the message.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RecipientControl {
	private final Provider<DialogueSettings> settings;
	private final CurrentMessaging messaging;
	private final DialogueConditions conditions;
	private final Participants participants;
	private final DialogueMessages messages;

	/**
	 * Returns why a recipient refuses a message, wherever they are.
	 *
	 * @param message the message
	 * @return why, as its sender is told, or empty when they take it
	 */
	public @NotNull Optional<MessageOutcome> refusal(@NotNull Message message) {
		DialogueSettings.Control control = settings.get().getControl();
		UUID recipient = message.getRecipient().getUniqueId();
		String name = message.getRecipient().getName();
		if (control.getIgnore().isEnabled() && !message.isExemptFromIgnore()
				&& messaging.ignores().ignores(recipient, message.getSender().getUniqueId()))
			return Optional.of(new MessageOutcome.Refused(messages.control().ignore().blocked(name)));
		if (control.getToggle().isEnabled() && !message.isBypassesToggle() && messaging.preferences().get(recipient).isMessagesOff())
			return Optional.of(new MessageOutcome.Refused(messages.control().toggle().blocked(name)));

		return Optional.empty();
	}

	/**
	 * Returns why a recipient on this server does not get a message.
	 *
	 * @param message   the message
	 * @param recipient the recipient
	 * @return why, as its sender is told, or empty when they get it
	 */
	public @NotNull Optional<MessageOutcome> refusal(@NotNull Message message, @NotNull SocialismusPlayer recipient) {
		Optional<MessageOutcome> refusal = refusal(message);
		if (refusal.isPresent() || conditions.receives(recipient, participants.player(message.getSender()))) return refusal;

		return Optional.of(new MessageOutcome.Refused(messages.messaging().notAllowed(message.getRecipient().getName())));
	}
}
