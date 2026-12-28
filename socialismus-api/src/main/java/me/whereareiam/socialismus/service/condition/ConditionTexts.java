package me.whereareiam.socialismus.service.condition;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.model.Wording;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * What a player is told about a condition, from the texts its lines carry and the translated texts. When a list
 * refuses a player, they read, in this order:
 * <ol>
 *   <li>the {@code denied} text of the failed line, or of the nearest line around it that has one;</li>
 *   <li>the text of the reason's key under {@code denied.}, for the part the condition was about first, such as
 *       {@code denied.recipient.permission.missing}, then for anyone, such as {@code denied.permission.missing};
 *       looked up under the feature's prefix first, such as {@code socialismus.chat.denied.permission.missing}, then under
 *       {@code socialismus.conditions.}, Socialismus's own; a module's condition, {@code <module id>:<name>}, has its id as a
 *       segment, such as {@code socialismus.conditions.denied.greeter.playtime.short};</li>
 * </ol>
 * followed by the {@code hint} text of the failed line or the nearest around it. Both may pull in translated texts
 * as {@code {@key}}, such as {@code {@socialismus.conditions.denied.world.outside}}.
 *
 * <pre>{@code
 * if (verdict instanceof Verdict.Failed failed)
 *     conditionTexts.denied(failed, "socialismus.chat", Map.of("chat", chat.getId()))
 *             .ifPresent(text -> messenger.send(sender, text));
 * }</pre>
 */
public interface ConditionTexts {
	/**
	 * Words a failed condition for the player it refused.
	 *
	 * @param failed the verdict of the place
	 * @param prefix the feature's key prefix, such as {@code socialismus.chat} or {@code dialogue}, whose {@code denied.} texts
	 *               come before Socialismus's own
	 * @param values the feature's own values, such as {@code {chat}}; the reason's values keep their meaning and are
	 *               not replaced by them
	 * @return the text the player is told, empty when nothing words the failure
	 */
	@NotNull Optional<Display> denied(
			@NotNull Verdict.Failed failed,
			@NotNull String prefix,
			@NotNull Map<String, String> values
	);

	/**
	 * Refuses a place whose lines carry a text with a syntax error or one that pulls in a text no language has, so a
	 * typo in {@code {@key}} is found when the place is bound, with its config path, not in front of a player.
	 *
	 * @param place the place; closed when one of its texts is refused
	 * @return the place
	 * @throws ConditionException when a text is refused, naming its path
	 */
	@NotNull Place checked(@NotNull Place place);

	/**
	 * The words a line of a {@code requires:} list may carry a text under, beside its condition:
	 *
	 * <pre>{@code
	 * requires:
	 *   - permission: socialismus.chat.staff
	 *     denied: "{@socialismus.chat.staff-only}"
	 *     hint: "<gray>Ask a moderator for access."
	 * }</pre>
	 */
	@Getter
	@RequiredArgsConstructor
	enum Word {
		/**
		 * What the player is told when the line refuses them, instead of the {@code denied.*} text of the reason.
		 */
		DENIED(Wording.When.FAILURE),

		/**
		 * How the player can meet the line, told after why it refused them.
		 */
		HINT(Wording.When.FAILURE);

		/**
		 * When the word's text applies.
		 */
		private final @NotNull Wording.When when;

		/**
		 * The word as configs write it.
		 *
		 * @return the word, such as {@code denied}
		 */
		public @NotNull String word() {
			return name().toLowerCase(Locale.ROOT);
		}

		/**
		 * The word as Conditia is told it.
		 *
		 * @return the wording
		 */
		public @NotNull Wording wording() {
			return switch (when) {
				case FAILURE -> Wording.onFailure(word());
			};
		}
	}
}
