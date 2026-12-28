package me.whereareiam.socialismus.model.chat.trigger;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import me.whereareiam.socialismus.model.chat.ChatTrigger;

/**
 * A command that writes in the chat, such as {@code staff} for {@code /staff <message>}; without a message it switches
 * the player's chat there and back. A chat may have several. A changed command applies after a restart.
 */
@Getter
@NoArgsConstructor
@ToString(callSuper = true)
@SuperBuilder(toBuilder = true)
public class CommandChatTrigger extends ChatTrigger {
	/**
	 * What players type after the slash.
	 */
	private String command;
}
