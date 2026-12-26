package me.whereareiam.socialismus.module.swapper.common.catalog;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.Pagination;
import me.whereareiam.commandant.builder.PaginationBuilder;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.EventOrder;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.CatalogService;
import me.whereareiam.socialismus.module.swapper.api.SwapperService;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.api.text.SwapperMessages;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Shows the catalogs of {@code catalogs/} as pages in the chat, and warns of those that show a swapper there is not.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultCatalogService implements CatalogService, EventListener {
	private final Provider<List<Catalog>> catalogs;
	private final SwapperService swappers;
	private final CatalogEntries entries;
	private final CatalogLayout layout;
	private final SwapperMessages messages;
	private final Provider<Commands> commands;

	@Override
	public @NotNull List<Catalog> catalogs() {
		return catalogs.get();
	}

	@Override
	public void show(@NotNull SocialismusPlayer player, @NotNull String id, int page) {
		Catalog catalog = catalogs().stream().filter(each -> id.equals(each.getId())).findFirst().orElse(null);
		List<Component> found = catalog == null || !CatalogLayout.hasEntries(catalog) ? List.of() : entries.of(catalog, player);
		if (found.isEmpty()) {
			player.send(messages.catalog().empty());
			return;
		}

		int perPage = Math.max(1, catalog.getMessage().getPerPage());
		int pages = (found.size() + perPage - 1) / perPage;
		int shown = Math.clamp(page, 1, pages);

		List<Component> listed = found.stream()
				.skip((long) (shown - 1) * perPage)
				.limit(perPage)
				.toList();
		Message turning = pagination(catalog).build(found.size(), shown, perPage).orElse(null);
		player.getAudience().sendMessage(layout.of(catalog.getMessage(), listed, turning, player));
	}

	/**
	 * Warns of every catalog that shows a swapper there is not, or whose message has no place for the list.
	 */
	public void check() {
		Set<String> known = swappers.swappers().stream().map(Swapper::getId).collect(Collectors.toSet());
		for (Catalog catalog : catalogs()) {
			if (!CatalogLayout.hasEntries(catalog))
				Logger.warn("The message of the catalog %s has no line with {entries}, so it lists nothing", catalog.getId());
			if (catalog.getShows() == null) continue;

			catalog.getShows().stream()
					.filter(id -> !known.contains(id))
					.forEach(id -> Logger.warn("The catalog %s shows %s, which no enabled swapper in swappers/ is called", catalog.getId(), id));
		}
	}

	// After the swappers were bound again.
	@SocialisticEvent(EventOrder.HIGH)
	public void onReloaded(PluginReloadedEvent event) {
		check();
	}

	private PaginationBuilder pagination(Catalog catalog) {
		Commands.Behavior.Pagination behavior = commands.get().getBehavior().getPagination();
		String command = "/" + catalog.getCommand().getAliases().getFirst() + " ";

		return Pagination.builder()
				.pageCommand(page -> command + page)
				.showIfOnePage(behavior.isShowIfOnePage())
				.showPreviousOnFirst(behavior.isShowPreviousOnFirst())
				.showNextOnLast(behavior.isShowNextOnLast())
				.build();
	}
}
