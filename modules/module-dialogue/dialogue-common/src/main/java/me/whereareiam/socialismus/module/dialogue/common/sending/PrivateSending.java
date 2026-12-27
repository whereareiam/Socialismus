package me.whereareiam.socialismus.module.dialogue.common.sending;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.WrittenMessage;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.DialogueNotices;
import me.whereareiam.socialismus.module.dialogue.common.ProviderCalls;
import me.whereareiam.socialismus.module.dialogue.common.delivery.MessageRenderer;
import me.whereareiam.socialismus.module.dialogue.common.unread.UnreadMessages;
import org.jetbrains.annotations.NotNull;

/**
 * Sends what a player of this server writes to someone: checks whether they may, makes the message, hands it to the
 * message system and tells the player what became of it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PrivateSending {
	private final Recipients recipients;
	private final MessagingConditions conditions;
	private final PrivateWriting writing;
	private final CurrentMessaging messaging;
	private final ProviderCalls calls;
	private final UnreadMessages unread;
	private final MessageRenderer renderer;
	private final DialogueNotices notices;

	/**
	 * Sends a message to whoever has a name.
	 *
	 * @param sender the player who writes
	 * @param name   the recipient's name, in any casing
	 * @param text   what they write
	 */
	public void send(@NotNull SocialismusPlayer sender, @NotNull String name, @NotNull String text) {
		calls.ask(sender, () -> recipients.find(sender, name), found -> found.ifPresentOrElse(
				recipient -> write(sender, recipient, text),
				() -> notices.noRecipient(sender, name)
		));
	}

	/**
	 * Sends a message to a recipient.
	 *
	 * @param sender    the player who writes
	 * @param recipient whom they write to
	 * @param text      what they write
	 */
	public void write(@NotNull SocialismusPlayer sender, @NotNull Recipient recipient, @NotNull String text) {
		if (recipient.getParticipant().is(sender.getUniqueId())) {
			notices.samePlayer(sender);
			return;
		}

		MessagingConditions.Judgement judgement = conditions.judge(sender, recipient);
		if (!judgement.allowed()) {
			notices.notAllowed(sender, recipient.getName(), judgement.reason());
			return;
		}

		writing.write(sender, recipient, text).ifPresent(written -> {
			if (judgement.passed() != null) written.recordings().add(judgement.passed());

			Message message = writing.message(written, recipient.isHidden());
			calls.ask(sender, () -> messaging.provider().accept(message), outcome -> settle(written, message, outcome));
		});
	}

	// What waited from the recipient goes first, so the sender reads the conversation in its order.
	private void settle(WrittenMessage written, Message message, MessageOutcome outcome) {
		SocialismusPlayer sender = written.getSender();
		if (outcome instanceof MessageOutcome.Refused refused) {
			sender.send(refused.reason());
			return;
		}

		written.recordings().record();
		calls.ask(sender, () -> unread.answered(sender, message.getRecipient()), read -> {
			renderer.showSent(message);
			if (outcome instanceof MessageOutcome.Waiting) notices.waiting(sender, message.getRecipient().getName());

			notices.readByStaff(sender);
		});
	}
}
