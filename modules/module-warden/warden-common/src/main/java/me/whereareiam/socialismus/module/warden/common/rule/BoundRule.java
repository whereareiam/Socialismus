package me.whereareiam.socialismus.module.warden.common.rule;

import lombok.Builder;
import lombok.Getter;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.check.Detector;
import me.whereareiam.socialismus.module.warden.api.model.rule.Escalation;
import me.whereareiam.socialismus.module.warden.api.model.rule.Notices;
import me.whereareiam.socialismus.module.warden.api.model.rule.Reaction;
import me.whereareiam.socialismus.module.warden.api.model.rule.WrittenPlace;
import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * A rule in force: its conditions bound and its check ready to look at texts.
 */
@Getter
@Builder
public final class BoundRule {
	/**
	 * The step of a rule's own reaction, before any of its {@code escalation}.
	 */
	public static final int FIRST = 0;

	private final @NotNull String id;
	private final @NotNull String check;
	private final @NotNull Place requires;
	private final @NotNull List<WrittenPlace> places;
	private final @NotNull Detector detector;
	private final @NotNull Reaction reaction;
	/**
	 * The stricter reactions, the most offences first.
	 */
	private final @NotNull List<Escalation> escalation;

	/**
	 * Returns whether the rule looks at texts written in a place.
	 *
	 * @param writing the text
	 * @return whether it does
	 */
	public boolean covers(@NotNull Writing writing) {
		if (places.isEmpty()) return true;

		String name = writing.getPlace().getName();
		String channel = writing.channel().orElse("");

		return places.stream()
				.filter(place -> place.getName().equals(name))
				.anyMatch(place -> place.getChannels().isEmpty() || place.getChannels().contains(channel));
	}

	/**
	 * Returns whether the rule holds for a player.
	 *
	 * @param player the player
	 * @return whether they meet its {@code requires}
	 */
	public @NotNull Verdict holdsFor(@NotNull SocialismusPlayer player) {
		return requires.check(Situation.of(SENDER, player));
	}

	/**
	 * Finds how strict the reaction to an offence is.
	 *
	 * @param offences when the player broke the rule, the current offence last
	 * @return the step of the {@code escalation} it reached, by its number of offences, or {@link #FIRST}
	 */
	public int step(@NotNull List<Instant> offences) {
		Instant now = offences.getLast();

		return escalation.stream()
				.filter(step -> offences.stream().filter(time -> time.isAfter(now.minus(step.getWithin()))).count() >= step.getOffences())
				.mapToInt(Escalation::getOffences)
				.findFirst()
				.orElse(FIRST);
	}

	/**
	 * Returns the reaction of a step.
	 *
	 * @param step the step
	 * @return its reaction, the rule's own when it has no such step
	 */
	public @NotNull Reaction reaction(int step) {
		return escalation.stream()
				.filter(escalation -> escalation.getOffences() == step)
				.map(Escalation::getReaction)
				.findFirst()
				.orElse(reaction);
	}

	Stream<Display> displays() {
		return Stream.concat(Stream.of(reaction), escalation.stream().map(Escalation::getReaction))
				.map(Reaction::getNotify)
				.filter(Objects::nonNull)
				.flatMap(BoundRule::displays);
	}

	private static Stream<Display> displays(Notices notices) {
		return Stream.of(Optional.ofNullable(notices.getSender()), Optional.ofNullable(notices.getStaff()))
				.flatMap(Optional::stream);
	}
}
