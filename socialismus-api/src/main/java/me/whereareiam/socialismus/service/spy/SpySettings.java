package me.whereareiam.socialismus.service.spy;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import org.jetbrains.annotations.NotNull;

/**
 * Whether and which staff may read something of others, the {@code spy} block of a feature's settings:
 *
 * <pre>{@code
 * spy:
 *   enabled: true
 *   notice:
 *     enabled: true
 *     repeat: JOIN
 *   requires:
 *     - permission: socialismus.spy.messages
 *   exempt:
 *     - permission: socialismus.spy.exempt
 * }</pre>
 */
@Getter
@Setter
@ToString
public class SpySettings {
	private static final String PERMISSION = "socialismus.spy.";

	/**
	 * Whether staff may read it at all.
	 */
	private boolean enabled;

	/**
	 * What players are told about it.
	 */
	private Notice notice = new Notice();

	/**
	 * What staff must meet to read it, checked with the part viewer; an empty list lets everyone who may use the command.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements requires = Requirements.none();

	/**
	 * Whose texts staff never read, checked with the part sender; an empty list hides everyone's.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements exempt = Requirements.none();

	/**
	 * Returns the settings a feature starts with: on, for staff with {@code socialismus.spy.<subject>}, and not for
	 * the texts of players with {@code socialismus.spy.exempt}.
	 *
	 * @param subject the subject's id
	 * @param noticed whether players are told
	 * @param repeat  how often they are told
	 * @return the settings
	 */
	public static @NotNull SpySettings defaults(@NotNull String subject, boolean noticed, @NotNull Repeat repeat) {
		SpySettings settings = new SpySettings();
		settings.setEnabled(true);
		settings.getNotice().setEnabled(noticed);
		settings.getNotice().setRepeat(repeat);
		settings.setRequires(ConditionLists.permission(PERMISSION + subject));
		settings.setExempt(ConditionLists.permission(PERMISSION + "exempt"));

		return settings;
	}

	/**
	 * Whether players are told that staff can read what they write.
	 */
	@Getter
	@Setter
	@ToString
	public static class Notice {
		/**
		 * Whether they are told.
		 */
		private boolean enabled;

		/**
		 * How often.
		 */
		private Repeat repeat;
	}

	/**
	 * How often a player is told.
	 */
	public enum Repeat {
		/**
		 * Once, and never again.
		 */
		ONCE,

		/**
		 * Once each time they join.
		 */
		JOIN,

		/**
		 * Every time.
		 */
		ALWAYS
	}
}
