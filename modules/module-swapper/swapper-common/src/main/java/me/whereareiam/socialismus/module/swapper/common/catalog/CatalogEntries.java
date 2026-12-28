package me.whereareiam.socialismus.module.swapper.common.catalog;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.SwapperService;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.api.text.SwapperMessages;
import me.whereareiam.socialismus.module.swapper.common.swapping.SwapRenderer;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Makes the entries of a catalog: one per swap of each swapper it shows, clickable where the player may use it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CatalogEntries {
	private static final int LINE_HIGH_PICTURE = 10;

	private final SwapperService service;
	private final SwapRenderer renderer;
	private final SwapperMessages messages;
	private final TextService texts;

	/**
	 * Makes the entries a player sees of a catalog.
	 *
	 * @param catalog the catalog
	 * @param viewer  the player
	 * @return the entries, in the order of the catalog
	 */
	public @NotNull List<Entry> of(@NotNull Catalog catalog, @NotNull SocialismusPlayer viewer) {
		List<Entry> entries = new ArrayList<>();
		if (catalog.getShows() == null || catalog.getMessage() == null) return entries;

		List<Swapper> usable = service.usableSwappers(viewer);
		for (String id : catalog.getShows()) {
			for (Swapper swapper : service.swappers()) {
				if (!swapper.getId().equals(id) || swapper.getSwaps() == null) continue;

				boolean allowed = usable.contains(swapper);
				String format = allowed ? catalog.getMessage().getEntry() : catalog.getMessage().getLocked();
				if (format == null || format.isEmpty()) continue;

				for (Swap swap : swapper.getSwaps())
					if (isShown(swap)) entries.add(new Entry(entry(format, swap, allowed, viewer), glyphWidth(swapper)));
			}
		}

		return entries;
	}

	private static boolean isShown(Swap swap) {
		return !swap.shownForms().isEmpty() && swap.getContent() != null && !swap.getContent().isEmpty();
	}

	private static int glyphWidth(Swapper swapper) {
		return swapper.getGlyphWidth() == null ? LINE_HIGH_PICTURE : swapper.getGlyphWidth();
	}

	private Component entry(String format, Swap swap, boolean allowed, SocialismusPlayer viewer) {
		String typed = swap.shownForms().getFirst();
		Component entry = texts.word(viewer, Display.chat(Content.of(format))
				.with("written", typed)
				.with("forms", String.join(" ", swap.shownForms()))
				.with("content", texts.value(renderer.content(swap, typed, viewer)))
				.with("contents", texts.value(renderer.contents(swap, typed, viewer))));
		if (!allowed) return entry;

		return Component.text()
				.clickEvent(ClickEvent.suggestCommand(typed))
				.hoverEvent(texts.messenger().word(texts.recipient(viewer), messages.catalog().write(typed)))
				.append(entry)
				.build();
	}

	/**
	 * An entry of a catalog.
	 *
	 * @param text       what the player sees
	 * @param glyphWidth how wide each of its characters is that a font of a resource pack draws
	 */
	public record Entry(@NotNull Component text, int glyphWidth) {
	}
}
