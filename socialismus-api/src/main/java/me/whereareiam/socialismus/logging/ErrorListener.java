package me.whereareiam.socialismus.logging;

import org.jetbrains.annotations.NotNull;

/**
 * Receives the errors Socialismus and its modules log together with the exception behind them, such as the error
 * reports of the usage statistics.
 */
@FunctionalInterface
public interface ErrorListener {
	/**
	 * Called after an error was logged, on the thread that logged it. It returns quickly and never throws.
	 *
	 * @param error   the exception behind the error
	 * @param message the message template, without the values formatted into it, which may describe a player
	 */
	void logged(@NotNull Throwable error, @NotNull String message);
}
