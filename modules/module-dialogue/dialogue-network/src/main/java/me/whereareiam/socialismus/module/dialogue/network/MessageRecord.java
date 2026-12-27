package me.whereareiam.socialismus.module.dialogue.network;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;

/**
 * A private message on its way to the node its recipient is on.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MessageRecord {
	private String target;
	private Message message;
}
