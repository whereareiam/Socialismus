package me.whereareiam.socialismus.store;

import org.jetbrains.annotations.NotNull;

/**
 * Says which of two changes to a value came later, on every server and in every database alike: the later time wins,
 * and between equal times the origin decides. Socialismus gives a change a version later than every one it has seen,
 * so a change made after seeing another wins even when the servers' clocks differ.
 *
 * @param time   when the change was made, in microseconds since the epoch
 * @param origin the Socialismus that made it, a text without spaces of at most 64 characters
 */
public record StoreVersion(long time, @NotNull String origin) implements Comparable<StoreVersion> {
	@Override
	public int compareTo(@NotNull StoreVersion other) {
		int byTime = Long.compare(time, other.time);

		return byTime != 0 ? byTime : origin.compareTo(other.origin);
	}
}
