package me.whereareiam.socialismus.module.chatter.api;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Answers questions by the rules in {@code answers/}. Questions written in chat are answered on their own; this is
 * for those asked elsewhere, as {@code /ask} does.
 */
public interface ChatterService {
	/**
	 * Answers a question to its asker alone: with the rule that fits it best, or by telling them that none does. The
	 * question is in no chat, so a rule limited with {@code chat} never fits it.
	 *
	 * @param asker    the player who asks, on this server
	 * @param question what they ask
	 */
	void ask(@NotNull SocialismusPlayer asker, @NotNull String question);
}
