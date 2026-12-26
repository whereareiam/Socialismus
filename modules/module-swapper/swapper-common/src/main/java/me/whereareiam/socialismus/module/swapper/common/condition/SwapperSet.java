package me.whereareiam.socialismus.module.swapper.common.condition;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.common.swapping.SwapMatcher;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * One generation of the enabled swappers with their lists bound, made when they are loaded and closed when they are
 * reloaded, so a text is never swapped by the swappers of two generations.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class SwapperSet implements AutoCloseable {
	private final List<Swapper> swappers;
	private final Map<Swapper, Place> places;
	private final SwapMatcher matcher;

	/**
	 * A set without swappers, used before Swapper's lists are bound.
	 *
	 * @return the set
	 */
	public static @NotNull SwapperSet empty() {
		return new SwapperSet(List.of(), Map.of(), new SwapMatcher(List.of()));
	}

	/**
	 * Binds the lists of the enabled swappers.
	 *
	 * @param conditions binds the lists
	 * @param texts      checks the texts the lists carry
	 * @param loaded     the swappers of every file in {@code swappers/}
	 * @return the set
	 * @throws me.whereareiam.conditia.exception.ConditionException when a list cannot be bound; nothing stays bound
	 */
	public static @NotNull SwapperSet bind(@NotNull Conditions conditions, @NotNull ConditionTexts texts, @NotNull List<Swapper> loaded) {
		Map<String, Swapper> byId = new LinkedHashMap<>();
		for (Swapper swapper : loaded) {
			if (!swapper.isEnabled() || swapper.getId() == null) continue;
			if (byId.putIfAbsent(swapper.getId(), swapper) != null)
				Logger.warn("Swapper knows the swapper %s already; the second one is left out", swapper.getId());
		}

		List<Swapper> swappers = List.copyOf(byId.values());
		Map<Swapper, Place> places = new IdentityHashMap<>();
		try {
			for (Swapper swapper : swappers) {
				Requirements requires = swapper.getRequires() == null ? Requirements.none() : swapper.getRequires();
				places.put(swapper, texts.checked(conditions.place("swappers." + swapper.getId() + ".requires", requires, SENDER)));
			}
		} catch (RuntimeException failure) {
			places.values().forEach(Place::close);
			throw failure;
		}

		return new SwapperSet(swappers, places, new SwapMatcher(swappers));
	}

	/**
	 * Returns the swappers.
	 *
	 * @return the swappers, in the order of their files
	 */
	public @NotNull List<Swapper> list() {
		return swappers;
	}

	/**
	 * Returns what finds the texts these swappers swap.
	 *
	 * @return the matcher
	 */
	public @NotNull SwapMatcher matcher() {
		return matcher;
	}

	/**
	 * Checks whether a player may use a swapper: its {@code requires}.
	 *
	 * @param swapper the swapper, from this set
	 * @param player  the player
	 * @return the verdict; what it records, such as a cooldown, is recorded once the text was sent
	 */
	public @NotNull Verdict uses(@NotNull Swapper swapper, @NotNull SocialismusPlayer player) {
		return places.get(swapper).check(Situation.of(SENDER, player));
	}

	/**
	 * Returns the swappers a player may use now.
	 *
	 * @param player the player
	 * @return the swappers, in the order of their files
	 */
	public @NotNull List<Swapper> usable(@NotNull SocialismusPlayer player) {
		return swappers.stream().filter(swapper -> uses(swapper, player).passed()).toList();
	}

	@Override
	public void close() {
		places.values().forEach(Place::close);
	}
}
