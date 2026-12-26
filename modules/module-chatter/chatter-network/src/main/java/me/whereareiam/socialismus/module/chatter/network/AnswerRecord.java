package me.whereareiam.socialismus.module.chatter.network;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * What travels on {@code chatter:answers}: an answer everyone who received its question sees. Each node words it with
 * its own rule, in the languages of its players.
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AnswerRecord {
	/**
	 * The id of the question's message, the same on every node.
	 */
	private int message;

	/**
	 * The id of the rule that answered.
	 */
	private String rule;

	/**
	 * The name of the player who asked.
	 */
	private String asker;

	/**
	 * What the rule's source wrote; {@code null} for a rule without one.
	 */
	private String text;
}
