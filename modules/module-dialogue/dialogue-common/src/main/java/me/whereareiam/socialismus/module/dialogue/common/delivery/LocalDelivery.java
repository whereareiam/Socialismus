package me.whereareiam.socialismus.module.dialogue.common.delivery;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.MessageDelivery;
import me.whereareiam.socialismus.module.dialogue.api.event.DialogueDeliveredEvent;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.common.control.RecipientControl;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Shows private messages to the players of this server.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class LocalDelivery implements MessageDelivery {
	private final PlayerRegistry players;
	private final MessageRenderer renderer;
	private final EventManager events;
	private final RecipientControl control;

	@Override
	public @NotNull Optional<MessageOutcome> deliver(@NotNull Message message) {
		return players.getPlayerData(message.getRecipient().getUniqueId()).map(recipient -> {
			Optional<MessageOutcome> refusal = control.refusal(message, recipient);
			if (refusal.isPresent()) return refusal.get();

			renderer.showReceived(message, recipient);
			events.call(new DialogueDeliveredEvent(message, recipient));

			return new MessageOutcome.Delivered();
		});
	}

	/**
	 * Returns whether a message that waited may be shown to its recipient now.
	 *
	 * @param message   the message
	 * @param recipient the recipient, on this server
	 * @return whether they take it and one of their formats fits
	 */
	public boolean mayShow(@NotNull Message message, @NotNull SocialismusPlayer recipient) {
		return control.refusal(message, recipient).isEmpty() && renderer.canShow(message, recipient);
	}

	/**
	 * Shows a message that waited to its recipient, with its age.
	 *
	 * @param message   the message
	 * @param recipient the recipient, on this server
	 */
	public void showWaiting(@NotNull Message message, @NotNull SocialismusPlayer recipient) {
		renderer.showWaiting(message, recipient);
		events.call(new DialogueDeliveredEvent(message, recipient));
	}
}
