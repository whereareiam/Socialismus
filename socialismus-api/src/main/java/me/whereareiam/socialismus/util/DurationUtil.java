package me.whereareiam.socialismus.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Words durations for players.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DurationUtil {
	/**
	 * Words how long something lasts in its two largest units, such as {@code 1h 5m}, {@code 2m 30s} or {@code 12s}.
	 * Seconds are rounded up, so a player who still waits never reads {@code 0s}.
	 *
	 * @param duration the duration
	 * @return the words
	 */
	public static @NotNull String spoken(@NotNull Duration duration) {
		long seconds = Math.max(1, (duration.toMillis() + 999) / 1000);
		long hours = seconds / 3600;
		long minutes = seconds % 3600 / 60;
		long rest = seconds % 60;
		if (hours > 0) return minutes > 0 ? hours + "h " + minutes + "m" : hours + "h";
		if (minutes > 0) return rest > 0 ? minutes + "m " + rest + "s" : minutes + "m";

		return rest + "s";
	}
}
