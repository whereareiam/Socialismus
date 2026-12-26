package me.whereareiam.socialismus.module.warden.common.rule;

import lombok.Builder;
import lombok.Getter;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.model.rule.WrittenPlace;
import me.whereareiam.socialismus.writing.WritingPlace;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * One generation of the rules in force, with whom they leave alone and who is told of a broken one.
 */
@Builder
public final class RuleBook {
	@Getter
	@Builder.Default
	private final @NotNull List<BoundRule> rules = List.of();
	private final @Nullable Place bypass;
	private final @Nullable Place staff;
	/**
	 * The check of each rule that is off because no module offers it.
	 */
	@Builder.Default
	private final @NotNull Map<String, String> missing = Map.of();
	private final AtomicBoolean reported = new AtomicBoolean();

	/**
	 * A book without rules.
	 */
	public static @NotNull RuleBook empty() {
		return RuleBook.builder().build();
	}

	/**
	 * Returns whether every rule leaves a player alone.
	 *
	 * @param player the player
	 * @return whether they meet {@code bypass}
	 */
	public boolean bypasses(@NotNull SocialismusPlayer player) {
		return meets(bypass, player);
	}

	/**
	 * Returns whether a player is told of broken rules.
	 *
	 * @param player the player
	 * @return whether they meet {@code staff}
	 */
	public boolean isStaff(@NotNull SocialismusPlayer player) {
		return meets(staff, player);
	}

	/**
	 * Finds a rule in force.
	 *
	 * @param id its id
	 * @return the rule
	 */
	public @NotNull Optional<BoundRule> rule(@NotNull String id) {
		return rules.stream().filter(rule -> rule.getId().equals(id)).findFirst();
	}

	/**
	 * Tells the console, once, which rules name a check or a place that is not there. A module that brings one may
	 * start after Warden, so this is only known when the first text is written.
	 *
	 * @param places the places players can write in
	 */
	public void reportMissing(@NotNull Collection<WritingPlace<?>> places) {
		if (!reported.compareAndSet(false, true)) return;

		missing.forEach((rule, check) -> Logger.warn("The rule %s is off: no module offers its check %s", rule, check));
		Set<String> known = places.stream().map(WritingPlace::getName).collect(Collectors.toSet());
		for (BoundRule rule : rules)
			for (WrittenPlace place : rule.getPlaces())
				if (!known.contains(place.getName()))
					Logger.warn("The rule %s names the place %s, which no module offers", rule.getId(), place.getName());
	}

	/**
	 * Closes the lists of the rules and the conditions of their notices, which Keystone checks.
	 *
	 * @param successor the book used from now on, whose notices stay open
	 */
	public void close(@NotNull RuleBook successor) {
		Stream.of(Optional.ofNullable(bypass), Optional.ofNullable(staff)).flatMap(Optional::stream).forEach(Place::close);
		Set<Display> kept = Collections.newSetFromMap(new IdentityHashMap<>());
		successor.rules.stream().flatMap(BoundRule::displays).forEach(kept::add);
		for (BoundRule rule : rules) {
			rule.getRequires().close();
			rule.displays().filter(display -> !kept.contains(display)).forEach(Display::close);
		}
	}

	private static boolean meets(@Nullable Place place, SocialismusPlayer player) {
		return place != null && place.check(Situation.of(SENDER, player)).passed();
	}
}
