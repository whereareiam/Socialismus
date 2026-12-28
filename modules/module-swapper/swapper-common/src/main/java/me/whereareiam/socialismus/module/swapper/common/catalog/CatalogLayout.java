package me.whereareiam.socialismus.module.swapper.common.catalog;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.CatalogMessage;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextReplacementConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Lays a page of a catalog out as the lines of its format, in one message.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CatalogLayout {
	private static final String ENTRIES = "entries";
	private static final String PAGES = "pages";

	private final CatalogRow row;
	private final CatalogColumns columns;
	private final TextService texts;

	/**
	 * Tells whether a catalog's message has a line for its entries.
	 *
	 * @param catalog the catalog
	 * @return {@code true} when it does
	 */
	static boolean hasEntries(@NotNull Catalog catalog) {
		CatalogMessage message = catalog.getMessage();

		return message != null && message.getFormat() != null && message.getFormat().stream().anyMatch(line -> holds(line, ENTRIES));
	}

	/**
	 * Makes the message of a page. The line with {@code {entries}} is repeated for every row of entries.
	 *
	 * @param message how the catalog looks
	 * @param entries the entries of the page
	 * @param pages   what turns the pages; the line with {@code {pages}} is left out without it
	 * @param viewer  the player who looks
	 * @return the message
	 */
	public @NotNull Component of(@NotNull CatalogMessage message, @NotNull List<CatalogEntries.Entry> entries, @Nullable Message pages, @NotNull SocialismusPlayer viewer) {
		List<Component> lines = new ArrayList<>();
		for (String line : message.getFormat()) {
			if (holds(line, ENTRIES)) lines.addAll(rows(line, message, entries, viewer));
			else if (!holds(line, PAGES)) lines.add(texts.word(viewer, Display.chat(Content.of(line))));
			else if (pages != null) lines.add(filled(line, PAGES, turning(pages, viewer), viewer));
		}

		return Component.join(JoinConfiguration.newlines(), lines);
	}

	private List<Component> rows(String line, CatalogMessage message, List<CatalogEntries.Entry> entries, SocialismusPlayer viewer) {
		int perRow = Math.max(1, message.getPerRow());
		String separator = Objects.requireNonNullElse(message.getSeparator(), "");
		List<Component> shown = entries.stream().map(CatalogEntries.Entry::text).toList();
		List<Integer> widths = message.isColumns() ? entries.stream().map(entry -> width(line, entry, viewer)).toList() : List.of();
		int widest = widths.stream().max(Integer::compare).orElse(0);

		List<Component> rows = new ArrayList<>();
		for (int first = 0; first < shown.size(); first += perRow) {
			int end = Math.min(shown.size(), first + perRow);
			Component together = message.isColumns()
					? columns.of(shown.subList(first, end), widths.subList(first, end), widest, separator, viewer)
					: row.of(shown.subList(first, end), separator, viewer);
			rows.add(filled(line, ENTRIES, together, viewer));
		}

		return rows;
	}

	// Within its line, whose style reaches the entry: a bold line makes it wider.
	private int width(String line, CatalogEntries.Entry entry, SocialismusPlayer viewer) {
		return GlyphWidths.of(filled(line, ENTRIES, entry.text(), viewer), entry.glyphWidth())
				- GlyphWidths.of(filled(line, ENTRIES, Component.empty(), viewer), entry.glyphWidth());
	}

	// The text of the pages, which help shows too, brings blank lines around itself; here the format has its own.
	private Component turning(Message pages, SocialismusPlayer viewer) {
		return texts.messenger().word(texts.recipient(viewer), pages)
				.replaceText(TextReplacementConfig.builder().matchLiteral("\n").replacement(Component.empty()).build());
	}

	private Component filled(String line, String name, Component value, SocialismusPlayer viewer) {
		return texts.word(viewer, Display.chat(Content.of(line)).with(name, texts.value(value)));
	}

	private static boolean holds(String line, String name) {
		return line.contains("{" + name + "}");
	}
}
