package me.whereareiam.socialismus.store;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;

/**
 * The last change to one key of a store, as it travels to the other servers and into a database: a value that was put,
 * or the removal of one. A removal is kept like a value until {@link #forgetAt}, so an older value that comes back
 * later, such as from the database of a server that was offline, loses against it.
 *
 * @param key       the key's text
 * @param value     the value as JSON, {@code null} when it was removed
 * @param version   which of two changes to the key wins
 * @param expiresAt when the value expires, {@code null} never
 * @param forgetAt  when nothing has to know of the change anymore, {@code null} never; not before the value expires
 */
public record StoreChange(
		@NotNull String key,
		@Nullable String value,
		@NotNull StoreVersion version,
		@Nullable Instant expiresAt,
		@Nullable Instant forgetAt
) {
	/**
	 * Returns whether this change replaces another one of the same key.
	 *
	 * @param other the other change, {@code null} for none
	 * @return whether this one is newer
	 */
	public boolean isNewerThan(@Nullable StoreChange other) {
		return other == null || version.compareTo(other.version) > 0;
	}

	/**
	 * Returns whether the key has a value at an instant: one that was neither removed nor expired.
	 *
	 * @param now the instant
	 * @return whether there is a value
	 */
	public boolean isLiveAt(@NotNull Instant now) {
		return value != null && (expiresAt == null || expiresAt.isAfter(now));
	}

	/**
	 * Returns whether the change may be forgotten at an instant.
	 *
	 * @param now the instant
	 * @return whether nothing has to know of it anymore
	 */
	public boolean isForgottenAt(@NotNull Instant now) {
		return forgetAt != null && !forgetAt.isAfter(now);
	}
}
