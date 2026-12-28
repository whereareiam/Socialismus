package me.whereareiam.socialismus.common.store;

import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.store.StoreVersion;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Gives this server's changes their versions: the time by the clock, moved past every version given or seen before, so
 * a new change always wins against the ones this server knows, even where another server's clock is ahead.
 */
@RequiredArgsConstructor
final class VersionClock {
	private final Clock clock;
	private final String origin = UUID.randomUUID().toString();
	private final AtomicLong last = new AtomicLong();

	/**
	 * Returns the version of a new change.
	 *
	 * @return a version newer than every one given or seen before
	 */
	@NotNull StoreVersion next() {
		long now = ChronoUnit.MICROS.between(Instant.EPOCH, clock.instant());

		return new StoreVersion(last.updateAndGet(previous -> Math.max(previous + 1, now)), origin);
	}

	/**
	 * Moves the clock past a version made elsewhere.
	 *
	 * @param seen the version
	 */
	void observe(@NotNull StoreVersion seen) {
		last.accumulateAndGet(seen.time(), Math::max);
	}
}
