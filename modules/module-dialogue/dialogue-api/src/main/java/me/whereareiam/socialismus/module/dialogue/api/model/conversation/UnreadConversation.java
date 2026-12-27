package me.whereareiam.socialismus.module.dialogue.api.model.conversation;

import lombok.Value;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * What one partner wrote while a player was away.
 */
@Value
public class UnreadConversation {
	/**
	 * Who wrote, by the name they have now.
	 */
	@NotNull Participant partner;

	/**
	 * What they wrote, the oldest first, at least one message.
	 */
	@NotNull List<Message> messages;
}
