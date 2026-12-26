package me.whereareiam.socialismus.module.swapper.api;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * What is swapped in the texts of players, and for whom.
 */
public interface SwapperService {
	/**
	 * Returns the enabled swappers.
	 *
	 * @return the swappers, in the order of their files
	 */
	@NotNull List<Swapper> swappers();

	/**
	 * Returns the swappers a player may use now: the enabled ones whose {@code requires} they meet.
	 *
	 * @param player the player
	 * @return the swappers, in the order of their files
	 */
	@NotNull List<Swapper> usableSwappers(@NotNull SocialismusPlayer player);
}
