package me.whereareiam.socialismus.module.dialogue.api.store;

import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * The players who joined before and the name each has now, so someone who is away can be written to. A name belongs to
 * the player who was last seen with it.
 */
public interface ParticipantStore {
	/**
	 * Remembers a player under their current name, which their former name no longer finds.
	 *
	 * @param participant the player
	 */
	void remember(@NotNull Participant participant);

	/**
	 * Finds a player by unique id.
	 *
	 * @param uniqueId the unique id
	 * @return the player with the name they were last seen with, or empty when they never joined
	 */
	@NotNull Optional<Participant> find(@NotNull UUID uniqueId);

	/**
	 * Finds the player a name belongs to now.
	 *
	 * @param name the name, in any casing
	 * @return the player, or empty when nobody has that name
	 */
	@NotNull Optional<Participant> find(@NotNull String name);
}
