package me.whereareiam.socialismus.module.dialogue.api.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.With;
import org.jetbrains.annotations.NotNull;

/**
 * What a player decided about private messages: whether they turned them off. A player who decided nothing has {@link #NONE}.
 */
@Getter
@With
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class DialoguePreferences {
	/**
	 * The preferences of a player who decided nothing: they take private messages.
	 */
	public static final @NotNull DialoguePreferences NONE = new DialoguePreferences();

	/**
	 * Whether the player turned private messages off.
	 */
	private boolean messagesOff;
}
