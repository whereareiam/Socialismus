package me.whereareiam.socialismus.model.sender;

import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * The server's console as a sender: it has every permission and no client language, and its texts are written to
 * the log. Each platform implements the rest.
 */
public interface SocialismusConsole extends SocialismusSender {
	/**
	 * The unique id the console goes by.
	 */
	UUID CONSOLE_ID = new UUID(0, 0);

	@Override
	default @NotNull UUID getUniqueId() {
		return CONSOLE_ID;
	}

	@Override
	default @NotNull String getUsername() {
		return "CONSOLE";
	}

	@Override
	default boolean hasPermission(@NotNull String permission) {
		return true;
	}

	@Override
	default @NotNull Optional<Locale> getLanguage() {
		return Optional.empty();
	}

	@Override
	default boolean isConsole() {
		return true;
	}
}
