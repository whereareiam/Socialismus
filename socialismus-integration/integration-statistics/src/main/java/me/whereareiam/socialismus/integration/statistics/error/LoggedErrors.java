package me.whereareiam.socialismus.integration.statistics.error;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.ErrorListener;
import me.whereareiam.statistica.error.ErrorContext;
import me.whereareiam.statistica.error.ErrorReporter;
import org.jetbrains.annotations.NotNull;

/**
 * Reports the errors Socialismus logs with their exception. The template of the log message tells where the error
 * happened; the values formatted into it stay on the server.
 */
@RequiredArgsConstructor
public final class LoggedErrors implements ErrorListener {
	private final @NotNull ErrorReporter reporter;

	@Override
	public void logged(@NotNull Throwable error, @NotNull String message) {
		reporter.report(error, ErrorContext.builder().attribute("message", message).build());
	}
}
