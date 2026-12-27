package me.whereareiam.socialismus.module.dialogue.network;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * The answer of the node a private message was sent to: whether its recipient was shown it.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmationRecord {
	private String target;
	private String messageId;
	private boolean delivered;
}
