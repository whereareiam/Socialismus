package me.whereareiam.socialismus.module.colorizer.api;

import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The palettes players can write in and which one each player chose. The choice is shared by every server with
 * SocialismusNetwork and survives restarts with SocialismusDatabase.
 *
 * <pre>{@code
 * service.palette("sunset").ifPresent(sunset -> {
 *     if (service.choose(player, sunset).passed()) player.send(messages.changed());
 * });
 * }</pre>
 */
public interface ColorizerService {
	/**
	 * Returns the palettes on offer.
	 *
	 * @return the palettes, in the order of their files
	 */
	@NotNull List<Palette> palettes();

	/**
	 * Finds a palette by its id.
	 *
	 * @param id the id, in any case
	 * @return the palette, empty when none on offer has the id
	 */
	@NotNull Optional<Palette> palette(@NotNull String id);

	/**
	 * Checks whether a player may use a palette: its {@code requires}.
	 *
	 * @param palette the palette
	 * @param player  the player
	 * @return the verdict
	 */
	@NotNull Verdict uses(@NotNull Palette palette, @NotNull SocialismusPlayer player);

	/**
	 * Returns the palette a player chose or was given, also while they do not meet what it requires.
	 *
	 * @param player the player
	 * @return the palette, empty when there is none or it is no longer on offer
	 */
	@NotNull Optional<Palette> chosen(@NotNull UUID player);

	/**
	 * Returns the palette a player's messages are coloured in now.
	 *
	 * @param player the player
	 * @return the palette, empty when they chose none or do not meet what it requires
	 */
	@NotNull Optional<Palette> worn(@NotNull SocialismusPlayer player);

	/**
	 * Has a player write in a palette from now on, as long as they meet what it requires.
	 *
	 * @param player  the player
	 * @param palette the palette
	 * @return the verdict of its {@code requires}; nothing changes when it failed
	 */
	@NotNull Verdict choose(@NotNull SocialismusPlayer player, @NotNull Palette palette);

	/**
	 * Has a player write in a palette from now on, whatever it requires, until they choose another.
	 *
	 * @param player  the player
	 * @param palette the palette
	 */
	void give(@NotNull UUID player, @NotNull Palette palette);

	/**
	 * Has a player write without a palette again.
	 *
	 * @param player the player
	 */
	void clear(@NotNull UUID player);

	/**
	 * Colours a content; what has a colour already keeps it.
	 *
	 * @param palette the palette
	 * @param content the content
	 * @return the coloured content, which says the same
	 */
	@NotNull Component colour(@NotNull Palette palette, @NotNull Component content);
}
