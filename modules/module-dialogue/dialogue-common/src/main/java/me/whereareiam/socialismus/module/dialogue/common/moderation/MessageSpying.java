package me.whereareiam.socialismus.module.dialogue.common.moderation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.event.DialogueDeliveredEvent;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.common.DialogueNotices;
import me.whereareiam.socialismus.module.dialogue.common.delivery.MessageRenderer;
import me.whereareiam.socialismus.service.spy.Spying;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Shows the staff who watch private messages each one shown to its recipient on this server, unless a participant is
 * exempt, and tells the recipient that staff can read them. Staff who take part in a message see only their own copy. With
 * SocialismusNetwork, the staff on the other nodes see it as well, through {@link #showToSpies}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MessageSpying implements EventListener {
	private final Spying spying;
	private final MessageRenderer renderer;
	private final DialogueNotices notices;

	@SocialisticEvent
	public void onDelivered(@NotNull DialogueDeliveredEvent event) {
		if (isSpiedOn(event.getMessage(), event.getRecipient())) showToSpies(event.getMessage());

		notices.readByStaff(event.getRecipient());
	}

	/**
	 * Returns whether staff may see a message delivered to a recipient: spying is enabled, the sender did not hide it
	 * and the recipient is not exempt.
	 */
	public boolean isSpiedOn(@NotNull Message message, @NotNull SocialismusPlayer recipient) {
		return !message.isHiddenFromSpies() && !spying.hides(SpiedMessages.ID, recipient);
	}

	/**
	 * Shows a message to the staff on this server who watch it, except to its sender and recipient.
	 *
	 * @param message the message, whose participants may be anywhere
	 */
	public void showToSpies(@NotNull Message message) {
		Participant sender = message.getSender();
		Participant recipient = message.getRecipient();
		for (SocialismusPlayer spy : spying.watching(SpiedMessages.ID, List.of(sender.getName(), recipient.getName()))) {
			if (recipient.is(spy.getUniqueId()) || sender.is(spy.getUniqueId())) continue;

			renderer.showSpied(message, spy);
		}
	}
}
