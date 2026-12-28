package me.whereareiam.socialismus.module.swapper.common.catalog;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Puts entries of a catalog beside each other in columns of one width. The game knows no columns, but a space moves the
 * text on by four pixels and a bold one by five, and those two together fill every gap of twelve pixels or more exactly.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CatalogColumns {
	private static final int SPACE = 4;
	private static final int BOLD_SPACE = 5;
	private static final int SMALLEST_GAP = SPACE * (SPACE - 1);

	private final TextService texts;

	/**
	 * Makes one row of entries.
	 *
	 * @param entries   the entries
	 * @param widths    how wide each of them is
	 * @param width     how wide the widest entry of every row is
	 * @param separator what stands between two of them, after the gap, in MiniMessage
	 * @param viewer    the player who looks
	 * @return the row
	 */
	public @NotNull Component of(@NotNull List<Component> entries, @NotNull List<Integer> widths, int width, @NotNull String separator, @NotNull SocialismusPlayer viewer) {
		Component between = texts.word(viewer, Display.chat(Content.of(separator)));
		Component row = Component.empty();
		for (int each = 0; each < entries.size(); each++) {
			row = row.append(entries.get(each));
			if (each < entries.size() - 1) row = row.append(gap(width - widths.get(each) + SMALLEST_GAP)).append(between);
		}

		return row;
	}

	// As many bold spaces as pixels are left over by the others; both say whether they are bold, whatever stands around.
	private static Component gap(int pixels) {
		int bold = pixels % SPACE;
		int plain = (pixels - bold * BOLD_SPACE) / SPACE;

		return Component.empty()
				.append(Component.text(" ".repeat(plain)).decoration(TextDecoration.BOLD, false))
				.append(Component.text(" ".repeat(bold)).decoration(TextDecoration.BOLD, true));
	}
}
