package me.whereareiam.socialismus.module.dialogue.api;

import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Shows private messages to the players of this server, for a {@link MessageProvider} that has one for them.
 *
 * <pre>{@code
 * backend.onMessage(message -> delivery.deliver(message));
 * }</pre>
 */
public interface MessageDelivery {
	/**
	 * Shows a message to its recipient in their format, with its alert, and lets the staff who watch read it. The
	 * recipient's ignores, their toggle and {@code messaging.reaches} are checked first.
	 *
	 * @param message the message
	 * @return {@link MessageOutcome.Delivered}, or {@link MessageOutcome.Refused} with why the recipient does not get
	 * it; empty when the recipient is not on this server
	 */
	@NotNull Optional<MessageOutcome> deliver(@NotNull Message message);
}
