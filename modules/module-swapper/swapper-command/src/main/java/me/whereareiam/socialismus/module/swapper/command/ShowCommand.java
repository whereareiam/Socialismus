package me.whereareiam.socialismus.module.swapper.command;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.CatalogService;
import org.incendo.cloud.annotation.specifier.Range;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Default;
import org.jetbrains.annotations.NotNull;

/**
 * Opens one catalog. Its aliases and permission are the ones the catalog's file gives it.
 */
@RequiredArgsConstructor
public class ShowCommand {
	private final CatalogService service;
	private final String catalog;

	@Command("catalog [page]")
	public void command(@NotNull SocialismusPlayer player, @Argument("page") @Default("1") @Range(min = "1") int page) {
		service.show(player, catalog, page);
	}
}
