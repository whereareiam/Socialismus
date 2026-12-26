package me.whereareiam.socialismus.module.chatter.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * A question a rule fits, as an answer source gets it.
 */
@Getter
@ToString
@RequiredArgsConstructor
public class Question {
	/**
	 * The player who asks.
	 */
	private final @NotNull SocialismusPlayer asker;

	/**
	 * What they wrote, without its colors and styles.
	 */
	private final @NotNull String text;

	/**
	 * The id of the rule that fits.
	 */
	private final @NotNull String rule;
}
