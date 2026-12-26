package me.whereareiam.socialismus.module.essentials.feature.slowmode.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * {@code modules/essentials/features/slow-mode}.
 */
@Getter
@Setter
@ToString
public class SlowModeSettings {
	private boolean enabled;

	/**
	 * How long a player waits between two messages when {@code /chat slow} names no time.
	 */
	private Duration duration;

	/**
	 * Other times for whoever meets their {@code when}, shorter or longer; the last one a player meets counts.
	 */
	private List<Other> durations = new ArrayList<>();

	/**
	 * Who never waits; an empty list spares nobody.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements bypass = Requirements.none();

	/**
	 * Another time, for whoever meets the {@code when}; an empty one is everyone.
	 */
	@Getter
	@ToString
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Other {
		private Duration duration;

		@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
		private Requirements when = Requirements.none();
	}
}
