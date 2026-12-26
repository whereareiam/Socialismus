package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.delivery.MessageFactory;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Makes a private message of what a player wrote: read with the style {@code messaging.styles} gives them, then handed
 * to the {@link Writings}. Both happen on the sender's server, the only one where their conditions can be checked, so
 * the message travels as it is shown.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class PrivateWriting {
	private final DialogueConditions conditions;
	private final MessageFactory messageFactory;
	private final Writings writings;

	/**
	 * Makes a private message.
	 *
	 * @param sender        the player who writes
	 * @param recipientName the name of the player written to
	 * @param text          what they wrote
	 * @return the message, empty when it was refused, which the sender was told
	 */
	public @NotNull Optional<Message> write(@NotNull SocialismusPlayer sender, @NotNull String recipientName, @NotNull String text) {
		Message message = messageFactory.createMessage(sender, recipientName, conditions.style(sender).read(text));
		if (writings.process(Message.PLACE, message).isRefused()) return Optional.empty();

		return Optional.of(message);
	}
}
