package me.whereareiam.socialismus.module.warden.api;

import me.whereareiam.socialismus.module.warden.api.model.offence.Offences;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * The offences Warden counted: how often and when each player broke each rule, never what they wrote. With
 * SocialismusNetwork every server counts together, and with SocialismusDatabase the counts survive restarts.
 */
public interface OffenceService {
	/**
	 * Returns the offences of a player, who may be offline or on another server.
	 *
	 * @param username the player's name, in any case
	 * @return the offences that are not forgotten yet, empty when there are none
	 */
	@NotNull Optional<Offences> find(@NotNull String username);

	/**
	 * Forgets the offences of a player, so {@code escalation} counts from zero.
	 *
	 * @param username the player's name, in any case
	 * @return the offences that were forgotten, empty when there were none
	 */
	@NotNull Optional<Offences> forgive(@NotNull String username);
}
