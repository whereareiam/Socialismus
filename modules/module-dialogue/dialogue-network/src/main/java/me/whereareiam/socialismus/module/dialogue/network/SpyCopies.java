package me.whereareiam.socialismus.module.dialogue.network;

import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.EventOrder;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.module.dialogue.api.event.DialogueDeliveredEvent;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.common.moderation.MessageSpying;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.network.api.model.Origin;
import me.whereareiam.socialismus.module.network.api.replication.ReplicatedChannel;
import org.jetbrains.annotations.NotNull;

/**
 * Lets the spies on every node see a private message delivered on one of them: the node that delivered it shows it to
 * its own spies and sends a copy to the others, which show it to theirs.
 */
public final class SpyCopies implements EventListener {
	static final String CHANNEL = "dialogue:spy-copies";

	private final ReplicatedChannel<Message> copies;
	private final MessageSpying spying;

	public SpyCopies(@NotNull NetworkService network, @NotNull MessageSpying spying) {
		this.copies = network.replication().channel(CHANNEL, Message.class);
		this.spying = spying;

		copies.subscribe(this::receive);
	}

	@SocialisticEvent(EventOrder.HIGHEST)
	public void onDelivered(@NotNull DialogueDeliveredEvent event) {
		if (spying.isSpiedOn(event.getMessage(), event.getRecipient())) copies.publish(event.getMessage());
	}

	private void receive(Message message, Origin origin) {
		if (origin.getNode() != null) spying.showToSpies(message);
	}
}
