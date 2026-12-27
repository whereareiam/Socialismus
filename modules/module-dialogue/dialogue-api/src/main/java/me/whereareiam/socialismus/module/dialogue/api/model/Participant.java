package me.whereareiam.socialismus.module.dialogue.api.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Someone who writes or receives private messages. They need not be a player of this server: they may be on another
 * one, offline, or write from outside the game, such as from a website.
 */
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Participant {
	/**
	 * Their unique id, which everything kept about them follows, so it stays theirs when they rename.
	 */
	@EqualsAndHashCode.Include
	private UUID uniqueId;

	/**
	 * Their name, as it was when this was made.
	 */
	private String name;

	/**
	 * Returns a player as a participant.
	 *
	 * @param player the player
	 * @return the participant
	 */
	public static @NotNull Participant of(@NotNull SocialismusPlayer player) {
		return new Participant(player.getUniqueId(), player.getUsername());
	}

	/**
	 * Returns whether this is the given player, whatever either is called now.
	 *
	 * @param player the player's unique id
	 * @return whether it is them
	 */
	public boolean is(@NotNull UUID player) {
		return uniqueId.equals(player);
	}
}
