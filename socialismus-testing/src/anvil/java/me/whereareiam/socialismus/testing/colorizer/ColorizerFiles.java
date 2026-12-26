package me.whereareiam.socialismus.testing.colorizer;

import me.whereareiam.anvil.player.api.text.model.Text;
import me.whereareiam.anvil.player.api.text.model.TextColor;
import me.whereareiam.anvil.player.api.text.model.TextSpan;
import me.whereareiam.socialismus.testing.environment.ServerFiles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.environment.ServerFiles.chat;

/**
 * The chat Colorizer's journeys write in, and how they look at the colours of a message.
 */
final class ColorizerFiles {
	private ColorizerFiles() {
	}

	/**
	 * Returns the colour of each letter of what a player wrote, as {@code #ffaa00}.
	 */
	static List<String> colours(Text message, String written) {
		StringBuilder text = new StringBuilder();
		List<String> colours = new ArrayList<>();
		for (TextSpan span : message.spans()) {
			TextColor colour = span.style().color();
			String code = colour == null ? "none" : String.format("#%06x", colour.value());
			colours.addAll(Collections.nCopies(span.text().length(), code));
			text.append(span.text());
		}

		int start = text.lastIndexOf(written);
		if (start < 0) throw new AssertionError("\"" + text + "\" does not hold \"" + written + "\"");

		return colours.subList(start, start + written.length());
	}

	/**
	 * One global chat for every message, whose format has a colour of its own.
	 */
	static class GlobalChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.chats(chat("global", 0, "", "<gray>[G] {playerName}: <white>{message}"));
		}
	}
}
