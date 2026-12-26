package me.whereareiam.socialismus.module.colorizer.command.picker;

import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * The kinds of palettes {@code /color} shows, each on a tab of its own.
 */
public enum Kind {
	COLORS,
	GRADIENTS;

	/**
	 * Returns the kind of a palette: a gradient has several colours.
	 *
	 * @param palette the palette
	 * @return its kind
	 */
	public static @NotNull Kind of(@NotNull Palette palette) {
		return palette.getColors().size() > 1 ? GRADIENTS : COLORS;
	}

	/**
	 * Returns the kind as a command names it.
	 *
	 * @return the argument, such as {@code gradients}
	 */
	public @NotNull String argument() {
		return name().toLowerCase(Locale.ROOT);
	}

	@NotNull Message tab(@NotNull ColorizerMessages.Tabs tabs, boolean shown) {
		return switch (this) {
			case COLORS -> shown ? tabs.colorsShown() : tabs.colors();
			case GRADIENTS -> shown ? tabs.gradientsShown() : tabs.gradients();
		};
	}
}
