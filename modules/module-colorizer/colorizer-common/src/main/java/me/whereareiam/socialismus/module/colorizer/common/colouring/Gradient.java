package me.whereareiam.socialismus.module.colorizer.common.colouring;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * The colours of a palette, read: one, or several that run into each other over the length of a text.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Gradient {
	private static final Pattern CODE = Pattern.compile("#[0-9a-f]{6}");

	private final List<TextColor> colours;

	/**
	 * Reads colours as an admin writes them.
	 *
	 * @param written the colours, by code such as {@code #ff5f6d} or by name such as {@code gold}
	 * @return the gradient, empty when there is no colour or one cannot be read
	 */
	public static @NotNull Optional<Gradient> read(List<String> written) {
		if (written == null || written.isEmpty()) return Optional.empty();

		List<TextColor> colours = new ArrayList<>();
		for (String each : written) {
			TextColor colour = each == null ? null : read(each.trim().toLowerCase(Locale.ROOT));
			if (colour == null) return Optional.empty();

			colours.add(colour);
		}

		return Optional.of(new Gradient(List.copyOf(colours)));
	}

	private static TextColor read(String written) {
		return CODE.matcher(written).matches() ? TextColor.fromHexString(written) : NamedTextColor.NAMES.value(written);
	}

	/**
	 * Returns the colour of a letter.
	 *
	 * @param index  which letter of the text it is, from 0
	 * @param length how many letters the text has
	 * @return its colour: the first one at the start, the last one at the end
	 */
	public @NotNull TextColor at(int index, int length) {
		if (colours.size() == 1 || length <= 1) return colours.getFirst();

		float position = (float) index / (length - 1) * (colours.size() - 1);
		int from = Math.min((int) position, colours.size() - 2);

		return TextColor.lerp(position - from, colours.get(from), colours.get(from + 1));
	}
}
