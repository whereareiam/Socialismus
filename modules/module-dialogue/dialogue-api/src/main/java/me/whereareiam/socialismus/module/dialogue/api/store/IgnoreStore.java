package me.whereareiam.socialismus.module.dialogue.api.store;

import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Whom each player ignores, by unique ids.
 */
public interface IgnoreStore {
	/**
	 * Returns whether a player ignores another.
	 */
	boolean ignores(@NotNull UUID player, @NotNull UUID other);

	/**
	 * Returns those a player ignores, in the order they were ignored and with the name they had then.
	 */
	@NotNull List<Participant> ignored(@NotNull UUID player);

	/**
	 * Makes a player ignore another.
	 *
	 * @return whether they did not ignore them before
	 */
	boolean ignore(@NotNull UUID player, @NotNull Participant other);

	/**
	 * Makes a player stop ignoring another.
	 *
	 * @return whether they ignored them
	 */
	boolean unignore(@NotNull UUID player, @NotNull UUID other);
}
