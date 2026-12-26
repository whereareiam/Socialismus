package me.whereareiam.socialismus.module.warden.common.check.spam;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * What each player wrote lately, for one rule: only when, and a number that tells texts apart, never the text.
 */
@RequiredArgsConstructor
final class Window {
	private final Clock clock;
	private final Duration length;
	private final Map<UUID, Deque<Entry>> entries = new HashMap<>();

	/**
	 * Notes a text and counts those like it.
	 *
	 * @param player the player who wrote it
	 * @param text   a number equal for texts that count as the same
	 * @return how many of them the player wrote within the window, this one included
	 */
	synchronized int count(@NotNull UUID player, int text) {
		Instant now = clock.instant();
		Instant start = now.minus(length);
		entries.values().removeIf(written -> {
			while (!written.isEmpty() && !written.getFirst().at().isAfter(start)) written.removeFirst();
			return written.isEmpty();
		});

		Deque<Entry> written = entries.computeIfAbsent(player, ignored -> new ArrayDeque<>());
		written.addLast(new Entry(now, text));

		return (int) written.stream().filter(entry -> entry.text() == text).count();
	}

	private record Entry(Instant at, int text) {
	}
}
