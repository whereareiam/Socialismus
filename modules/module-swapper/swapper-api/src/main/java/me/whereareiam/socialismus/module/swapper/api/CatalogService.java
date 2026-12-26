package me.whereareiam.socialismus.module.swapper.api;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The lists players look through to see what they can write.
 */
public interface CatalogService {
	/**
	 * Returns the catalogs.
	 *
	 * @return the catalogs, in the order of their files
	 */
	@NotNull List<Catalog> catalogs();

	/**
	 * Shows a player a page of a catalog, or tells them that it lists nothing for them.
	 *
	 * @param player  the player
	 * @param catalog the catalog's id
	 * @param page    the page, from 1; one past the last shows the last
	 */
	void show(@NotNull SocialismusPlayer player, @NotNull String catalog, int page);
}
