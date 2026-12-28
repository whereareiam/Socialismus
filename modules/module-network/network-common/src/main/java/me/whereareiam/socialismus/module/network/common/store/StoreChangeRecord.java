package me.whereareiam.socialismus.module.network.common.store;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.socialismus.store.StoreChange;
import me.whereareiam.socialismus.store.StoreVersion;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;

/**
 * A change to a store as it is replicated under its key, a removal like a value, with its instants in epoch
 * milliseconds.
 */
@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class StoreChangeRecord {
	private String value;
	private long time;
	private String origin;
	private Long expiresAt;
	private Long forgetAt;

	static @NotNull StoreChangeRecord of(@NotNull StoreChange change) {
		return new StoreChangeRecord(
				change.value(),
				change.version().time(),
				change.version().origin(),
				millis(change.expiresAt()),
				millis(change.forgetAt())
		);
	}

	@NotNull StoreChange change(@NotNull String key) {
		return new StoreChange(key, value, new StoreVersion(time, origin), instant(expiresAt), instant(forgetAt));
	}

	private static Long millis(Instant instant) {
		return instant == null ? null : instant.toEpochMilli();
	}

	private static Instant instant(Long millis) {
		return millis == null ? null : Instant.ofEpochMilli(millis);
	}
}
