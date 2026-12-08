package me.whereareiam.socialismus.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.socialismus.model.Event;

import java.util.Map;

/**
 * The core settings of Socialismus, {@code settings} in its data directory: the log level, how messages are
 * serialized, what Socialismus changes about the server's own behaviour, and how it listens to events. Sync, the
 * updater, commands and chats have documents of their own.
 */
@Getter
@Setter
@ToString
public class Settings {
	/**
	 * Debug level for logging
	 */
	private int level;

	/**
	 * The languages Socialismus's texts are shown in.
	 */
	private Language language;

	/**
	 * What Socialismus changes about the server's own behaviour.
	 */
	private Vanilla vanilla;

	/**
	 * Event listener configurations
	 */
	private Listeners listeners;

	/**
	 * The server's own behaviour that Socialismus can switch.
	 */
	@Getter
	@Setter
	@ToString
	public static class Vanilla {
		/**
		 * Whether the server's own message about a joining player is shown.
		 */
		private boolean joinMessage;

		/**
		 * Whether the server's own message about a leaving player is shown.
		 */
		private boolean quitMessage;

		/**
		 * Whether a formatted chat message is handed back to the server's chat event, so other plugins see it,
		 * instead of being sent by Socialismus. Velocity cannot take a message back, so Socialismus sends it there.
		 */
		private boolean sending;
	}

	/**
	 * Event listener settings.
	 */
	@Getter
	@Setter
	@ToString
	public static class Listeners {
		/**
		 * Map of event names to their configurations
		 */
		private Map<String, Event> events;
	}

	/**
	 * The languages Socialismus's texts are shown in. The texts of each language are the files of
	 * {@code languages/<language>/}; a text missing in one language is taken from the fallback.
	 *
	 * <pre>{@code
	 * language:
	 *   fallback: en
	 *   players: CLIENT
	 * }</pre>
	 */
	@Getter
	@Setter
	@ToString
	public static class Language {
		/**
		 * The language of the console and of texts missing in a player's language, such as {@code en}.
		 */
		private String fallback;

		/**
		 * Which language a player gets.
		 */
		private Players players;

		/**
		 * Which language a player gets.
		 */
		public enum Players {
			/**
			 * The language the player's client reports, then the fallback.
			 */
			CLIENT,

			/**
			 * The fallback, for every player.
			 */
			FALLBACK
		}
	}
}
