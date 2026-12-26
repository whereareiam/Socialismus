package me.whereareiam.socialismus.module.dialogue.common.delivery;

import com.google.inject.Singleton;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.type.DeliveryStatus;
import net.kyori.adventure.text.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Creates the private messages this server sends.
 */
@Singleton
public class MessageFactory {
	public Message createMessage(SocialismusPlayer sender, String recipient, Component content) {
		return Message.builder()
				.id(UUID.randomUUID().toString())
				.sender(sender)
				.recipientName(recipient)
				.content(content)
				.timestamp(Instant.now())
				.deliveryStatus(DeliveryStatus.PENDING_DELIVERY)
				.build();
	}
}
