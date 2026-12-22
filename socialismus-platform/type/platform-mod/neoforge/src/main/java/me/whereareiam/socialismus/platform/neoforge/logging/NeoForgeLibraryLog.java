package me.whereareiam.socialismus.platform.neoforge.logging;

import lombok.RequiredArgsConstructor;
import me.whereareiam.attache.LoggingHelper;
import me.whereareiam.attache.type.Level;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

/**
 * Attache's messages about the modules' libraries, in Socialismus's log.
 */
@RequiredArgsConstructor
public final class NeoForgeLibraryLog implements LoggingHelper {
	private final Logger logger;

	@Override
	public void log(@NotNull Level level, @NotNull String message) {
		logger.atLevel(of(level)).log(message);
	}

	@Override
	public void log(@NotNull Level level, @NotNull String message, @NotNull Throwable throwable) {
		logger.atLevel(of(level)).setCause(throwable).log(message);
	}

	private static org.slf4j.event.Level of(Level level) {
		return switch (level) {
			case DEBUG -> org.slf4j.event.Level.DEBUG;
			case INFO -> org.slf4j.event.Level.INFO;
			case WARN -> org.slf4j.event.Level.WARN;
			case ERROR -> org.slf4j.event.Level.ERROR;
		};
	}
}
