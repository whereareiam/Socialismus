package me.whereareiam.socialismus.module.dialogue.common.sending;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.WrittenMessage;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Makes a private message of what a player wrote: read with the style {@code messaging.styles} gives them, then handed
 * to the {@link Writings}. Both happen on the sender's server, the only one where their conditions can be checked, so
 * the message travels as it is shown.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PrivateWriting {
	private final DialogueConditions conditions;
	private final SenderPrivileges privileges;
	private final Writings writings;

	/**
	 * Takes up what a player wrote.
	 *
	 * @param sender    the player who writes
	 * @param recipient whom they write to
	 * @param text      what they wrote
	 * @return the text as it may be sent, empty when it was refused, which the sender was told
	 */
	public @NotNull Optional<WrittenMessage> write(@NotNull SocialismusPlayer sender, @NotNull Recipient recipient, @NotNull String text) {
		WrittenMessage written = new WrittenMessage(sender, recipient.getParticipant());
		written.setContent(conditions.style(sender).read(text));
		if (writings.process(WrittenMessage.PLACE, written).isRefused()) return Optional.empty();

		return Optional.of(written);
	}

	/**
	 * Makes the message of a text that may be sent.
	 *
	 * @param written         the text
	 * @param recipientHidden whether the recipient is online but hidden from the sender
	 * @return the message, with what the sender's conditions allow it
	 */
	public @NotNull Message message(@NotNull WrittenMessage written, boolean recipientHidden) {
		SocialismusPlayer sender = written.getSender();

		return Message.builder()
				.id(UUID.randomUUID().toString())
				.sender(Participant.of(sender))
				.recipient(written.getRecipient())
				.content(written.getContent())
				.timestamp(Instant.now())
				.bypassesToggle(privileges.bypassesToggle(sender))
				.exemptFromIgnore(privileges.exemptFromIgnore(sender))
				.hiddenFromSpies(privileges.hiddenFromSpies(sender))
				.recipientHidden(recipientHidden)
				.build();
	}
}
