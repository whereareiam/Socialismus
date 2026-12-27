package me.whereareiam.socialismus.common.spy;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.spy.SpySettings;
import me.whereareiam.socialismus.service.spy.SpySubject;
import org.jetbrains.annotations.NotNull;

import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;
import static me.whereareiam.socialismus.model.condition.ConditionParts.VIEWER;

/**
 * A subject with the conditions of its settings, bound until they are loaded again.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class BoundSubject implements AutoCloseable {
	@Getter
	private final SpySubject subject;
	private final Place requires;
	private final Place exempt;

	static BoundSubject bind(Conditions conditions, ConditionTexts texts, SpySubject subject) {
		SpySettings settings = subject.settings();
		Place requires = texts.checked(conditions.place(subject.path() + ".requires", listOf(settings.getRequires()), VIEWER));
		try {
			Place exempt = conditions.place(subject.path() + ".exempt", listOf(settings.getExempt()), SENDER);

			return new BoundSubject(subject, requires, exempt);
		} catch (RuntimeException failure) {
			requires.close();
			throw failure;
		}
	}

	private static Requirements listOf(Requirements written) {
		return written == null ? Requirements.none() : written;
	}

	boolean isEnabled() {
		return subject.settings().isEnabled();
	}

	@NotNull Verdict admits(@NotNull SocialismusPlayer viewer) {
		return requires.check(Situation.of(VIEWER, viewer));
	}

	boolean isOpenTo(@NotNull SocialismusPlayer viewer) {
		return isEnabled() && admits(viewer).passed();
	}

	boolean hides(@NotNull SocialismusPlayer player) {
		return !isEnabled() || exempt.check(Situation.of(SENDER, player)).passed();
	}

	@Override
	public void close() {
		requires.close();
		exempt.close();
	}
}
