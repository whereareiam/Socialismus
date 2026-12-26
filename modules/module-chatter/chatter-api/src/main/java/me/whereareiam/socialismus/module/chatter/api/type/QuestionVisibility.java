package me.whereareiam.socialismus.module.chatter.api.type;

/**
 * Who sees a question written in chat that a rule answers.
 */
public enum QuestionVisibility {
	/**
	 * Everyone its chat reaches, as any message.
	 */
	SHOW,

	/**
	 * Only the player who asked.
	 */
	HIDE
}
