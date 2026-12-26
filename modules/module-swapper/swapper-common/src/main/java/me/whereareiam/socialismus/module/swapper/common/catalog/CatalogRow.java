package me.whereareiam.socialismus.module.swapper.common.catalog;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.PatternReplacementResult;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Puts entries of a catalog beside each other. Where a row is wider than a player's chat, the game wraps it at the last
 * space that fits, whatever stands beside it, so spaces that must not end a line become no-break spaces, which it draws
 * blank and never wraps at.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CatalogRow {
	private static final String SPACE = " ";
	private static final String NO_BREAK_SPACE = "\u00A0";

	private final TextService texts;

	/**
	 * Makes one row of entries, which wraps between two entries only, after their separator.
	 *
	 * @param entries   the entries
	 * @param separator what stands between two of them, in MiniMessage
	 * @param viewer    the player who looks
	 * @return the row
	 */
	public @NotNull Component of(@NotNull List<Component> entries, @NotNull String separator, @NotNull SocialismusPlayer viewer) {
		Component between = texts.word(viewer, Display.chat(Content.of(separator)));
		int spaces = (int) PlainTextComponentSerializer.plainText().serialize(between).chars().filter(each -> each == ' ').count();
		List<Component> whole = entries.stream().map(entry -> unbroken(entry, Integer.MAX_VALUE)).toList();

		return Component.join(JoinConfiguration.separator(unbroken(between, spaces - 1)), whole);
	}

	private static Component unbroken(Component text, int spaces) {
		return text.replaceText(TextReplacementConfig.builder()
				.matchLiteral(SPACE)
				.replacement(NO_BREAK_SPACE)
				.condition((match, count, replaced) -> replaced < spaces ? PatternReplacementResult.REPLACE : PatternReplacementResult.STOP)
				.build());
	}
}
