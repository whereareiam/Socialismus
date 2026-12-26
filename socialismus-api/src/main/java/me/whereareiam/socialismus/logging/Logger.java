package me.whereareiam.socialismus.logging;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Static facade for the platform-provided Socialismus logger.
 */
public class Logger {
	private static LoggingHelper loggingHelper;
	private static volatile @Nullable ErrorListener errorListener;

	/**
	 * Installs the platform-specific logging implementation.
	 *
	 * @param loggingHelper the logging implementation to use
	 */
	public static void init(LoggingHelper loggingHelper) {
		Logger.loggingHelper = loggingHelper;
	}

	/**
	 * Sets who receives the errors logged with their exception, in place of the one before.
	 *
	 * @param listener the listener, or {@code null} to pass no errors on
	 */
	public static void setErrorListener(@Nullable ErrorListener listener) {
		Logger.errorListener = listener;
	}

	/**
	 * Logs an informational message.
	 *
	 * @param message the message template
	 * @param objects values used to format the message
	 */
	public static void info(String message, Object... objects) {
		loggingHelper.info(message, objects);
	}

	/**
	 * Logs a warning message.
	 *
	 * @param message the message template
	 * @param objects values used to format the message
	 */
	public static void warn(String message, Object... objects) {
		loggingHelper.warn(message, objects);
	}

	/**
	 * Logs an error with the stack trace of the exception behind it, and passes both on to the {@link ErrorListener}.
	 * What describes a player or a server goes into {@code objects}, never into the template, which leaves the server
	 * with an error report.
	 *
	 * @param error   the exception behind the error
	 * @param message the message template
	 * @param objects values used to format the message
	 */
	public static void severe(@NotNull Throwable error, @NotNull String message, Object... objects) {
		loggingHelper.severe(String.format(message, objects), error);

		ErrorListener listener = errorListener;
		if (listener != null) listener.logged(error, message);
	}

	/**
	 * Logs a severe formatted message.
	 *
	 * @param message the message template
	 * @param objects values used to format the message
	 */
	public static void severe(String message, Object... objects) {
		loggingHelper.severe(message, objects);
	}

	/**
	 * Logs a debug message.
	 *
	 * @param message the message template
	 * @param objects values used to format the message
	 */
	public static void debug(String message, Object... objects) {
		loggingHelper.debug(message, objects);
	}
}
